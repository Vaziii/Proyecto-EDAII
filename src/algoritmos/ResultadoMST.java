package algoritmos;

import java.util.List;

/** Contiene las aristas elegidas, el costo total y la conectividad del resultado. */
public class ResultadoMST<T> {
    private final List<AristaMST<T>> aristasSeleccionadas;
    private final double costoTotal;
    private final boolean esConexo;

    /** Crea el resultado de un cálculo de árbol o bosque de expansión mínima. */
    public ResultadoMST(List<AristaMST<T>> aristasSeleccionadas, double costoTotal, boolean esConexo) {
        this.aristasSeleccionadas = aristasSeleccionadas;
        this.costoTotal = costoTotal;
        this.esConexo = esConexo;
    }

    /** Devuelve las aristas que forman el árbol o bosque calculado. */
    public List<AristaMST<T>> getAristasSeleccionadas() {
        return aristasSeleccionadas;
    }

    /** Devuelve la suma de los pesos de las aristas seleccionadas. */
    public double getCostoTotal() {
        return costoTotal;
    }

    /** Indica si la solución alcanza todos los vértices seleccionados. */
    public boolean isEsConexo() {
        return esConexo;
    }
}
