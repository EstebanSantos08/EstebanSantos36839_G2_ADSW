package repositorio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import modelo.Cita;

public class CitaRepositorio {
    private final Map<String, Cita> citas = new LinkedHashMap<>();

    public void guardar(Cita cita) {
        if (citas.containsKey(cita.getId())) {
            throw new IllegalStateException("Ya existe una cita con ID " + cita.getId());
        }
        citas.put(cita.getId(), cita);
    }

    public Optional<Cita> buscarPorId(String id) {
        return Optional.ofNullable(citas.get(id));
    }

    public List<Cita> listar() {
        return new ArrayList<>(citas.values());
    }
}
