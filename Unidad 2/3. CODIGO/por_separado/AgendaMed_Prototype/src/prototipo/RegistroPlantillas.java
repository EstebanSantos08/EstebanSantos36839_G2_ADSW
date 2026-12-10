package prototipo;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Registro de plantillas (prototipos) reutilizables para jornadas medicas (RF-DIS-01).
 */
public class RegistroPlantillas<T> {
    private final Map<String, Prototipo<T>> plantillas = new LinkedHashMap<>();

    public void registrar(String clave, Prototipo<T> prototipo) {
        plantillas.put(clave.toUpperCase(), prototipo);
    }

    public T obtenerClon(String clave) {
        Prototipo<T> p = plantillas.get(clave.toUpperCase());
        if (p == null) {
            throw new IllegalArgumentException("No existe la plantilla: " + clave);
        }
        return p.clonar();
    }

    public Set<String> claves() {
        return plantillas.keySet();
    }
}
