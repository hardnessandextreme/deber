package ec.edu.uees.ucom304.tutorias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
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

    @Test
    void debeRechazarReservaSiHorarioEstaOcupado() {
        disponibilidadRepository.save(new Disponibilidad("H1", false));

        assertThrows(HorarioNoDisponibleException.class,
                () -> servicio.reservar("E2", "H1"));
    }

    @Test
    void debeCancelarReservaYliberarHorario() {
        disponibilidadRepository.save(new Disponibilidad("H1", true));
        Reserva reserva = servicio.reservar("E1", "H1");

        Reserva cancelada = servicio.cancelar(reserva.getId());

        assertAll(
                () -> assertEquals(EstadoReserva.CANCELADA, cancelada.getEstado()),
                () -> assertTrue(disponibilidadRepository.findById("H1").orElseThrow().isDisponible())
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void debeRechazarEstudianteVacio(String estudianteId) {
        disponibilidadRepository.save(new Disponibilidad("H1", true));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.reservar(estudianteId, "H1"));
    }

    // TODO ESTUDIANTE 1: agregue una prueba que impida cancelar dos veces la misma reserva.
    // TODO ESTUDIANTE 2: agregue una prueba para horario inexistente.
    // TODO ESTUDIANTE 3: agregue una prueba parametrizada para horarioId vacío.
}
