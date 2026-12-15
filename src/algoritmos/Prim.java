package algoritmos;

import java.util.*;

/** Calcula un árbol de expansión mínima a partir de un vértice inicial. */
public class Prim {

    /** Expande el árbol con la arista activa de menor peso disponible. */
    public static <T> ResultadoMST<T> calcularMST(Set<T> vertices, List<AristaMST<T>> aristas, T inicio) {
        if (vertices.isEmpty() || !vertices.contains(inicio)) {
            return new ResultadoMST<>(new ArrayList<>(), 0, false);
        }

        // Construir lista de adyacencia solo con aristas activas (grafo no dirigido)
        Map<T, List<AristaMST<T>>> adyacencia = new HashMap<>();
        for (T v : vertices) {
            adyacencia.put(v, new ArrayList<>());
        }
        for (AristaMST<T> a : aristas) {
            if (a.isActiva()) {
                adyacencia.get(a.getOrigen()).add(a);
                // Agregar dirección inversa para recorrer en ambos sentidos
                adyacencia.get(a.getDestino()).add(new AristaMST<>(a.getDestino(), a.getOrigen(), a.getPeso()));
            }
        }

        Set<T> visitados = new LinkedHashSet<>();
        PriorityQueue<AristaMST<T>> pq = new PriorityQueue<>();
        List<AristaMST<T>> mst = new ArrayList<>();
        List<PasoMST<T>> pasos = new ArrayList<>();
        double costoTotal = 0;

        visitados.add(inicio);
        pq.addAll(adyacencia.get(inicio));
        pasos.add(new PasoMST<>(1, "—", "Inicio en " + inicio, formatearNodos(visitados), 0));

        while (!pq.isEmpty() && visitados.size() < vertices.size()) {
            AristaMST<T> arista = pq.poll();
            T destino = arista.getDestino();

            if (visitados.contains(destino)) {
                pasos.add(new PasoMST<>(pasos.size() + 1, textoArista(arista),
                        "Descartar: el destino ya pertenece al árbol", formatearNodos(visitados), costoTotal));
                continue;
            }

            visitados.add(destino);
            mst.add(arista);
            costoTotal += arista.getPeso();
            pasos.add(new PasoMST<>(pasos.size() + 1, textoArista(arista),
                    "Agregar: conecta un nodo nuevo", formatearNodos(visitados), costoTotal));

            for (AristaMST<T> vecina : adyacencia.get(destino)) {
                if (!visitados.contains(vecina.getDestino())) {
                    pq.add(vecina);
                }
            }
        }

        boolean esConexo = (visitados.size() == vertices.size());
        return new ResultadoMST<>(mst, costoTotal, esConexo, pasos);
    }

    private static <T> String textoArista(AristaMST<T> arista) {
        return arista.getOrigen() + " — " + arista.getDestino() + " (" + arista.getPeso() + ")";
    }

    private static <T> String formatearNodos(Set<T> nodos) {
        List<String> nombres = new ArrayList<>();
        for (T nodo : nodos) nombres.add(String.valueOf(nodo));
        return nombres.toString();
    }
}
