package vista;

import algoritmos.AristaMST;
import algoritmos.ResultadoMST;
import modelo.Arista;
import modelo.Grafo;
import modelo.Nodo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.text.DecimalFormat;
import java.util.List;
import java.util.StringJoiner;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

import static vista.MenuGrafico.*;

/** Coordina los eventos de la interfaz, los datos cargados y los algoritmos. */
final class ControladorMenu {
    private final MenuGrafico vista;
    private final DecimalFormat numero = new DecimalFormat("0.######");
    private DatosRed datos;
    private MenuGrafico.BFS bfs;
    private MenuGrafico.DFS dfs;

    /** Registra las acciones de los botones y las listas de selección. */
    ControladorMenu(MenuGrafico vista) {
        this.vista = vista;

        vista.cargar.addActionListener(e -> elegirArchivos());
        vista.cambiar.addActionListener(e -> cambiarRuta());
        vista.rutas.getSelectionModel().addListSelectionListener(e -> actualizarBoton());
        vista.calcular.addActionListener(e -> calcularMST());
        vista.metodo.addActionListener(e -> calcularMST());
        vista.alcance.addActionListener(e -> calcularMST());
        vista.origen.addActionListener(e -> vista.salida.setText(""));
        vista.destino.addActionListener(e -> vista.salida.setText(""));
        vista.verBfs.addActionListener(e -> recorrer(true));
        vista.verDfs.addActionListener(e -> recorrer(false));
        conectarRecorridos(null, null);
    }

    // Carga de archivos y simulación de cierres.
    /** Solicita primero el CSV de nodos y después el de aristas. */
    private void elegirArchivos() {
        File nodos = vista.elegirCSV("1 de 2 · Selecciona el CSV de nodos", new File("datos"));
        if (nodos == null) return;
        File aristas = vista.elegirCSV("2 de 2 · Selecciona el CSV de aristas", nodos.getParentFile());
        if (aristas == null) return;
        if (nodos.equals(aristas)) {
            vista.error("Selecciona dos archivos distintos.");
            return;
        }
        cargarCSV(nodos, aristas);
    }

    /** Carga la red y actualiza las tablas y opciones de recorrido. */
    private void cargarCSV(File nodos, File aristas) {
        actualizar(() -> DatosRed.cargar(nodos, aristas), () -> {
            vista.archivos.setText(nodos.getName() + "   /   " + aristas.getName());
            String[] ids = datos.grafo.getIdsOrdenados().toArray(new String[0]);
            vista.origen.setModel(new DefaultComboBoxModel<>(ids));
            vista.destino.setModel(new DefaultComboBoxModel<>(ids));
            vista.destino.setSelectedIndex(ids.length - 1);
            vista.habilitarVistas();
            if (!datos.rutas.isEmpty()) vista.rutas.setRowSelectionInterval(0, 0);
        });
    }

    /** Cierra o reabre la ruta seleccionada y reconstruye la red. */
    private void cambiarRuta() {
        int fila = vista.rutas.getSelectedRow();
        if (fila < 0) return;
        DatosRed anterior = datos;
        actualizar(() -> anterior.cambiarRuta(fila),
                () -> vista.rutas.setRowSelectionInterval(fila, fila));
    }

    /** Ajusta el texto del botón según el estado de la ruta seleccionada. */
    private void actualizarBoton() {
        int fila = vista.rutas.getSelectedRow();
        boolean elegida = datos != null && fila >= 0 && fila < datos.rutas.size();
        vista.cambiar.setEnabled(elegida && vista.cargar.isEnabled());
        if (!elegida) {
            vista.cambiar.setText("Cerrar ruta");
            return;
        }
        boolean abierta = datos.rutas.get(fila).isActiva();
        vista.cambiar.setText(abierta ? "Cerrar ruta" : "Reabrir ruta");
    }

