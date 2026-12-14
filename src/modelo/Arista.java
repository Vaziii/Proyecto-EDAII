package modelo;

/** Representa una ruta dirigida entre dos nodos de la red. */
public class Arista {
    private String origen;
    private String destino;
    private double costoDistancia;
    private double capacidadMax;
    private boolean activa;

    /** Crea una ruta con su costo, capacidad máxima y estado inicial. */
    public Arista(String origen, String destino, double costoDistancia, double capacidadMax, boolean activa) {
        this.origen = origen;
        this.destino = destino;
        this.costoDistancia = costoDistancia;
        this.capacidadMax = capacidadMax;
        this.activa = activa;
    }

    /** Devuelve el nodo desde el que sale la ruta. */
    public String getOrigen() {
        return origen;
    }

    /** Devuelve el nodo al que llega la ruta. */
    public String getDestino() {
        return destino;
    }

    /** Devuelve el costo o la distancia asociados a la ruta. */
    public double getCostoDistancia() {
        return costoDistancia;
    }

    /** Devuelve la capacidad máxima de la ruta. */
    public double getCapacidadMax() {
        return capacidadMax;
    }

    /** Indica si la ruta está abierta. */
    public boolean isActiva() {
        return activa;
    }

    /** Cambia el estado de la ruta para simular su cierre o reapertura. */
    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    /** Devuelve los extremos, el costo, la capacidad y el estado de la ruta. */
    @Override
    public String toString() {
        return origen + " -> " + destino + " [costo=" + costoDistancia + ", cap=" + capacidadMax + ", activa=" + activa + "]";
    }
}
