package ec.edu.uees.ucom304.tutorias;

public class Disponibilidad {
    private final String horarioId;
    private boolean disponible;

    public Disponibilidad(String horarioId, boolean disponible) {
        if (horarioId == null || horarioId.isBlank()) {
            throw new IllegalArgumentException("horarioId no puede ser nulo ni vacío");
        }
        this.horarioId = horarioId;
        this.disponible = disponible;
    }

    public String getHorarioId() { return horarioId; }
    public boolean isDisponible() { return disponible; }
    public void ocupar() { this.disponible = false; }
    public void liberar() { this.disponible = true; }
}
