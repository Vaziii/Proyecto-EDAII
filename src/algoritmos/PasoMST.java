package algoritmos;

/** Una decisión tomada por Prim o Kruskal durante el cálculo del MST. */
public final class PasoMST<T> {
    private final int numero;
    private final String arista;
    private final String accion;
    private final String componentes;
    private final double costoAcumulado;

    public PasoMST(int numero, String arista, String accion, String componentes, double costoAcumulado) {
        this.numero = numero;
        this.arista = arista;
        this.accion = accion;
        this.componentes = componentes;
        this.costoAcumulado = costoAcumulado;
    }

    public int getNumero() { return numero; }
    public String getArista() { return arista; }
    public String getAccion() { return accion; }
    public String getComponentes() { return componentes; }
    public double getCostoAcumulado() { return costoAcumulado; }
}
