package vista;

import modelo.Grafo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.File;

/** Ventana Swing para cargar la red y consultar sus rutas y algoritmos. */
public final class MenuGrafico extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient ControladorMenu controlador;

    static final Color AZUL = new Color(45, 45, 45);
    static final Color VERDE = new Color(46, 125, 50);
    static final Color ROJO = new Color(178, 59, 59);
    static final Color FONDO = UIManager.getColor("Panel.background");
    static final Color GRIS = new Color(90, 90, 90);
    static final Color BLANCO = Color.WHITE;

    /** Adaptador que permite conectar BFS sin acoplar el algoritmo a la vista. */
    @FunctionalInterface
    public interface BFS {
        String ejecutar(Grafo grafo, String origen, String destino);
    }

    /** Adaptador que permite conectar DFS sin acoplar el algoritmo a la vista. */
    @FunctionalInterface
    public interface DFS {
        String ejecutar(Grafo grafo, String origen);
    }

    final JLabel archivos = new JLabel("Ningún archivo cargado");
    final JLabel resumen = new JLabel("Sin datos");
    final JButton cargar = new JButton("Cargar archivos CSV...");
    private final JTabbedPane pestanas = new JTabbedPane();
    final JTable lista = tabla();
    final JTable matriz = tabla();
    final JTable tablaBfs = tabla();
    final JTable tablaDfs = tabla();
    final JTable tablaRegresion = tabla();
    final JTable tablaPrim = tabla();
    final JTable tablaKruskal = tabla();
    final GrafoPanel grafoPanel = new GrafoPanel();
    final JTable rutas = tabla();
    final JTable arbol = tabla();
    final JComboBox<String> origen = new JComboBox<>();
    final JComboBox<String> destino = new JComboBox<>();
    final JButton verBfs = new JButton("Ejecutar BFS");
    final JButton verDfs = new JButton("Ejecutar DFS");
    final JTextArea salida = new JTextArea();
    final JLabel aviso = new JLabel(" ");
    final JComboBox<String> metodo = new JComboBox<>(new String[]{"Kruskal", "Prim"});
    final JComboBox<String> alcance = new JComboBox<>(new String[]{"Bodegas y centros", "Todos los nodos"});
    final JButton cambiar = new JButton("Cerrar ruta");
    final JLabel costo = new JLabel(" ");
    final JLabel estado = new JLabel(" ");
    final JButton calcular = new JButton("Calcular MST");

    public MenuGrafico() {
        super(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel cabecera = new JPanel(new BorderLayout(10, 10));
        JPanel info = new JPanel(new GridLayout(0, 1, 2, 2));
        JLabel titulo = new JLabel("Red logística");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        archivos.setForeground(GRIS);
        resumen.setForeground(GRIS);
        info.add(titulo);
        info.add(archivos);
        cabecera.add(info, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.add(cargar);
        cabecera.add(acciones, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);

        pestanas.addTab("Inicio", panelInicio());
        pestanas.addTab("Lista de adyacencia", seccion("Cada fila muestra la secuencia de destinos activos y termina en NULL.", lista));
        pestanas.addTab("Matriz de adyacencia", seccion("Matriz 0/1 dirigida: suma de fila = grado de salida; suma de columna = grado de entrada.", matriz));
        pestanas.addTab("Vista del grafo", grafoPanel);
        pestanas.addTab("BFS y DFS", panelRecorridos());
        pestanas.addTab("MST y cierres", panelMst());
        pestanas.setEnabledAt(1, false);
        pestanas.setEnabledAt(2, false);
        pestanas.setEnabledAt(3, false);
        pestanas.setEnabledAt(4, false);
        pestanas.setEnabledAt(5, false);
        add(pestanas, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.add(resumen, BorderLayout.WEST);
        add(pie, BorderLayout.SOUTH);

        configurarCampos();
        controlador = new ControladorMenu(this);
    }

    /** Crea la ventana de escritorio que contiene este panel. */
    public void mostrar() {
        JFrame ventana = new JFrame("Red logística - EDA II");
        ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ventana.setContentPane(this);
        ventana.setMinimumSize(new Dimension(900, 580));
        ventana.setSize(1080, 700);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    /** Permite iniciar la interfaz directamente desde el IDE. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuGrafico menu = new MenuGrafico();
            menu.conectarRecorridos(IntegracionRecorridos::ejecutarBfs, IntegracionRecorridos::ejecutarDfs);
            menu.mostrar();
        });
    }

    /** Ajusta la presentación de los campos de texto y etiquetas de estado. */
    private void configurarCampos() {
        salida.setEditable(false);
        salida.setLineWrap(true);
        salida.setWrapStyleWord(true);
        salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        salida.setMargin(new Insets(8, 8, 8, 8));
        aviso.setForeground(GRIS);
        costo.setFont(costo.getFont().deriveFont(Font.BOLD));
        estado.setForeground(GRIS);
    }

    /** Muestra las instrucciones para seleccionar los archivos CSV. */
    private JPanel panelInicio() {
        JPanel panel = new JPanel(new GridBagLayout());
        JPanel caja = new JPanel(new GridLayout(0, 1, 6, 6));
        caja.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                new EmptyBorder(20, 24, 20, 24)));
        JLabel t = new JLabel("Carga una red para comenzar");
        t.setFont(t.getFont().deriveFont(Font.BOLD, 16f));
        caja.add(t);
        caja.add(new JLabel("1. Pulsa \"Cargar archivos CSV...\"."));
        caja.add(new JLabel("2. Selecciona primero el archivo de nodos."));
        caja.add(new JLabel("3. Selecciona después el archivo de aristas."));
        panel.add(caja);
        return panel;
    }

    /** Organiza los controles y el resultado de los recorridos BFS y DFS. */
    private JPanel panelRecorridos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel opciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        opciones.add(new JLabel("Origen:"));
        opciones.add(origen);
        opciones.add(new JLabel("Destino (BFS):"));
        opciones.add(destino);
        opciones.add(verBfs);
        opciones.add(verDfs);

        panel.add(opciones, BorderLayout.NORTH);
        JTabbedPane trazas = new JTabbedPane();
        trazas.addTab("BFS · Cola", seccion("Frente de cola, descubrimientos y cola restante.", tablaBfs));
        trazas.addTab("DFS · Pila", seccion("Nodo procesado, descubrimientos y pila restante (sale el último).", tablaDfs));
        trazas.addTab("Regresión de caminos", seccion("Padre, distancia y camino reconstruido desde el origen.", tablaRegresion));
        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, trazas, new JScrollPane(salida));
        divisor.setResizeWeight(0.78);
        divisor.setDividerLocation(0.78);
        panel.add(divisor, BorderLayout.CENTER);
        panel.add(aviso, BorderLayout.SOUTH);
        return panel;
    }

    /** Organiza las opciones del MST, las rutas y el árbol resultante. */
    private JPanel panelMst() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel opciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        opciones.add(new JLabel("Algoritmo:"));
        opciones.add(metodo);
        opciones.add(new JLabel("Alcance:"));
        opciones.add(alcance);
        opciones.add(calcular);
        panel.add(opciones, BorderLayout.NORTH);

        JPanel columnas = new JPanel(new GridLayout(1, 2, 10, 0));
        columnas.add(seccionConAccion("Selecciona una fila para cerrar o reabrir ese tramo.", rutas, cambiar));
        columnas.add(seccionMst());
        panel.add(columnas, BorderLayout.CENTER);
        return panel;
    }

    /** Habilita las pestañas de datos después de cargar una red válida. */
    void habilitarVistas() {
        for (int i = 1; i < pestanas.getTabCount(); i++) pestanas.setEnabledAt(i, true);
        pestanas.setSelectedIndex(1);
    }

    /** Abre el selector de CSV y devuelve null si se cancela la selección. */
    File elegirCSV(String titulo, File carpeta) {
        JFileChooser selector = new JFileChooser(carpeta);
        selector.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        selector.setDialogTitle(titulo);
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return null;
        return selector.getSelectedFile();
    }

    /** Muestra un mensaje de error en la ventana. */
    void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Conecta las funciones que ejecutan los recorridos elegidos en la vista. */
    public void conectarRecorridos(BFS bfs, DFS dfs) {
        controlador.conectarRecorridos(bfs, dfs);
    }

    /** Crea una sección con una descripción y una tabla de datos. */
    private static JPanel seccion(String detalle, JTable tabla) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel d = new JLabel(detalle);
        d.setForeground(GRIS);
        panel.add(d, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    /** Crea una sección de tabla con un botón de acción en la parte inferior. */
    private static JPanel seccionConAccion(String detalle, JTable tabla, JButton accion) {
        JPanel panel = seccion(detalle, tabla);
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sur.add(accion);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    /** Presenta las aristas seleccionadas y el estado del árbol de expansión. */
    private JTabbedPane seccionMst() {
        JTabbedPane detalle = new JTabbedPane();
        JPanel resultado = seccion("El MST trata las rutas abiertas como no dirigidas.", arbol);
        JPanel sur = new JPanel(new GridLayout(0, 1, 2, 2));
        sur.setBorder(new EmptyBorder(6, 0, 0, 0));
        sur.add(costo);
        sur.add(estado);
        resultado.add(sur, BorderLayout.SOUTH);
        detalle.addTab("MST elegido", resultado);
        detalle.addTab("Pasos Prim", seccion("Aristas candidatas, decisión, nodos conectados y costo acumulado.", tablaPrim));
        detalle.addTab("Pasos Kruskal", seccion("Aristas ordenadas, decisión, componentes y costo acumulado.", tablaKruskal));
        return detalle;
    }

    /** Crea una tabla no editable para mostrar información de la red. */
    private static JTable tabla() {
        JTable tabla = new JTable() {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getParent() != null && getPreferredSize().width < getParent().getWidth();
            }
        };
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean elegida, boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(t, valor, elegida, foco, fila, columna);
                if (!elegida) {
                    setBackground(fila % 2 == 0 ? Color.WHITE : new Color(248, 248, 248));
                    setForeground(Color.BLACK);
                }
                if ("Cerrada".equals(valor)) setForeground(ROJO);
                else if ("Abierta".equals(valor)) setForeground(new Color(31, 122, 31));
                setToolTipText(valor == null ? null : String.valueOf(valor));
                return this;
            }
        });
        return tabla;
    }
}
