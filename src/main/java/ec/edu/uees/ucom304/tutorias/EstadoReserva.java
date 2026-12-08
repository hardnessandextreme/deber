package ec.edu.uees.ucom304.tutorias;

public enum EstadoReserva {
    ACTIVA,                // confirmada
    PENDIENTE_APROBACION,  // CR-08: solicitada con menos de 2 h de anticipación
    RECHAZADA,             // CR-08: el Coordinador Académico no la aprobó
    CANCELADA
}
