package algoritmos;

/** Arista ponderada que pueden ordenar los algoritmos de expansión mínima. */
public class AristaMST<T> implements Comparable<AristaMST<T>> {
    private final T origen;
    private final T destino;
    private final double peso;
    private boolean activa;

    /** Crea una arista activa con los extremos y el peso indicados. */
    public AristaMST(T origen, T destino, double peso) {
        this.origen = origen;
        this.destino = destino;
        this.peso = peso;
        this.activa = true; // Las rutas se consideran disponibles al crear el grafo.
    }

    /** Devuelve el vértice de origen. */
    public T getOrigen() {
        return origen;
    }

    /** Devuelve el vértice de destino. */
    public T getDestino() {
        return destino;
    }

    /** Devuelve el peso de la arista. */
    public double getPeso() {
        return peso;
    }

    /** Indica si la arista está disponible para el cálculo. */
    public boolean isActiva() {
        return activa;
    }

    /** Activa o desactiva la arista. */
    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    /** Ordena las aristas de menor a mayor peso. */
    @Override
    public int compareTo(AristaMST<T> otra) {
        return Double.compare(this.peso, otra.peso);
    }

    /** Devuelve los extremos, el peso y el estado de la arista. */
    @Override
    public String toString() {
        return origen + " --(" + peso + ")-- " + destino + (activa ? "" : " [INACTIVA]");
    }
}
