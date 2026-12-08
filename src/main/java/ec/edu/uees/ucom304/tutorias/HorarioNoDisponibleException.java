package ec.edu.uees.ucom304.tutorias;

public class HorarioNoDisponibleException extends RuntimeException {
    public HorarioNoDisponibleException(String horarioId) {
        super("El horario " + horarioId + " no está disponible");
    }
}
