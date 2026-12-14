package vista;

import algoritmos.AristaMST;
import algoritmos.GestorMST;
import algoritmos.ResultadoMST;
import modelo.Arista;
import modelo.Grafo;
import modelo.Nodo;
import util.LectorArchivos;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Guarda todas las rutas para la simulación. El grafo solo recibe las abiertas.
 * Así la lista, la matriz y los recorridos usan la misma red.
 */
final class DatosRed {
    final Grafo grafo = new Grafo();
    final List<Arista> rutas;

    /** Valida los datos y crea el grafo a partir de las rutas abiertas. */
    private DatosRed(Iterable<Nodo> nodos, List<Arista> rutas) {
        this.rutas = rutas;
        for (Nodo n : nodos) {
            if (n.getId().isEmpty() || grafo.obtenerNodo(n.getId()) != null) {
                throw new IllegalArgumentException("ID de nodo vacío o repetido: " + n.getId());
            }
            grafo.agregarNodo(n);
        }
        if (grafo.getNodos().isEmpty()) {
            throw new IllegalArgumentException("No hay nodos. Revisa el archivo y su encabezado.");
        }
        for (Arista a : rutas) {
            if (grafo.obtenerNodo(a.getOrigen()) == null || grafo.obtenerNodo(a.getDestino()) == null) {
                throw new IllegalArgumentException("Ruta con nodo desconocido: " + a.getOrigen() + " → " + a.getDestino());
            }
            if (!Double.isFinite(a.getCostoDistancia()) || !Double.isFinite(a.getCapacidadMax())) {
                throw new IllegalArgumentException("Hay un costo o una capacidad no válidos.");
            }
            if (a.isActiva()) grafo.agregarArista(a);
        }
    }

    /** Carga los dos CSV y construye una red lista para la interfaz. */
    static DatosRed cargar(File nodos, File aristas) throws IOException {
        return new DatosRed(LectorArchivos.leerNodos(nodos.getPath()),
                LectorArchivos.leerAristas(aristas.getPath()));
    }

    // Grafo no recalcula la matriz al modificar el atributo activa.
    // Reconstruir con la API del modelo también permite reabrir una ruta.
    /** Devuelve una red nueva con el estado de la ruta seleccionada invertido. */
    DatosRed cambiarRuta(int fila) {
        List<Arista> copia = new ArrayList<>(rutas);
        Arista a = rutas.get(fila);
        copia.set(fila, new Arista(a.getOrigen(), a.getDestino(), a.getCostoDistancia(),
                a.getCapacidadMax(), !a.isActiva()));
        return new DatosRed(grafo.getNodos().values(), copia);
    }

    // Por defecto la red troncal incluye bodegas y centros.
    /** Selecciona los vértices del MST según el alcance elegido en la vista. */
    Set<String> nodosMST(boolean todos) {
        Set<String> vertices = new LinkedHashSet<>();
        for (Nodo nodo : grafo.getNodos().values()) {
            String tipo = nodo.getTipo();
            if (todos || "bodega".equalsIgnoreCase(tipo) || "centro".equalsIgnoreCase(tipo)) {
                vertices.add(nodo.getId());
            }
        }
        return vertices;
    }

    // Convierte las rutas del modelo al formato que reciben Kruskal y Prim.
    /** Calcula el árbol o bosque mínimo con las rutas abiertas del alcance elegido. */
    ResultadoMST<String> calcularMST(Set<String> vertices, boolean usarKruskal) {
        List<AristaMST<String>> enlaces = new ArrayList<>();
        for (Arista a : rutas) {
            if (a.isActiva() && vertices.contains(a.getOrigen()) && vertices.contains(a.getDestino())) {
                enlaces.add(new AristaMST<>(a.getOrigen(), a.getDestino(), a.getCostoDistancia()));
            }
        }
        GestorMST<String> gestor = new GestorMST<>(vertices, enlaces);
        return gestor.recalcular(usarKruskal);
    }
}
