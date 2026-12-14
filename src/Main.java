import vista.IntegracionRecorridos;
import vista.MenuGrafico;

import javax.swing.SwingUtilities;

/** Punto de entrada que conecta la vista con los algoritmos del proyecto. */
public final class Main {
    /** Evita crear instancias de la clase de inicio. */
    private Main() {
    }

    /** Inicializa la vista y conecta las funciones BFS y DFS. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuGrafico menu = new MenuGrafico();
            menu.conectarRecorridos(IntegracionRecorridos::ejecutarBfs, IntegracionRecorridos::ejecutarDfs);
            menu.mostrar();
        });
    }
}
