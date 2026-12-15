package algoritmos;

import java.util.*;

/** Calcula árboles o bosques de expansión mínima con el algoritmo de Kruskal. */
public class Kruskal {

    /** Ordena las aristas por peso y une componentes sin formar ciclos. */
    public static <T> ResultadoMST<T> calcularMST(Set<T> vertices, List<AristaMST<T>> aristas) {
        List<AristaMST<T>> aristasActivas = new ArrayList<>();
        for (AristaMST<T> a : aristas) {
            if (a.isActiva()) {
                aristasActivas.add(a);
            }
        }

        Collections.sort(aristasActivas);

        Map<T, T> padre = new HashMap<>();
        for (T v : vertices) {
            padre.put(v, v);
        }

        List<AristaMST<T>> mst = new ArrayList<>();
        List<PasoMST<T>> pasos = new ArrayList<>();
        double costoTotal = 0;

        for (AristaMST<T> arista : aristasActivas) {
            T raizOrigen = encontrar(padre, arista.getOrigen());
            T raizDestino = encontrar(padre, arista.getDestino());
            String accion;

            if (!raizOrigen.equals(raizDestino)) {
                mst.add(arista);
                costoTotal += arista.getPeso();
                padre.put(raizOrigen, raizDestino); // Unión
                accion = "Seleccionar: une dos componentes";
            } else {
                accion = "Rechazar: formaría un ciclo";
            }
            pasos.add(new PasoMST<>(pasos.size() + 1, textoArista(arista), accion,
                    formatearComponentes(vertices, padre), costoTotal));
        }

        boolean esConexo = (vertices.isEmpty()) || (mst.size() == vertices.size() - 1);
        return new ResultadoMST<>(mst, costoTotal, esConexo, pasos);
    }

    private static <T> String textoArista(AristaMST<T> arista) {
        return arista.getOrigen() + " — " + arista.getDestino() + " (" + arista.getPeso() + ")";
    }

    private static <T> String formatearComponentes(Set<T> vertices, Map<T, T> padre) {
        Map<T, List<T>> grupos = new LinkedHashMap<>();
        for (T vertice : vertices) {
            T raiz = encontrar(padre, vertice);
            grupos.computeIfAbsent(raiz, k -> new ArrayList<>()).add(vertice);
        }
        List<String> resultado = new ArrayList<>();
        for (List<T> grupo : grupos.values()) resultado.add(grupo.toString());
        return resultado.toString();
    }

    /** Busca la raíz del componente y comprime el camino para acelerar consultas. */
    private static <T> T encontrar(Map<T, T> padre, T nodo) {
        if (!padre.get(nodo).equals(nodo)) {
            padre.put(nodo, encontrar(padre, padre.get(nodo))); // Compresión de caminos
        }
        return padre.get(nodo);
    }
}
