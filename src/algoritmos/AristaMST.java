package algoritmos;

public class AristaMST<T> implements Comparable<AristaMST<T>> {
    private final T origen;
    private final T destino;
    private final double peso;
    private boolean activa;

    public AristaMST(T origen, T destino, double peso) {
        this.origen = origen;
        this.destino = destino;
        this.peso = peso;
        this.activa = true; // Por defecto todas las aristas empiezan activas
    }

    public T getOrigen() { return origen; }
    public T getDestino() { return destino; }
    public double getPeso() { return peso; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    @Override
    public int compareTo(AristaMST<T> otra) {
        return Double.compare(this.peso, otra.peso);
    }

    @Override
    public String toString() {
        return origen + " --(" + peso + ")-- " + destino + (activa ? "" : " [INACTIVA]");
    }
}