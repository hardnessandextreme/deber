package ec.edu.uees.ucom304.tutorias;

import java.util.Optional;

public interface ReservaRepository {
    Reserva save(Reserva reserva);
    Optional<Reserva> findById(String id);
    boolean existeActivaParaHorario(String horarioId);
}
