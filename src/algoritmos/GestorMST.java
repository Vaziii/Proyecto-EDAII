package algoritmos;

import java.util.List;
import java.util.Set;

/** Administra las aristas activas y delega el cálculo en Prim o Kruskal. */
public class GestorMST<T> {
    private final Set<T> vertices;
    private final List<AristaMST<T>> aristas;

    /** Crea un gestor con el conjunto de vértices y las aristas del grafo. */
    public GestorMST(Set<T> vertices, List<AristaMST<T>> aristas) {
        this.vertices = vertices;
        this.aristas = aristas;
    }

    /**
     * Cambia el estado de la ruta entre dos vértices y vuelve a calcular el MST.
     *
     * @param usarKruskal true para usar Kruskal; false para usar Prim.
     */
    public ResultadoMST<T> cambiarEstadoAristaYRecalcular(T origen, T destino, boolean activar, boolean usarKruskal) {
        for (AristaMST<T> a : aristas) {
            boolean coincide = (a.getOrigen().equals(origen) && a.getDestino().equals(destino))
                            || (a.getOrigen().equals(destino) && a.getDestino().equals(origen));
            if (coincide) {
                a.setActiva(activar);
            }
        }
        return recalcular(usarKruskal);
    }

    /** Ejecuta el algoritmo elegido sobre el estado actual del grafo. */
    public ResultadoMST<T> recalcular(boolean usarKruskal) {
        if (usarKruskal) {
            return Kruskal.calcularMST(vertices, aristas);
        } else {
            T inicio = vertices.iterator().next();
            return Prim.calcularMST(vertices, aristas, inicio);
        }
    }
}
