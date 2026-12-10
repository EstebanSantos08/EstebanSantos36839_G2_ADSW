package patron.prototype;

import java.util.LinkedHashMap;
import java.util.Map;

public class RegistroPlantillas<T> {
    private final Map<String, Prototipo<T>> plantillas = new LinkedHashMap<>();

    public void registrar(String clave, Prototipo<T> p) {
        plantillas.put(clave.toUpperCase(), p);
    }

    public T obtenerClon(String clave) {
        Prototipo<T> p = plantillas.get(clave.toUpperCase());
        if (p == null) throw new IllegalArgumentException("Plantilla no encontrada: " + clave);
        return p.clonar();
    }
}