    // La lectura y la reconstrucción se hacen en segundo plano. Si fallan,
    // la ventana mantiene los datos anteriores y permite volver a intentar.
    /** Ejecuta una actualización en segundo plano para no bloquear la ventana. */
    private void actualizar(Callable<DatosRed> tarea, Runnable alTerminar) {
        vista.cargar.setEnabled(false);
        vista.cambiar.setEnabled(false);
        String anterior = vista.resumen.getText();
        vista.resumen.setText("Actualizando…");
        new SwingWorker<DatosRed, Void>() {
            @Override
            protected DatosRed doInBackground() throws Exception {
                return tarea.call();
            }

            @Override
            protected void done() {
                try {
                    datos = get();
                    mostrarLista(datos.grafo);
                    mostrarMatriz(datos.grafo);
                    mostrarRutas(datos);
                    alTerminar.run();
                    vista.salida.setText("");
                    calcularMST();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    vista.resumen.setText(anterior);
                } catch (ExecutionException ex) {
                    vista.resumen.setText(anterior);
                    Throwable causa = ex.getCause();
                    vista.error(causa instanceof NumberFormatException
                            ? "Revisa el costo y la capacidad. Usa un punto para los decimales."
                            : causa.getMessage());
                } finally {
                    vista.cargar.setEnabled(true);
                    actualizarBoton();
                }
            }
        }.execute();
    }

    // Llamadas a los algoritmos del proyecto.
    /** Calcula y presenta el árbol o bosque de expansión mínima. */
    private void calcularMST() {
        if (datos == null) return;
        boolean todos = vista.alcance.getSelectedIndex() == 1;
        boolean kruskal = vista.metodo.getSelectedIndex() == 0;
        Set<String> nodos = datos.nodosMST(todos);
        if (nodos.isEmpty()) {
            sinNodosMST();
            return;
        }
        ResultadoMST<String> resultado = datos.calcularMST(nodos, kruskal);
        String inicio = nodos.iterator().next();
        mostrarMST(resultado, nodos.size(), inicio, kruskal);
    }

    /** Registra los recorridos que Main conecta con la interfaz. */
    void conectarRecorridos(MenuGrafico.BFS bfs, MenuGrafico.DFS dfs) {
        this.bfs = bfs;
        this.dfs = dfs;
        vista.verBfs.setEnabled(bfs != null);
        vista.verDfs.setEnabled(dfs != null);
        if (bfs == null && dfs == null) vista.aviso.setText("BFS y DFS aún no están conectados.");
        else if (bfs == null) vista.aviso.setText("BFS aún no está conectado.");
        else if (dfs == null) vista.aviso.setText("DFS aún no está conectado.");
        else vista.aviso.setText("Nota: DFS usa únicamente el nodo de origen.");
    }

    /** Ejecuta el recorrido elegido y presenta su resultado. */
    private void recorrer(boolean enAnchura) {
        String desde = (String) vista.origen.getSelectedItem();
        String hasta = (String) vista.destino.getSelectedItem();
        try {
            String resultado = enAnchura ? bfs.ejecutar(datos.grafo, desde, hasta) : dfs.ejecutar(datos.grafo, desde);
            vista.salida.setText(resultado == null || resultado.trim().isEmpty() ? "Sin resultados." : resultado);
            vista.salida.setCaretPosition(0);
        } catch (RuntimeException ex) {
            vista.salida.setText("");
            vista.error("No se pudo completar el recorrido. " + ex.getMessage());
        }
    }

    // Actualización de tablas y resultados.
    /** Llena la tabla con los nodos y sus destinos activos. */
    private void mostrarLista(Grafo g) {
        DefaultTableModel vecinos = modelo("Origen", "Nombre", "Tipo", "Destinos (costo · capacidad)");
        for (Nodo n : g.getNodos().values()) {
            StringJoiner salidas = new StringJoiner("     ");
            for (Arista a : g.obtenerVecinos(n.getId())) {
                salidas.add(a.getDestino() + " (" + numero.format(a.getCostoDistancia())
                        + " · " + numero.format(a.getCapacidadMax()) + ")");
            }
            vecinos.addRow(new Object[]{n.getId(), n.getNombre().replace('_', ' '),
                    n.getTipo().replace('_', ' '), salidas.setEmptyValue("Sin salidas").toString()});
        }
        vista.lista.setModel(vecinos);
        ajustarAnchos(vista.lista, 80, 225, 140, 360);
    }

