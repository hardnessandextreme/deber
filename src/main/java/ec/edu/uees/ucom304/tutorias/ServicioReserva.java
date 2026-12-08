package ec.edu.uees.ucom304.tutorias;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public class ServicioReserva {
    // CR-08 / RF03 v2: "menos de dos horas" requiere aprobación; exactamente 2:00 sigue el flujo normal
    public static final Duration ANTICIPACION_SIN_APROBACION = Duration.ofHours(2);

    private final ReservaRepository reservaRepository;
    private final DisponibilidadRepository disponibilidadRepository;
    private final Clock reloj;

    public ServicioReserva(ReservaRepository reservaRepository,
                           DisponibilidadRepository disponibilidadRepository,
                           Clock reloj) {
        this.reservaRepository = reservaRepository;
        this.disponibilidadRepository = disponibilidadRepository;
        this.reloj = reloj;
    }

    // DEF-02: verificar disponibilidad y crear la reserva debe ser una sola operación atómica.
    // ponytail: candado de una sola instancia; con base de datos real usar restricción única
    // (horario_id con reserva activa) o bloqueo transaccional.
    public synchronized Reserva reservar(String estudianteId, String horarioId) {
        validarTexto(estudianteId, "estudianteId");
        validarTexto(horarioId, "horarioId");

        Disponibilidad disponibilidad = disponibilidadRepository.findById(horarioId)
                .orElseThrow(() -> new IllegalArgumentException("Horario inexistente: " + horarioId));

        // RN01 (DEF-01): la bandera "disponible" no basta, se consulta la fuente de verdad (reservas activas)
        if (!disponibilidad.isDisponible() || reservaRepository.existeActivaParaHorario(horarioId)) {
            throw new HorarioNoDisponibleException(horarioId);
        }

        String id = UUID.randomUUID().toString();
        Reserva reserva = requiereAprobacion(disponibilidad.getInicio())
                ? Reserva.pendienteDeAprobacion(id, estudianteId, horarioId)
                : new Reserva(id, estudianteId, horarioId);
        disponibilidad.ocupar();
        disponibilidadRepository.save(disponibilidad);
        return reservaRepository.save(reserva);
    }

    public boolean requiereAprobacion(LocalDateTime inicio) {
        Duration anticipacion = Duration.between(LocalDateTime.now(reloj), inicio);
        return anticipacion.compareTo(ANTICIPACION_SIN_APROBACION) < 0;
    }

    public synchronized Reserva aprobar(String reservaId, Rol rol) {
        exigirCoordinador(rol);
        Reserva reserva = buscar(reservaId);
        reserva.aprobar();
        return reservaRepository.save(reserva);
    }

    // CU03 paso 7.5: el rechazo libera el horario
    public synchronized Reserva rechazar(String reservaId, Rol rol) {
        exigirCoordinador(rol);
        Reserva reserva = buscar(reservaId);
        reserva.rechazar();
        liberarHorario(reserva);
        return reservaRepository.save(reserva);
    }

    public synchronized Reserva cancelar(String reservaId) {
        Reserva reserva = buscar(reservaId);
        reserva.cancelar();
        liberarHorario(reserva);
        return reservaRepository.save(reserva);
    }

    private Reserva buscar(String reservaId) {
        validarTexto(reservaId, "reservaId");
        return reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva inexistente: " + reservaId));
    }

    private void liberarHorario(Reserva reserva) {
        Disponibilidad disponibilidad = disponibilidadRepository.findById(reserva.getHorarioId())
                .orElseThrow(() -> new IllegalStateException("No existe la disponibilidad asociada"));
        disponibilidad.liberar();
        disponibilidadRepository.save(disponibilidad);
    }

    private static void exigirCoordinador(Rol rol) {
        if (rol != Rol.COORDINADOR_ACADEMICO) {
            throw new SecurityException("Solo el Coordinador Académico puede aprobar o rechazar reservas");
        }
    }

    private static void validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede ser nulo ni vacío");
        }
    }
}
