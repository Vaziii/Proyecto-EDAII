package algoritmos;

import java.util.*;
import modelo.Arista;
import modelo.Grafo;


/** Recorre la red por niveles usando sus rutas activas y dirigidas. */
public class BFS {

    /** Ejecuta BFS y conserva la cola y los padres para mostrar cada paso. */
    public static ResultadoRecorrido trazar(Grafo grafo, String origen) {
        List<PasoRecorrido> pasos = new ArrayList<>();
        List<String> orden = new ArrayList<>();
        Map<String, Integer> distancias = new LinkedHashMap<>();
        Map<String, String> padres = new LinkedHashMap<>();
        if (grafo.obtenerNodo(origen) == null) {
            return new ResultadoRecorrido(pasos, orden, distancias, padres);
        }

        List<String> cola = new ArrayList<>();
        cola.add(origen);
        distancias.put(origen, 0);
        int cabeza = 0;
        while (cabeza < cola.size()) {
            String actual = cola.get(cabeza++);
            orden.add(actual);
            List<String> descubiertos = new ArrayList<>();
            for (Arista arista : grafo.obtenerVecinos(actual)) {
                String vecino = arista.getDestino();
                if (arista.isActiva() && !distancias.containsKey(vecino)) {
                    distancias.put(vecino, distancias.get(actual) + 1);
                    padres.put(vecino, actual);
                    cola.add(vecino);
                    descubiertos.add(vecino + " (dist. " + distancias.get(vecino) + ")");
                }
            }
            String accion = descubiertos.isEmpty() ? "Descubrir: NULL"
                    : "Descubrir: " + String.join(", ", descubiertos);
            pasos.add(new PasoRecorrido(pasos.size() + 1, actual, accion,
                    new ArrayList<>(cola.subList(cabeza, cola.size()))));
        }
        return new ResultadoRecorrido(pasos, orden, distancias, padres);
    }

    /** Devuelve la cantidad mínima de tramos activos desde el origen a cada nodo alcanzable. */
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

    /** Devuelve, en orden de visita, los nodos alcanzables desde el origen. */
    public static List<String> nodosAlcanzables(Grafo grafo, String origen) {
        return new ArrayList<>(alcanceDesde(grafo, origen).keySet());
    }

    /** Devuelve los nodos de la red que no se alcanzan desde el origen. */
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

    
    /** Indica si el origen alcanza todos los nodos siguiendo las rutas dirigidas. */
    public static boolean esConexaDesde(Grafo grafo, String origen) {
        return alcanceDesde(grafo, origen).size() == grafo.getNodos().size();
    }

    /** Comprueba la conectividad global tratando cada ruta activa como no dirigida. */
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
