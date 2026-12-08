package ec.edu.uees.ucom304.tutorias;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryDisponibilidadRepository implements DisponibilidadRepository {
    private final Map<String, Disponibilidad> data = new HashMap<>();

    @Override
    public Disponibilidad save(Disponibilidad disponibilidad) {
        data.put(disponibilidad.getHorarioId(), disponibilidad);
        return disponibilidad;
    }

    @Override
    public Optional<Disponibilidad> findById(String horarioId) {
        return Optional.ofNullable(data.get(horarioId));
    }
}
