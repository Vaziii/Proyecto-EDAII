package algoritmos;

import java.util.*;
import modelo.Arista;
import modelo.Grafo;


public class BFS {

    public static Map<String, Integer> alcanceDesde(Grafo grafo, String origen) {
        Map<String, Integer> niveles = new LinkedHashMap<>();
        if (grafo.obtenerNodo(origen) == null) {
            return niveles;
        }

        List<String> cola = new ArrayList<>();
        int cabeza = 0;                 
        niveles.put(origen, 0);
        cola.add(origen);

        while (cabeza < cola.size()) {
            String actual = cola.get(cabeza);
            cabeza++;
            for (Arista a : grafo.obtenerVecinos(actual)) {
                if (!a.isActiva()) {
                    continue;
                }
                if (!niveles.containsKey(a.getDestino())) {
                    niveles.put(a.getDestino(), niveles.get(actual) + 1);
                    cola.add(a.getDestino());
                }
            }
        }
        return niveles;
    }

    public static List<String> nodosAlcanzables(Grafo grafo, String origen) {
        return new ArrayList<>(alcanceDesde(grafo, origen).keySet());
    }

    public static List<String> nodosInalcanzables(Grafo grafo, String origen) {
        Map<String, Integer> alcanzados = alcanceDesde(grafo, origen);
        List<String> resultado = new ArrayList<>();
        for (String id : grafo.getIdsOrdenados()) {
            if (!alcanzados.containsKey(id)) {
                resultado.add(id);
            }
        }
        return resultado;
    }

    
    public static boolean esConexaDesde(Grafo grafo, String origen) {
        return alcanceDesde(grafo, origen).size() == grafo.getNodos().size();
    }

    public static boolean esRedConexa(Grafo grafo) {
        if (grafo.getNodos().isEmpty()) {
            return true;
        }
        Map<String, List<String>> ady = DFS.construirAdyacenciaNoDirigida(grafo);
        String inicio = grafo.getIdsOrdenados().get(0);

        Map<String, Boolean> visitados = new HashMap<>();
        List<String> cola = new ArrayList<>();
        int cabeza = 0;
        visitados.put(inicio, true);
        cola.add(inicio);

        while (cabeza < cola.size()) {
            String actual = cola.get(cabeza);
            cabeza++;
            for (String vecino : ady.get(actual)) {
                if (!visitados.containsKey(vecino)) {
                    visitados.put(vecino, true);
                    cola.add(vecino);
                }
            }
        }
        return visitados.size() == grafo.getNodos().size();
    }
}
