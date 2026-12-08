package ec.edu.uees.ucom304.tutorias;

import java.util.Optional;

public interface DisponibilidadRepository {
    Disponibilidad save(Disponibilidad disponibilidad);
    Optional<Disponibilidad> findById(String horarioId);
}
