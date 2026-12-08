package ec.edu.uees.ucom304.tutorias;

import java.util.Objects;

public class Disponibilidad {
    private final String horarioId;
    private boolean disponible;

    public Disponibilidad(String horarioId, boolean disponible) {
        this.horarioId = Objects.requireNonNull(horarioId);
        this.disponible = disponible;
    }

    public String getHorarioId() { return horarioId; }
    public boolean isDisponible() { return disponible; }
    public void ocupar() { this.disponible = false; }
    public void liberar() { this.disponible = true; }
}
