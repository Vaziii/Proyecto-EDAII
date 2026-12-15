package algoritmos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Resultado y datos necesarios para explicar o reconstruir un recorrido. */
public final class ResultadoRecorrido {
    private final List<PasoRecorrido> pasos;
    private final List<String> orden;
    private final Map<String, Integer> distancias;
    private final Map<String, String> padres;

    public ResultadoRecorrido(List<PasoRecorrido> pasos, List<String> orden,
            Map<String, Integer> distancias, Map<String, String> padres) {
        this.pasos = Collections.unmodifiableList(new ArrayList<>(pasos));
        this.orden = Collections.unmodifiableList(new ArrayList<>(orden));
        this.distancias = Collections.unmodifiableMap(new LinkedHashMap<>(distancias));
        this.padres = Collections.unmodifiableMap(new LinkedHashMap<>(padres));
    }

    public List<PasoRecorrido> getPasos() { return pasos; }
    public List<String> getOrden() { return orden; }
    public Map<String, Integer> getDistancias() { return distancias; }
    public Map<String, String> getPadres() { return padres; }

    /** Reconstruye el camino desde el origen hasta el destino, o devuelve vacío. */
    public List<String> caminoHasta(String destino) {
        if (!distancias.containsKey(destino)) return Collections.emptyList();
        List<String> camino = new ArrayList<>();
        String actual = destino;
        while (actual != null) {
            camino.add(actual);
            actual = padres.get(actual);
        }
        Collections.reverse(camino);
        return camino;
    }
}