    /** Llena la matriz de costos y representa como ∞ las rutas inexistentes. */
    private void mostrarMatriz(Grafo g) {
        List<String> ids = g.getIdsOrdenados();
        DefaultTableModel costos = modelo("Origen");
        for (String id : ids) costos.addColumn(id);
        double[][] valores = g.getMatrizCostos();
        for (int i = 0; i < ids.size(); i++) {
            Object[] fila = new Object[ids.size() + 1];
            fila[0] = ids.get(i);
            for (int j = 0; j < ids.size(); j++) {
                fila[j + 1] = Double.isInfinite(valores[i][j]) ? "∞" : numero.format(valores[i][j]);
            }
            costos.addRow(fila);
        }
        vista.matriz.setModel(costos);
        for (int j = 0; j < vista.matriz.getColumnCount(); j++) vista.matriz.getColumnModel().getColumn(j).setMinWidth(80);
    }

    /** Muestra todas las rutas, incluidas las que se encuentran cerradas. */
    private void mostrarRutas(DatosRed datos) {
        DefaultTableModel tramos = modelo("Origen", "Destino", "Costo", "Capacidad", "Estado");
        int abiertas = 0;
        for (Arista a : datos.rutas) {
            if (a.isActiva()) abiertas++;
            tramos.addRow(new Object[]{a.getOrigen(), a.getDestino(), numero.format(a.getCostoDistancia()),
                    numero.format(a.getCapacidadMax()), a.isActiva() ? "Abierta" : "Cerrada"});
        }
        vista.resumen.setText(datos.grafo.getNodos().size() + " nodos    /    " + abiertas + " de " + datos.rutas.size() + " rutas abiertas");
        vista.rutas.setModel(tramos);
        ajustarAnchos(vista.rutas, 70, 75, 65, 95, 75);
    }

    /** Informa que el alcance elegido no contiene nodos para calcular el MST. */
    private void sinNodosMST() {
        vista.arbol.setModel(modelo("Extremo A", "Extremo B", "Costo"));
        vista.costo.setForeground(GRIS);
        vista.costo.setText("Sin nodos para el MST");
        vista.estado.setText("Selecciona todos los nodos para ampliar el alcance.");
    }

    /** Presenta las aristas elegidas, el costo y la conectividad resultante. */
    private void mostrarMST(ResultadoMST<String> resultado, int nodos, String inicio, boolean kruskal) {
        DefaultTableModel seleccion = modelo("Extremo A", "Extremo B", "Costo");
        vista.arbol.setModel(seleccion);
        for (AristaMST<String> a : resultado.getAristasSeleccionadas()) {
            seleccion.addRow(new Object[]{a.getOrigen(), a.getDestino(), numero.format(a.getPeso())});
        }
        boolean conexa = resultado.isEsConexo();
        vista.costo.setForeground(conexa ? VERDE : ROJO);
        vista.costo.setText((conexa ? "Costo mínimo: " : "Costo parcial: ") + numero.format(resultado.getCostoTotal()));
        if (conexa) {
            vista.estado.setText("Red conexa · " + nodos + (nodos == 1 ? " nodo" : " nodos")
                    + " · " + seleccion.getRowCount() + (seleccion.getRowCount() == 1 ? " arista" : " aristas"));
        } else {
            vista.estado.setText(kruskal ? "Red desconectada. Se muestra el bosque mínimo."
                    : "Red desconectada. Solo se muestra la componente de " + inicio + ".");
        }
    }

    /** Crea un modelo de tabla de solo lectura con las columnas indicadas. */
    private static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }

    /** Define anchos preferidos para las columnas de una tabla. */
    private static void ajustarAnchos(JTable tabla, int... anchos) {
        for (int i = 0; i < anchos.length; i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
    }
}
