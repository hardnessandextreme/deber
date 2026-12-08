package ec.edu.uees.ucom304.tutorias;

import java.util.Objects;

public class Reserva {
    private final String id;
    private final String estudianteId;
    private final String horarioId;
    private EstadoReserva estado;

    public Reserva(String id, String estudianteId, String horarioId) {
        this.id = Objects.requireNonNull(id);
        this.estudianteId = Objects.requireNonNull(estudianteId);
        this.horarioId = Objects.requireNonNull(horarioId);
        this.estado = EstadoReserva.ACTIVA;
    }

    public String getId() { return id; }
    public String getEstudianteId() { return estudianteId; }
    public String getHorarioId() { return horarioId; }
    public EstadoReserva getEstado() { return estado; }

    public void cancelar() {
        if (estado != EstadoReserva.ACTIVA) {
            throw new IllegalStateException("La reserva ya no está activa");
        }
        estado = EstadoReserva.CANCELADA;
    }
}
