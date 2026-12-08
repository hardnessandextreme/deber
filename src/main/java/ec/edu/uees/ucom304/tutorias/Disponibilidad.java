package ec.edu.uees.ucom304.tutorias;

import java.time.LocalDateTime;

public class Disponibilidad {
    private final String horarioId;
    private final LocalDateTime inicio;
    private boolean disponible;

    public Disponibilidad(String horarioId, boolean disponible, LocalDateTime inicio) {
        if (horarioId == null || horarioId.isBlank()) {
            throw new IllegalArgumentException("horarioId no puede ser nulo ni vacío");
        }
        if (inicio == null) {
            throw new IllegalArgumentException("inicio no puede ser nulo");
        }
        this.horarioId = horarioId;
        this.disponible = disponible;
        this.inicio = inicio;
    }

    public String getHorarioId() { return horarioId; }
    public LocalDateTime getInicio() { return inicio; }
    public boolean isDisponible() { return disponible; }
    public void ocupar() { this.disponible = false; }
    public void liberar() { this.disponible = true; }
}
