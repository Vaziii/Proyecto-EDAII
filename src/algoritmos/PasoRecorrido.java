package algoritmos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Una fila de la traza de BFS o DFS. */
public final class PasoRecorrido {
    private final int numero;
    private final String frente;
    private final String accion;
    private final List<String> frontera;

    public PasoRecorrido(int numero, String frente, String accion, List<String> frontera) {
        this.numero = numero;
        this.frente = frente;
        this.accion = accion;
        this.frontera = Collections.unmodifiableList(new ArrayList<>(frontera));
    }

    public int getNumero() { return numero; }
    public String getFrente() { return frente; }
    public String getAccion() { return accion; }
    public List<String> getFrontera() { return frontera; }
}
