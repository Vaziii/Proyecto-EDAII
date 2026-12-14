package algoritmos;

import java.util.List;
import java.util.Set;

public class GestorMST<T> {
    private final Set<T> vertices;
    private final List<AristaMST<T>> aristas;

    public GestorMST(Set<T> vertices, List<AristaMST<T>> aristas) {
        this.vertices = vertices;
        this.aristas = aristas;
    }

    /**
     * Activa o desactiva una arista entre origen y destino, y recalcula el MST.
     * @param usarKruskal true para recalcular con Kruskal, false para Prim.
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

    public ResultadoMST<T> recalcular(boolean usarKruskal) {
        if (usarKruskal) {
            return Kruskal.calcularMST(vertices, aristas);
        } else {
            T inicio = vertices.iterator().next();
            return Prim.calcularMST(vertices, aristas, inicio);
        }
    }
}