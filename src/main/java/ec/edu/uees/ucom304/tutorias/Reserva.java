package ec.edu.uees.ucom304.tutorias;

public class Reserva {
    private final String id;
    private final String estudianteId;
    private final String horarioId;
    private EstadoReserva estado;

    public Reserva(String id, String estudianteId, String horarioId) {
        this.id = requerido(id, "id");
        this.estudianteId = requerido(estudianteId, "estudianteId");
        this.horarioId = requerido(horarioId, "horarioId");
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

    private static String requerido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede ser nulo ni vacío");
        }
        return valor;
    }
}
