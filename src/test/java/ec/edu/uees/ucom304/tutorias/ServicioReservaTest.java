package ec.edu.uees.ucom304.tutorias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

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
}
