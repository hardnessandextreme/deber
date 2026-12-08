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

    // CR-08: reserva que ocupa el horario pero espera la decisión del Coordinador Académico
    public static Reserva pendienteDeAprobacion(String id, String estudianteId, String horarioId) {
        Reserva reserva = new Reserva(id, estudianteId, horarioId);
        reserva.estado = EstadoReserva.PENDIENTE_APROBACION;
        return reserva;
    }

    public String getId() { return id; }
    public String getEstudianteId() { return estudianteId; }
    public String getHorarioId() { return horarioId; }
    public EstadoReserva getEstado() { return estado; }

    public boolean ocupaHorario() {
        return estado == EstadoReserva.ACTIVA || estado == EstadoReserva.PENDIENTE_APROBACION;
    }

    public void cancelar() {
        if (!ocupaHorario()) {
            throw new IllegalStateException("La reserva ya no está activa");
        }
        estado = EstadoReserva.CANCELADA;
    }

    public void aprobar() {
        exigirPendiente();
        estado = EstadoReserva.ACTIVA;
    }

    public void rechazar() {
        exigirPendiente();
        estado = EstadoReserva.RECHAZADA;
    }

    private void exigirPendiente() {
        if (estado != EstadoReserva.PENDIENTE_APROBACION) {
            throw new IllegalStateException("La reserva no está pendiente de aprobación");
        }
    }

    private static String requerido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede ser nulo ni vacío");
        }
        return valor;
    }
}
