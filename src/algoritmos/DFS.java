package algoritmos;

import java.util.*;
import modelo.Arista;
import modelo.Grafo;

public class DFS {

    private enum Color { BLANCO, GRIS, NEGRO }

    public static boolean tieneCiclos(Grafo grafo) {
        return encontrarCiclo(grafo) != null;
    }

    public static List<String> encontrarCiclo(Grafo grafo) {
        Map<String, Color> color = new HashMap<>();
        Map<String, String> padre = new HashMap<>();
        for (String id : grafo.getIdsOrdenados()) {
            color.put(id, Color.BLANCO);
        }

        for (String id : grafo.getIdsOrdenados()) {
            if (color.get(id) == Color.BLANCO) {
                List<String> ciclo = visitarCiclo(grafo, id, color, padre);
                if (ciclo != null) {
                    return ciclo;
                }
            }
        }
        return null;
    }

    private static List<String> visitarCiclo(Grafo grafo, String actual,
            Map<String, Color> color, Map<String, String> padre) {
        color.put(actual, Color.GRIS);

        for (Arista a : grafo.obtenerVecinos(actual)) {
            if (!a.isActiva()) {
                continue;
            }
            String vecino = a.getDestino();

            if (color.get(vecino) == Color.GRIS) {
                List<String> ciclo = new ArrayList<>();
                ciclo.add(vecino);
                List<String> camino = new ArrayList<>();
                String x = actual;
                while (!x.equals(vecino)) {
                    camino.add(x);
                    x = padre.get(x);
                }
                for (int i = camino.size() - 1; i >= 0; i--) {
                    ciclo.add(camino.get(i));
                }
                ciclo.add(vecino);
                return ciclo;
            }
            if (color.get(vecino) == Color.BLANCO) {
                padre.put(vecino, actual);
                List<String> ciclo = visitarCiclo(grafo, vecino, color, padre);
                if (ciclo != null) {
                    return ciclo;
                }
            }
        }
        color.put(actual, Color.NEGRO);
        return null;
    }

    public static List<List<String>> componentesConexos(Grafo grafo) {
        Map<String, List<String>> ady = construirAdyacenciaNoDirigida(grafo);
        Map<String, Boolean> visitados = new HashMap<>();
        List<List<String>> componentes = new ArrayList<>();

        for (String id : grafo.getIdsOrdenados()) {
            if (!visitados.containsKey(id)) {
                List<String> componente = new ArrayList<>();
                visitarComponente(id, ady, visitados, componente);
                componentes.add(componente);
            }
        }
        return componentes;
    }

    private static void visitarComponente(String actual, Map<String, List<String>> ady,
            Map<String, Boolean> visitados, List<String> componente) {
        visitados.put(actual, true);
        componente.add(actual);
        for (String vecino : ady.get(actual)) {
            if (!visitados.containsKey(vecino)) {
                visitarComponente(vecino, ady, visitados, componente);
            }
        }
    }

    public static int contarComponentes(Grafo grafo) {
        return componentesConexos(grafo).size();
    }

    public static boolean esConexo(Grafo grafo) {
        return contarComponentes(grafo) <= 1;
    }

 
    public static List<String> recorrerDesde(Grafo grafo, String origen) {
        List<String> orden = new ArrayList<>();
        if (grafo.obtenerNodo(origen) != null) {
            visitar(grafo, origen, new HashMap<>(), orden);
        }
        return orden;
    }

    private static void visitar(Grafo grafo, String actual, Map<String, Boolean> visitados, List<String> orden) {
        visitados.put(actual, true);
        orden.add(actual);
        for (Arista a : grafo.obtenerVecinos(actual)) {
            if (a.isActiva() && !visitados.containsKey(a.getDestino())) {
                visitar(grafo, a.getDestino(), visitados, orden);
            }
        }
    }

    static Map<String, List<String>> construirAdyacenciaNoDirigida(Grafo grafo) {
        Map<String, List<String>> ady = new LinkedHashMap<>();
        for (String id : grafo.getIdsOrdenados()) {
            ady.put(id, new ArrayList<>());
        }
        for (String id : grafo.getIdsOrdenados()) {
            for (Arista a : grafo.obtenerVecinos(id)) {
                if (a.isActiva()) {
                    ady.get(a.getOrigen()).add(a.getDestino());
                    ady.get(a.getDestino()).add(a.getOrigen());
                }
            }
        }
        return ady;
    }
}