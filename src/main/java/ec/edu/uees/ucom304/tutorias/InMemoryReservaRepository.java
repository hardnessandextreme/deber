package ec.edu.uees.ucom304.tutorias;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryReservaRepository implements ReservaRepository {
    private final Map<String, Reserva> data = new HashMap<>();

    @Override
    public Reserva save(Reserva reserva) {
        data.put(reserva.getId(), reserva);
        return reserva;
    }

    @Override
    public Optional<Reserva> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public boolean existeActivaParaHorario(String horarioId) {
        return data.values().stream()
                .anyMatch(r -> r.getHorarioId().equals(horarioId) && r.getEstado() == EstadoReserva.ACTIVA);
    }
}
