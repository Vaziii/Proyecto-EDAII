package vista;

import modelo.Grafo;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

/** Ventana principal. Organiza las pantallas y expone el punto de entrada. */
public final class MenuGrafico extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient ControladorMenu controlador;

    static final Color AZUL = new Color(21, 42, 67);
    static final Color VERDE = new Color(0, 112, 106);
    static final Color ROJO = new Color(169, 57, 43);
    static final Color FONDO = new Color(241, 245, 249);
    static final Color GRIS = new Color(76, 96, 116);
    static final Color BLANCO = Color.WHITE;
    static final Color MENTA = new Color(112, 238, 206);

    // Main puede proporcionar estos dos métodos sin cambiar la vista.
    @FunctionalInterface
    public interface BFS {
        String ejecutar(Grafo grafo, String origen, String destino);
    }

    @FunctionalInterface
    public interface DFS {
        String ejecutar(Grafo grafo, String origen);
    }

    // Componentes que usa el controlador.
    final JLabel archivos = texto("Selecciona los archivos de nodos y aristas", 13, BLANCO);
    final JLabel resumen = texto("Sin datos", 14, GRIS);
    final JButton cargar = boton("Cargar CSV", MENTA, AZUL);
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final JPanel navegacion = fila();
    final JTable lista = tabla();
    final JTable matriz = tabla();
    final JTable rutas = tabla();
    final JTable arbol = tabla();
    final JComboBox<String> origen = new JComboBox<>();
    final JComboBox<String> destino = new JComboBox<>();
    final JButton verBfs = boton("Ejecutar BFS", VERDE, BLANCO);
    final JButton verDfs = boton("Ejecutar DFS", AZUL, BLANCO);
    final JTextArea salida = new JTextArea();
    final JLabel aviso = texto("", 13, GRIS);
    final JComboBox<String> metodo = new JComboBox<>(new String[]{"Kruskal", "Prim"});
    final JComboBox<String> alcance = new JComboBox<>(new String[]{"Bodegas y centros", "Todos los nodos"});
    final JButton cambiar = boton("Cerrar ruta", ROJO, BLANCO);
    final JLabel costo = titulo("", 20);
    final JLabel estado = texto("", 13, GRIS);
    final JButton calcular = boton("Calcular MST", VERDE, BLANCO);

    public MenuGrafico() {
        super(new BorderLayout());
        setBackground(FONDO);
        JPanel cabecera = panel(AZUL, 16);
        cabecera.add(bloque(texto("Red logística", 25, BLANCO), archivos), BorderLayout.CENTER);
        JPanel acciones = new JPanel(new GridBagLayout());
        acciones.setOpaque(false);
        acciones.add(cargar);
        cabecera.add(acciones, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);

        JPanel cuerpo = panel(FONDO, 18);
        JPanel barra = panel(FONDO, 0);
        barra.add(navegacion, BorderLayout.WEST);
        barra.add(resumen, BorderLayout.EAST);
        cuerpo.add(barra, BorderLayout.NORTH);
        cuerpo.add(contenido, BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);

        JPanel inicio = new JPanel(new GridBagLayout());
        inicio.setBackground(BLANCO);
        inicio.add(bloque(titulo("Carga una red para comenzar", 23),
                texto("Pulsa «Cargar CSV» y elige primero los nodos y luego las aristas.", 15, GRIS)));
        contenido.add(inicio, "Inicio");
        agregarVista("Lista", seccion("Lista de adyacencia",
                "Rutas activas por origen. Cada destino muestra su costo y capacidad.", lista));
        agregarVista("Matriz", seccion("Matriz de adyacencia",
                "Filas de origen y columnas de destino. El símbolo ∞ indica que no hay ruta directa activa.", matriz));
        agregarVista("BFS y DFS", panelRecorridos());
        agregarVista("MST y cierres", panelMst());
        controlador = new ControladorMenu(this);
    }

    /** Se puede invocar desde Main o ejecutar la vista directamente desde el IDE. */
    public void mostrar() {
        JFrame ventana = new JFrame("Red logística | EDA II");
        ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ventana.setContentPane(this);
        ventana.setMinimumSize(new Dimension(910, 590));
        ventana.setSize(1100, 685);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MenuGrafico().mostrar());
    }

    private void agregarVista(String nombre, JPanel vista) {
        contenido.add(vista, nombre);
        JButton opcion = boton(nombre, BLANCO, AZUL);
        opcion.addActionListener(e -> {
            tarjetas.show(contenido, nombre);
            for (Component c : navegacion.getComponents()) {
                boolean elegida = ((JButton) c).getText().equals(nombre);
                c.setBackground(elegida ? AZUL : BLANCO);
                c.setForeground(elegida ? BLANCO : AZUL);
            }
        });
        opcion.setEnabled(false);
        navegacion.add(opcion);
    }

    private JPanel panelRecorridos() {
        JPanel panel = panel(BLANCO, 18);
        JPanel opciones = fila(texto("Origen", 14, AZUL), origen,
                texto("Destino de BFS", 14, AZUL), destino, verBfs, verDfs);
        panel.add(bloque(titulo("Recorridos de la red", 21), opciones), BorderLayout.NORTH);
        salida.setEditable(false);
        salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        salida.setMargin(new Insets(12, 12, 12, 12));
        salida.setForeground(AZUL);
        panel.add(new JScrollPane(salida), BorderLayout.CENTER);
        panel.add(aviso, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel panelMst() {
        JPanel panel = panel(FONDO, 0);
        JPanel opciones = fila(texto("Algoritmo", 14, AZUL), metodo, texto("Alcance", 14, AZUL), alcance,
                calcular);
        panel.add(opciones, BorderLayout.NORTH);
        JPanel columnas = new JPanel(new GridLayout(1, 2, 14, 0));
        columnas.setOpaque(false);
        JPanel izquierda = seccion("Rutas dirigidas", "Selecciona una fila para cerrar o reabrir ese tramo.", rutas);
        izquierda.add(cambiar, BorderLayout.SOUTH);
        JPanel derecha = seccion("Red troncal", "El MST trata las rutas abiertas como no dirigidas.", arbol);
        derecha.add(bloque(costo, estado), BorderLayout.SOUTH);
        columnas.add(izquierda);
        columnas.add(derecha);
        panel.add(columnas, BorderLayout.CENTER);
        return panel;
    }

    void habilitarVistas() {
        for (Component c : navegacion.getComponents()) c.setEnabled(true);
        ((JButton) navegacion.getComponent(0)).doClick(0);
    }

    // El controlador solicita los archivos y recibe null si se cancela la carga.
    File elegirCSV(String titulo, File carpeta) {
        JFileChooser selector = new JFileChooser(carpeta);
        selector.setFileFilter(new FileNameExtensionFilter("Archivos CSV", "csv"));
        selector.setDialogTitle(titulo);
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return null;
        return selector.getSelectedFile();
    }

    void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Red logística", JOptionPane.ERROR_MESSAGE);
    }

    /** Main puede conectar los métodos del equipo que devuelven el texto de cada recorrido. */
    public void conectarRecorridos(BFS bfs, DFS dfs) {
        controlador.conectarRecorridos(bfs, dfs);
    }

    // Estilo de la ventana y componentes reutilizables.
    private static JPanel panel(Color color, int margen) {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(color);
        panel.setBorder(BorderFactory.createEmptyBorder(margen, margen, margen, margen));
        return panel;
    }

    private static JPanel fila(Component... componentes) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        fila.setOpaque(false);
        for (Component c : componentes) fila.add(c);
        return fila;
    }

    private static JPanel bloque(Component arriba, Component abajo) {
        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setOpaque(false);
        panel.add(arriba, BorderLayout.NORTH);
        panel.add(abajo, BorderLayout.CENTER);
        return panel;
    }

    private static JLabel texto(String valor, int tamano, Color color) {
        JLabel etiqueta = new JLabel(valor);
        etiqueta.setForeground(color);
        etiqueta.setFont(new Font(Font.SANS_SERIF, tamano >= 18 ? Font.BOLD : Font.PLAIN, tamano));
        return etiqueta;
    }

    private static JLabel titulo(String valor, int tamano) {
        return texto(valor, tamano, AZUL);
    }

    private static JButton boton(String nombre, Color fondo, Color letra) {
        JButton boton = new JButton(nombre);
        boton.setBackground(fondo);
        boton.setForeground(letra);
        boton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        boton.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private static JPanel seccion(String nombre, String detalle, JTable tabla) {
        JPanel panel = panel(BLANCO, 16);
        panel.add(bloque(titulo(nombre, 20), texto(detalle, 13, GRIS)), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setColumnHeaderView(tabla.getTableHeader());
        scroll.setBorder(BorderFactory.createLineBorder(FONDO));
        scroll.getViewport().setBackground(BLANCO);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private static JTable tabla() {
        JTable tabla = new JTable() {
            @Override public boolean getScrollableTracksViewportWidth() {
                return getParent() != null && getPreferredSize().width < getParent().getWidth();
            }
        };
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        tabla.setRowHeight(31);
        tabla.setShowGrid(false);
        tabla.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        JLabel encabezado = texto("", 13, BLANCO);
        encabezado.setOpaque(true);
        encabezado.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
        encabezado.setFont(encabezado.getFont().deriveFont(Font.BOLD));
        encabezado.setHorizontalAlignment(SwingConstants.CENTER);
        encabezado.setBackground(AZUL);
        tabla.getTableHeader().setDefaultRenderer((t, valor, elegido, foco, fila, columna) -> {
            encabezado.setText(String.valueOf(valor));
            return encabezado;
        });
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object valor,
                    boolean elegida, boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(t, valor, elegida, foco, fila, columna);
                setHorizontalAlignment(CENTER);
                setBackground(elegida ? new Color(206, 242, 235) : (fila % 2 == 0 ? BLANCO : FONDO));
                setForeground("Cerrada".equals(valor) ? ROJO : "Abierta".equals(valor) ? VERDE : AZUL);
                setToolTipText(String.valueOf(valor));
                return this;
            }
        });
        return tabla;
    }
}
