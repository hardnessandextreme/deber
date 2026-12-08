package ec.edu.uees.ucom304.tutorias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ServicioReservaTest {
    private InMemoryReservaRepository reservaRepository;
    private InMemoryDisponibilidadRepository disponibilidadRepository;
    private ServicioReserva servicio;

    @BeforeEach
    void setUp() {
        reservaRepository = new InMemoryReservaRepository();
        disponibilidadRepository = new InMemoryDisponibilidadRepository();
        servicio = new ServicioReserva(reservaRepository, disponibilidadRepository);
    }

    // CP-01 | RF03 / CA-01
    @Test
    void debeReservarCuandoHorarioEstaDisponible() {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H1", true));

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
        disponibilidadRepository.save(new Disponibilidad("H1", false));

        // Act + Assert
        assertThrows(HorarioNoDisponibleException.class,
                () -> servicio.reservar("E2", "H1"));
    }

    // CP-03 | RF04 / CA-03
    @Test
    void debeCancelarReservaYliberarHorario() {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H1", true));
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
        disponibilidadRepository.save(new Disponibilidad("H1", true));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.reservar(estudianteId, "H1"));
    }

    // CP-04 | RF04 / RN02 / CA-04
    @Test
    void debeRechazarCancelarDosVecesLaMismaReserva() {
        // Arrange
        disponibilidadRepository.save(new Disponibilidad("H1", true));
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
                () -> new Disponibilidad(horarioId, true));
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
        disponibilidadRepository.save(new Disponibilidad("H1", true));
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
        disponibilidadRepository.save(new Disponibilidad("H1", true));
        servicio.reservar("E1", "H1");
        disponibilidadRepository.save(new Disponibilidad("H1", true)); // el docente publica de nuevo la franja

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
        disponibilidadRepository.save(new Disponibilidad("H1", true));
        ServicioReserva servicioConcurrente = new ServicioReserva(repoConPausa, disponibilidadRepository);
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

    private static boolean intentarReservar(ServicioReserva s, String estudianteId) {
        try {
            s.reservar(estudianteId, "H1");
            return true;
        } catch (HorarioNoDisponibleException e) {
            return false;
        }
    }
}
