package modelo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Mantiene los nodos de la red y sus representaciones de adyacencia. */
public class Grafo {
    private Map<String, Nodo> nodos;
    private Map<String, List<Arista>> listaAdyacencia;
    private Map<String, Integer> indicePorId;
    private List<String> idsOrdenados;
    private double[][] matrizCostos;

    /** Inicializa un grafo vacío con una matriz de costos vacía. */
    public Grafo() {
        this.nodos = new LinkedHashMap<>();
        this.listaAdyacencia = new LinkedHashMap<>();
        this.indicePorId = new HashMap<>();
        this.idsOrdenados = new ArrayList<>();
        this.matrizCostos = new double[0][0];
    }

    /** Agrega un nodo nuevo y conserva el orden de inserción en la matriz. */
    public void agregarNodo(Nodo nodo) {
        if (nodo == null || nodos.containsKey(nodo.getId())) {
            return;
        }
        int nuevoIndice = idsOrdenados.size();
        nodos.put(nodo.getId(), nodo);
        listaAdyacencia.put(nodo.getId(), new ArrayList<>());
        indicePorId.put(nodo.getId(), nuevoIndice);
        idsOrdenados.add(nodo.getId());
        redimensionarMatriz();
    }

    /** Amplía la matriz al agregar un nodo y marca como infinitos los tramos ausentes. */
    private void redimensionarMatriz() {
        int n = idsOrdenados.size();
        double[][] nuevaMatriz = new double[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i < matrizCostos.length && j < matrizCostos.length) {
                    nuevaMatriz[i][j] = matrizCostos[i][j];
                } else {
                    nuevaMatriz[i][j] = (i == j) ? 0.0 : Double.POSITIVE_INFINITY;
                }
            }
        }
        this.matrizCostos = nuevaMatriz;
    }

    /** Agrega una ruta válida a la lista y actualiza su costo mínimo en la matriz. */
    public void agregarArista(Arista arista) {
        if (arista == null) {
            return;
        }
        if (!nodos.containsKey(arista.getOrigen()) || !nodos.containsKey(arista.getDestino())) {
            return;
        }

        listaAdyacencia.get(arista.getOrigen()).add(arista);

        int idxOrigen = indicePorId.get(arista.getOrigen());
        int idxDestino = indicePorId.get(arista.getDestino());
        if (arista.getCostoDistancia() < matrizCostos[idxOrigen][idxDestino]) {
            matrizCostos[idxOrigen][idxDestino] = arista.getCostoDistancia();
        }
    }

    /** Devuelve el mapa de nodos indexado por identificador. */
    public Map<String, Nodo> getNodos() {
        return nodos;
    }

    /** Busca y devuelve el nodo asociado al identificador. */
    public Nodo obtenerNodo(String id) {
        return nodos.get(id);
    }

    /** Devuelve las rutas que salen del nodo indicado. */
    public List<Arista> obtenerVecinos(String idNodo) {
        return listaAdyacencia.getOrDefault(idNodo, new ArrayList<>());
    }

    /** Devuelve las rutas salientes de cada nodo. */
    public Map<String, List<Arista>> getListaAdyacencia() {
        return listaAdyacencia;
    }

    /** Devuelve los identificadores en el orden en que se agregaron. */
    public List<String> getIdsOrdenados() {
        return idsOrdenados;
    }

    /** Devuelve la matriz de costos; infinito representa que no hay ruta directa. */
    public double[][] getMatrizCostos() {
        return matrizCostos;
    }

    /** Construye una representación legible de las rutas salientes. */
    public String obtenerListaAdyacenciaTexto() {
        StringBuilder sb = new StringBuilder("=== LISTA DE ADYACENCIA ===\n");
        for (Map.Entry<String, List<Arista>> entry : listaAdyacencia.entrySet()) {
            sb.append(entry.getKey()).append(" -> ");
            List<Arista> vecinos = entry.getValue();
            if (vecinos.isEmpty()) {
                sb.append("(sin salidas)");
            } else {
                for (int i = 0; i < vecinos.size(); i++) {
                    Arista a = vecinos.get(i);
                    sb.append(a.getDestino())
                      .append(" [costo=").append(a.getCostoDistancia())
                      .append(", cap=").append(a.getCapacidadMax())
                      .append(", activa=").append(a.isActiva()).append("]");
                    if (i < vecinos.size() - 1) {
                        sb.append(", ");
                    }
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    /** Construye una representación legible de la matriz de costos. */
    public String obtenerMatrizAdyacenciaTexto() {
        int n = idsOrdenados.size();
        StringBuilder sb = new StringBuilder("=== MATRIZ DE ADYACENCIA (COSTO/DISTANCIA) ===\n");
        if (n == 0) {
            sb.append("(vacía)\n");
            return sb.toString();
        }

        sb.append(String.format("%-8s", ""));
        for (String id : idsOrdenados) {
            sb.append(String.format("%-10s", id));
        }
        sb.append("\n");

        for (int i = 0; i < n; i++) {
            sb.append(String.format("%-8s", idsOrdenados.get(i)));
            for (int j = 0; j < n; j++) {
                double val = matrizCostos[i][j];
                if (Double.isInfinite(val)) {
                    sb.append(String.format("%-10s", "INF"));
                } else {
                    sb.append(String.format("%-10.2f", val));
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
