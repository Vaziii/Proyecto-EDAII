package vista;

import algoritmos.AristaMST;
import algoritmos.BFS;
import algoritmos.DFS;
import algoritmos.PasoMST;
import algoritmos.PasoRecorrido;
import algoritmos.ResultadoRecorrido;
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
                    limpiarTrazas();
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
        ResultadoMST<String> resultadoKruskal = datos.calcularMST(nodos, true);
        ResultadoMST<String> resultadoPrim = datos.calcularMST(nodos, false);
        mostrarTrazaMst(vista.tablaPrim, resultadoPrim);
        mostrarTrazaMst(vista.tablaKruskal, resultadoKruskal);
        ResultadoMST<String> resultado = kruskal ? resultadoKruskal : resultadoPrim;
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
        if (datos == null) return;
        String desde = (String) vista.origen.getSelectedItem();
        String hasta = (String) vista.destino.getSelectedItem();
        try {
            ResultadoRecorrido traza = enAnchura
                    ? BFS.trazar(datos.grafo, desde) : DFS.trazar(datos.grafo, desde);
            mostrarTrazaRecorrido(enAnchura ? vista.tablaBfs : vista.tablaDfs, traza);
            mostrarRegresion(traza);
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
        DefaultTableModel vecinos = modelo("Nodo", "Nombre", "Tipo", "Secuencia de adyacencia");
        for (Nodo n : g.getNodos().values()) {
            StringJoiner salidas = new StringJoiner(" → ");
            salidas.add(n.getId());
            for (Arista a : g.obtenerVecinos(n.getId())) {
                if (a.isActiva()) salidas.add(a.getDestino());
            }
            salidas.add("NULL");
            vecinos.addRow(new Object[]{n.getId(), n.getNombre().replace('_', ' '),
                    n.getTipo().replace('_', ' '), salidas.toString()});
        }
        vista.lista.setModel(vecinos);
        ajustarAnchos(vista.lista, 80, 225, 140, 410);
    }

    /** Llena la matriz binaria y agrega grados de salida y entrada. */
    private void mostrarMatriz(Grafo g) {
        List<String> ids = g.getIdsOrdenados();
        java.util.Map<String, Integer> indice = new java.util.LinkedHashMap<>();
        for (int i = 0; i < ids.size(); i++) indice.put(ids.get(i), i);
        int[][] valores = new int[ids.size()][ids.size()];
        int[] filas = new int[ids.size()];
        int[] columnas = new int[ids.size()];
        for (String id : ids) {
            int i = indice.get(id);
            for (Arista arista : g.obtenerVecinos(id)) {
                if (!arista.isActiva()) continue;
                Integer j = indice.get(arista.getDestino());
                if (j != null) valores[i][j] = 1;
            }
        }
        DefaultTableModel costos = modelo("Origen");
        for (String id : ids) costos.addColumn(id);
        costos.addColumn("Σ fila · salida");
        for (int i = 0; i < ids.size(); i++) {
            Object[] fila = new Object[ids.size() + 2];
            fila[0] = ids.get(i);
            for (int j = 0; j < ids.size(); j++) {
                fila[j + 1] = valores[i][j];
                filas[i] += valores[i][j];
                columnas[j] += valores[i][j];
            }
            fila[ids.size() + 1] = filas[i];
            costos.addRow(fila);
        }
        Object[] totales = new Object[ids.size() + 2];
        totales[0] = "Σ columna · entrada";
        int totalAristas = 0;
        for (int j = 0; j < ids.size(); j++) {
            totales[j + 1] = columnas[j];
            totalAristas += columnas[j];
        }
        totales[ids.size() + 1] = totalAristas;
        costos.addRow(totales);
        vista.matriz.setModel(costos);
        for (int j = 0; j < vista.matriz.getColumnCount(); j++) vista.matriz.getColumnModel().getColumn(j).setMinWidth(80);
    }

    private void mostrarTrazaRecorrido(JTable tabla, ResultadoRecorrido resultado) {
        DefaultTableModel pasos = modelo("Paso", "FO · procesado", "Acción", "FI · frontera restante");
        for (PasoRecorrido paso : resultado.getPasos()) {
            pasos.addRow(new Object[]{paso.getNumero(), paso.getFrente(), paso.getAccion(),
                    paso.getFrontera().isEmpty() ? "[]" : paso.getFrontera().toString()});
        }
        tabla.setModel(pasos);
        ajustarAnchos(tabla, 55, 105, 310, 190);
    }

    private void mostrarRegresion(ResultadoRecorrido resultado) {
        DefaultTableModel regresion = modelo("Nodo", "Padre", "Tramos", "Camino reconstruido");
        for (String id : datos.grafo.getIdsOrdenados()) {
            Integer distancia = resultado.getDistancias().get(id);
            if (distancia == null) {
                regresion.addRow(new Object[]{id, "—", "∞", "Inalcanzable"});
            } else {
                String padre = resultado.getPadres().get(id);
                regresion.addRow(new Object[]{id, padre == null ? "—" : padre, distancia,
                        String.join(" → ", resultado.caminoHasta(id))});
            }
        }
        vista.tablaRegresion.setModel(regresion);
        ajustarAnchos(vista.tablaRegresion, 90, 90, 75, 330);
    }

    private void mostrarTrazaMst(JTable tabla, ResultadoMST<String> resultado) {
        DefaultTableModel pasos = modelo("Paso", "Arista candidata", "Decisión", "Componentes / nodos", "Costo acumulado");
        for (PasoMST<String> paso : resultado.getPasos()) {
            pasos.addRow(new Object[]{paso.getNumero(), paso.getArista(), paso.getAccion(),
                    paso.getComponentes(), numero.format(paso.getCostoAcumulado())});
        }
        tabla.setModel(pasos);
        ajustarAnchos(tabla, 50, 150, 190, 220, 105);
    }

    private void limpiarTrazas() {
        vista.tablaBfs.setModel(modelo("Paso", "FO · procesado", "Acción", "FI · frontera restante"));
        vista.tablaDfs.setModel(modelo("Paso", "FO · procesado", "Acción", "FI · frontera restante"));
        vista.tablaRegresion.setModel(modelo("Nodo", "Padre", "Tramos", "Camino reconstruido"));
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
        limpiarTrazaMst(vista.tablaPrim);
        limpiarTrazaMst(vista.tablaKruskal);
        vista.costo.setForeground(GRIS);
        vista.costo.setText("Sin nodos para el MST");
        vista.estado.setText("Selecciona todos los nodos para ampliar el alcance.");
        actualizarGrafico(java.util.Collections.emptyList());
    }

    private void limpiarTrazaMst(JTable tabla) {
        tabla.setModel(modelo("Paso", "Arista candidata", "Decisión", "Componentes / nodos", "Costo acumulado"));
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
        actualizarGrafico(resultado.getAristasSeleccionadas());
    }

    /** Sincroniza la visualización con las rutas actuales y las aristas del MST. */
    private void actualizarGrafico(List<AristaMST<String>> aristasSeleccionadas) {
        List<String[]> extremos = new java.util.ArrayList<>();
        for (AristaMST<String> arista : aristasSeleccionadas) {
            extremos.add(new String[]{arista.getOrigen(), arista.getDestino()});
        }
        vista.grafoPanel.actualizar(datos.grafo.getNodos().values(), datos.rutas, extremos);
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
