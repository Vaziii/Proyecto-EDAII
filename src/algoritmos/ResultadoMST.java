package algoritmos;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/** Contiene las aristas elegidas, el costo total y la conectividad del resultado. */
public class ResultadoMST<T> {
    private final List<AristaMST<T>> aristasSeleccionadas;
    private final double costoTotal;
    private final boolean esConexo;
    private final List<PasoMST<T>> pasos;

    /** Crea el resultado de un cálculo de árbol o bosque de expansión mínima. */
    public ResultadoMST(List<AristaMST<T>> aristasSeleccionadas, double costoTotal, boolean esConexo) {
        this(aristasSeleccionadas, costoTotal, esConexo, Collections.emptyList());
    }

    /** Crea el resultado y conserva la secuencia de decisiones del algoritmo. */
    public ResultadoMST(List<AristaMST<T>> aristasSeleccionadas, double costoTotal,
            boolean esConexo, List<PasoMST<T>> pasos) {
        this.aristasSeleccionadas = aristasSeleccionadas;
        this.costoTotal = costoTotal;
        this.esConexo = esConexo;
        this.pasos = Collections.unmodifiableList(new ArrayList<>(pasos));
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

    /** Devuelve la traza paso a paso del algoritmo que produjo el resultado. */
    public List<PasoMST<T>> getPasos() {
        return pasos;
    }
}
