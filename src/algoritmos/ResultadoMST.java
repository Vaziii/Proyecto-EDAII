package algoritmos;

import java.util.List;

public class ResultadoMST<T> {
    private final List<AristaMST<T>> aristasSeleccionadas;
    private final double costoTotal;
    private final boolean esConexo;

    public ResultadoMST(List<AristaMST<T>> aristasSeleccionadas, double costoTotal, boolean esConexo) {
        this.aristasSeleccionadas = aristasSeleccionadas;
        this.costoTotal = costoTotal;
        this.esConexo = esConexo;
    }

    public List<AristaMST<T>> getAristasSeleccionadas() {
        return aristasSeleccionadas;
    }

    public double getCostoTotal() {
        return costoTotal;
    }

    public boolean isEsConexo() {
        return esConexo;
    }
}