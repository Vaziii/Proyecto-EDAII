import algoritmos.BFS;
import algoritmos.DFS;
import modelo.Grafo;
import vista.MenuGrafico;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/** Punto de entrada que conecta la vista con los algoritmos del proyecto. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuGrafico menu = new MenuGrafico();
            menu.conectarRecorridos(Main::ejecutarBfs, Main::ejecutarDfs);
            menu.mostrar();
        });
    }

    private static String ejecutarBfs(Grafo grafo, String origen, String destino) {
        Map<String, Integer> niveles = BFS.alcanceDesde(grafo, origen);
        if (niveles.isEmpty()) {
            return "El origen seleccionado no existe en la red.";
        }

        StringBuilder resultado = new StringBuilder("Alcance BFS desde ")
                .append(origen).append(":\n");
        for (Map.Entry<String, Integer> entrada : niveles.entrySet()) {
            resultado.append("• ").append(entrada.getKey())
                    .append(" — ").append(entrada.getValue())
                    .append(entrada.getValue() == 1 ? " tramo\n" : " tramos\n");
        }
        if (destino != null) {
            Integer distancia = niveles.get(destino);
            resultado.append("\nDestino ").append(destino).append(": ")
                    .append(distancia == null ? "inalcanzable" : "alcanzable en " + distancia + " tramos");
        }
        return resultado.toString();
    }

    private static String ejecutarDfs(Grafo grafo, String origen) {
        List<String> recorrido = DFS.recorrerDesde(grafo, origen);
        if (recorrido.isEmpty()) {
            return "El origen seleccionado no existe en la red.";
        }

        StringJoiner orden = new StringJoiner(" → ");
        for (String id : recorrido) orden.add(id);
        StringBuilder resultado = new StringBuilder("Recorrido DFS desde ")
                .append(origen).append(":\n").append(orden)
                .append("\n\nCiclo dirigido: ");
        List<String> ciclo = DFS.encontrarCiclo(grafo);
        resultado.append(ciclo == null ? "no detectado" : String.join(" → ", ciclo));
        resultado.append("\n\nComponentes conexos (tratando las rutas como no dirigidas):\n");
        int numero = 1;
        for (List<String> componente : DFS.componentesConexos(grafo)) {
            resultado.append(numero++).append(". ").append(String.join(", ", componente)).append('\n');
        }
        return resultado.toString();
    }
}
