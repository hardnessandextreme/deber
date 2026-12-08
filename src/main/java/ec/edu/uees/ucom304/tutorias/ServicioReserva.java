package ec.edu.uees.ucom304.tutorias;

import java.util.UUID;

public class ServicioReserva {
    private final ReservaRepository reservaRepository;
    private final DisponibilidadRepository disponibilidadRepository;

    public ServicioReserva(ReservaRepository reservaRepository,
                           DisponibilidadRepository disponibilidadRepository) {
        this.reservaRepository = reservaRepository;
        this.disponibilidadRepository = disponibilidadRepository;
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

        Reserva reserva = new Reserva(UUID.randomUUID().toString(), estudianteId, horarioId);
        disponibilidad.ocupar();
        disponibilidadRepository.save(disponibilidad);
        return reservaRepository.save(reserva);
    }

    public synchronized Reserva cancelar(String reservaId) {
        validarTexto(reservaId, "reservaId");

        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva inexistente: " + reservaId));

        reserva.cancelar();

        Disponibilidad disponibilidad = disponibilidadRepository.findById(reserva.getHorarioId())
                .orElseThrow(() -> new IllegalStateException("No existe la disponibilidad asociada"));
        disponibilidad.liberar();
        disponibilidadRepository.save(disponibilidad);
        reservaRepository.save(reserva);
        return reserva;
    }

    private static void validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede ser nulo ni vacío");
        }
    }
}
