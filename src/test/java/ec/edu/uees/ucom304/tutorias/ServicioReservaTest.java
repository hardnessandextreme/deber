package ec.edu.uees.ucom304.tutorias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ServicioReservaTest {
    // Reloj fijo: la anticipación se calcula siempre contra el mismo "ahora" (pruebas reproducibles)
    private static final ZoneId ZONA = ZoneId.of("America/Guayaquil");
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 11, 10, 0);
    private static final Clock RELOJ = Clock.fixed(AHORA.atZone(ZONA).toInstant(), ZONA);
    private static final LocalDateTime MANANA = AHORA.plusDays(1);

    private InMemoryReservaRepository reservaRepository;
    private InMemoryDisponibilidadRepository disponibilidadRepository;
    private ServicioReserva servicio;

    @BeforeEach
    void setUp() {
        reservaRepository = new InMemoryReservaRepository();
        disponibilidadRepository = new InMemoryDisponibilidadRepository();
        servicio = new ServicioReserva(reservaRepository, disponibilidadRepository, RELOJ);
    }

    // CP-01 | RF03 / CA-01
    @Test
    void debeReservarCuandoHorarioEstaDisponible() {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H1", true, MANANA));

        // Act
        Reserva reserva = servicio.reservar("E1", "H1");

        // Assert
        assertAll(
                () -> assertEquals(EstadoReserva.ACTIVA, reserva.getEstado()),
                () -> assertEquals("E1", reserva.getEstudianteId()),
                () -> assertFalse(disponibilidadRepository.findById("H1").orElseThrow().isDisponible())
        );
    }

    // CP-02 | RF03 / RN01 / CA-02
    @Test
    void debeRechazarReservaSiHorarioEstaOcupado() {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H1", false, MANANA));

        // Act + Assert
        assertThrows(HorarioNoDisponibleException.class,
                () -> servicio.reservar("E2", "H1"));
    }

    // CP-03 | RF04 / CA-03
    @Test
    void debeCancelarReservaYliberarHorario() {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H1", true, MANANA));
        Reserva reserva = servicio.reservar("E1", "H1");

        // Act
        Reserva cancelada = servicio.cancelar(reserva.getId());

        // Assert
        assertAll(
                () -> assertEquals(EstadoReserva.CANCELADA, cancelada.getEstado()),
                () -> assertTrue(disponibilidadRepository.findById("H1").orElseThrow().isDisponible())
        );
    }

    // CP-07 (reto): se agrego @NullSource para cubrir tambien el estudianteId nulo.
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "   "})
    void debeRechazarEstudianteVacio(String estudianteId) {
        disponibilidadRepository.save(new Disponibilidad("H1", true, MANANA));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.reservar(estudianteId, "H1"));
    }

    // CP-04 | RF04 / RN02 / CA-04
    @Test
    void debeRechazarCancelarDosVecesLaMismaReserva() {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H1", true, MANANA));
        Reserva reserva = servicio.reservar("E1", "H1");
        servicio.cancelar(reserva.getId());

        // Act + Assert
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> servicio.cancelar(reserva.getId()));
        assertEquals("La reserva ya no está activa", error.getMessage());
    }

    // CP-05 | RF03 / CA-05
    @Test
    void debeRechazarReservaSiHorarioNoExiste() {
        // Arrange: el repositorio no tiene el horario H99

        // Act + Assert
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> servicio.reservar("E1", "H99"));
        assertEquals("Horario inexistente: H99", error.getMessage());
    }

    // CP-06 | RF03 / CA-06
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "   "})
    void debeRechazarHorarioVacio(String horarioId) {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.reservar("E1", horarioId));
    }

    // CP-08 (reto) | CA-07: la regla tambien debe cumplirse al crear los objetos de dominio
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void debeRechazarDisponibilidadConHorarioIdVacio(String horarioId) {
        assertThrows(IllegalArgumentException.class,
                () -> new Disponibilidad(horarioId, true, MANANA));
    }

    // CP-09 (reto) | CA-07
    @ParameterizedTest
    @CsvSource(value = {"NULL, H1", "'', H1", "E1, NULL", "E1, ''", "' ', ' '"}, nullValues = "NULL")
    void debeRechazarReservaConEstudianteOHorarioVacio(String estudianteId, String horarioId) {
        assertThrows(IllegalArgumentException.class,
                () -> new Reserva("R1", estudianteId, horarioId));
    }

    // ---- Actividad 3: expediente V&V de RF03 ----

    // CP-03 (Act. 3) | RF03 / RN01 / CA-03: una reserva CANCELADA no bloquea el horario
    @Test
    void debePermitirReservarHorarioLiberadoTrasCancelacion() {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H1", true, MANANA));
        Reserva primera = servicio.reservar("E1", "H1");
        servicio.cancelar(primera.getId());

        // Act
        Reserva segunda = servicio.reservar("E2", "H1");

        // Assert
        assertAll(
                () -> assertEquals(EstadoReserva.ACTIVA, segunda.getEstado()),
                () -> assertEquals(EstadoReserva.CANCELADA, primera.getEstado()),
                () -> assertFalse(disponibilidadRepository.findById("H1").orElseThrow().isDisponible())
        );
    }

    // CP-05 (Act. 3) | RN01 / CA-04 | DEF-01: el horario se vuelve a publicar con una reserva activa
    @Test
    void noDebePermitirDosReservasActivasSiElHorarioSeVuelveAPublicar() {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H1", true, MANANA));
        servicio.reservar("E1", "H1");
        disponibilidadRepository.save(new Disponibilidad("H1", true, MANANA)); // el docente publica de nuevo la franja

        // Act + Assert
        assertThrows(HorarioNoDisponibleException.class,
                () -> servicio.reservar("E2", "H1"));
    }

    // ---- Semana 8: expediente técnico final ----

    // CP-07 | RF03 / RN01 | DEF-02: dos solicitudes simultáneas sobre el mismo horario
    @Test
    void soloUnaDeDosReservasSimultaneasQuedaActiva() throws Exception {
        // Arrange: el repositorio detiene a cada hilo justo después de comprobar disponibilidad,
        // hasta que el otro llegue al mismo punto (o pasen 300 ms). Así el choque es reproducible.
        CountDownLatch ambosVerificaron = new CountDownLatch(2);
        InMemoryReservaRepository repoConPausa = new InMemoryReservaRepository() {
            @Override
            public boolean existeActivaParaHorario(String horarioId) {
                boolean existe = super.existeActivaParaHorario(horarioId);
                ambosVerificaron.countDown();
                try {
                    ambosVerificaron.await(300, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return existe;
            }
        };
        disponibilidadRepository.save(new Disponibilidad("H1", true, MANANA));
        ServicioReserva servicioConcurrente = new ServicioReserva(repoConPausa, disponibilidadRepository, RELOJ);
        ExecutorService hilos = Executors.newFixedThreadPool(2);

        // Act
        List<Future<Boolean>> intentos = List.of(
                hilos.submit(() -> intentarReservar(servicioConcurrente, "E1")),
                hilos.submit(() -> intentarReservar(servicioConcurrente, "E2")));
        long exitosas = 0;
        for (Future<Boolean> intento : intentos) {
            if (intento.get(5, TimeUnit.SECONDS)) exitosas++;
        }
        hilos.shutdown();

        // Assert
        assertEquals(1, exitosas, "Solo una de las dos solicitudes simultáneas debe quedar ACTIVA");
    }

    // ---- Semana 8 | CR-08: con menos de 2 h de anticipación se requiere aprobación del Coordinador ----

    // CP-08 | RF03 v2 / CA03-03, CA03-04, CA03-05 | valores límite 1:59, 2:00 y 2:01
    @ParameterizedTest(name = "inicio dentro de {0} min -> {1}")
    @CsvSource({"119, PENDIENTE_APROBACION", "120, ACTIVA", "121, ACTIVA"})
    void anticipacionDefineSiLaReservaRequiereAprobacion(long minutos, EstadoReserva esperado) {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H9", true, AHORA.plusMinutes(minutos)));

        // Act
        Reserva reserva = servicio.reservar("E1", "H9");

        // Assert
        assertEquals(esperado, reserva.getEstado());
    }

    // CP-09 | RF03 v2 / CA03-06 | el Coordinador aprueba la reserva pendiente
    @Test
    void coordinadorApruebaReservaPendienteYQuedaActiva() {
        // Arrange
        Reserva pendiente = reservarConAnticipacionCorta("H9");

        // Act
        Reserva aprobada = servicio.aprobar(pendiente.getId(), Rol.COORDINADOR_ACADEMICO);

        // Assert
        assertAll(
                () -> assertEquals(EstadoReserva.ACTIVA, aprobada.getEstado()),
                () -> assertFalse(disponibilidadRepository.findById("H9").orElseThrow().isDisponible())
        );
    }

    // CP-10 | RF03 v2 / CA03-07 | el rechazo deja la reserva RECHAZADA y libera el horario
    @Test
    void coordinadorRechazaReservaPendienteYLiberaHorario() {
        // Arrange
        Reserva pendiente = reservarConAnticipacionCorta("H9");

        // Act
        Reserva rechazada = servicio.rechazar(pendiente.getId(), Rol.COORDINADOR_ACADEMICO);

        // Assert
        assertAll(
                () -> assertEquals(EstadoReserva.RECHAZADA, rechazada.getEstado()),
                () -> assertTrue(disponibilidadRepository.findById("H9").orElseThrow().isDisponible()),
                () -> assertDoesNotThrow(() -> servicio.reservar("E2", "H9"))
        );
    }

    // CP-11 | RF03 v2 / CA03-08 | una reserva pendiente también ocupa el horario
    @Test
    void reservaPendienteBloqueaElHorarioParaOtroEstudiante() {
        // Arrange
        reservarConAnticipacionCorta("H9");

        // Act + Assert
        assertThrows(HorarioNoDisponibleException.class, () -> servicio.reservar("E2", "H9"));
    }

    // CP-12 | CR-08 impacto indirecto: seguridad | solo el Coordinador Académico aprueba
    @ParameterizedTest(name = "rol {0} no puede aprobar")
    @EnumSource(value = Rol.class, names = {"ESTUDIANTE", "DOCENTE"})
    void soloElCoordinadorPuedeAprobar(Rol rol) {
        // Arrange
        Reserva pendiente = reservarConAnticipacionCorta("H9");

        // Act + Assert
        assertThrows(SecurityException.class, () -> servicio.aprobar(pendiente.getId(), rol));
        assertEquals(EstadoReserva.PENDIENTE_APROBACION,
                reservaRepository.findById(pendiente.getId()).orElseThrow().getEstado());
    }

    // CP-13 | CR-08 impacto indirecto: cancelación | el estudiante puede retirar una solicitud pendiente
    @Test
    void estudiantePuedeCancelarReservaPendiente() {
        // Arrange
        Reserva pendiente = reservarConAnticipacionCorta("H9");

        // Act
        Reserva cancelada = servicio.cancelar(pendiente.getId());

        // Assert
        assertAll(
                () -> assertEquals(EstadoReserva.CANCELADA, cancelada.getEstado()),
                () -> assertTrue(disponibilidadRepository.findById("H9").orElseThrow().isDisponible())
        );
    }

    // CP-14 | CR-08 | no se aprueba una reserva que no está pendiente
    @Test
    void noSePuedeAprobarUnaReservaYaConfirmada() {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H1", true, MANANA));
        Reserva confirmada = servicio.reservar("E1", "H1");

        // Act + Assert
        assertThrows(IllegalStateException.class,
                () -> servicio.aprobar(confirmada.getId(), Rol.COORDINADOR_ACADEMICO));
    }

    private Reserva reservarConAnticipacionCorta(String horarioId) {
        disponibilidadRepository.save(new Disponibilidad(horarioId, true, AHORA.plusMinutes(90)));
        Reserva reserva = servicio.reservar("E1", horarioId);
        assertEquals(EstadoReserva.PENDIENTE_APROBACION, reserva.getEstado());
        return reserva;
    }

    private static boolean intentarReservar(ServicioReserva s, String estudianteId) {
        try {
            s.reservar(estudianteId, "H1");
            return true;
        } catch (HorarioNoDisponibleException e) {
            return false;
        }
    }
}
