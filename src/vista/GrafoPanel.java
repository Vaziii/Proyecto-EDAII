package vista;

import modelo.Arista;
import modelo.Nodo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Dibuja la red dirigida, incluyendo rutas cerradas y el árbol MST actual. */
final class GrafoPanel extends JPanel {
    private static final int RADIO = 31;
    private static final int MARGEN = 70;
    private static final int ANCHO_COLUMNA = 245;
    private static final int ALTO_FILA = 115;

    private final Lienzo lienzo = new Lienzo();
    private List<Nodo> nodos = Collections.emptyList();
    private Map<String, Nodo> nodosPorId = Collections.emptyMap();
    private List<Arista> rutas = Collections.emptyList();
    private Set<String> mst = Collections.emptySet();

    GrafoPanel() {
        super(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel leyenda = new JLabel("Flecha = dirección · verde = ruta abierta · gris discontinua = ruta cerrada · azul = arista del MST");
        leyenda.setForeground(MenuGrafico.GRIS);
        add(leyenda, BorderLayout.NORTH);
        lienzo.setBackground(Color.WHITE);
        add(new JScrollPane(lienzo), BorderLayout.CENTER);
    }

    /** Actualiza el dibujo con los datos de rutas y del MST vigentes. */
    void actualizar(Iterable<Nodo> nuevosNodos, List<Arista> nuevasRutas, List<String[]> aristasMst) {
        List<Nodo> copiaNodos = new ArrayList<>();
        Map<String, Nodo> indiceNodos = new HashMap<>();
        for (Nodo nodo : nuevosNodos) {
            copiaNodos.add(nodo);
            indiceNodos.put(nodo.getId(), nodo);
        }
        nodos = copiaNodos;
        nodosPorId = indiceNodos;
        rutas = new ArrayList<>(nuevasRutas);
        Set<String> claves = new HashSet<>();
        for (String[] extremos : aristasMst) claves.add(clave(extremos[0], extremos[1]));
        mst = claves;
        lienzo.revalidate();
        lienzo.repaint();
    }

    private static String clave(String a, String b) {
        return a.compareTo(b) <= 0 ? a + "\u0000" + b : b + "\u0000" + a;
    }

    private final class Lienzo extends JPanel {
        private static final long serialVersionUID = 1L;

        Lienzo() {
            setOpaque(true);
        }

        @Override
        public Dimension getPreferredSize() {
            Map<String, Integer> grupos = agruparNodos();
            int maximo = 1;
            for (int cantidad : grupos.values()) maximo = Math.max(maximo, cantidad);
            int ancho = Math.max(850, MARGEN * 2 + Math.max(1, grupos.size()) * ANCHO_COLUMNA);
            int alto = Math.max(500, MARGEN * 2 + maximo * ALTO_FILA);
            return new Dimension(ancho, alto);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (nodos.isEmpty()) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Map<String, List<Nodo>> grupos = grupos();
            Map<String, Point> posiciones = posiciones(grupos);
            for (Arista ruta : rutas) dibujarRuta(g, ruta, posiciones);
            for (Nodo nodo : nodos) dibujarNodo(g, nodo, posiciones.get(nodo.getId()));
            g.dispose();
        }

        private Map<String, Integer> agruparNodos() {
            Map<String, Integer> grupos = new LinkedHashMap<>();
            for (Nodo nodo : nodos) grupos.put(nodo.getTipo(), grupos.getOrDefault(nodo.getTipo(), 0) + 1);
            return grupos;
        }

        private Map<String, List<Nodo>> grupos() {
            Map<String, List<Nodo>> grupos = new LinkedHashMap<>();
            for (Nodo nodo : nodos) grupos.computeIfAbsent(nodo.getTipo(), k -> new ArrayList<>()).add(nodo);
            return grupos;
        }

        private Map<String, Point> posiciones(Map<String, List<Nodo>> grupos) {
            Map<String, Point> resultado = new HashMap<>();
            int columna = 0;
            int totalColumnas = grupos.size();
            int ancho = Math.max(getWidth(), getPreferredSize().width);
            for (Map.Entry<String, List<Nodo>> grupo : grupos.entrySet()) {
                int x = totalColumnas == 1 ? ancho / 2 : MARGEN + columna * ANCHO_COLUMNA + ANCHO_COLUMNA / 2;
                List<Nodo> miembros = grupo.getValue();
                int alto = Math.max(getHeight(), getPreferredSize().height);
                int paso = Math.max(ALTO_FILA, (alto - MARGEN * 2) / (miembros.size() + 1));
                for (int i = 0; i < miembros.size(); i++) {
                    resultado.put(miembros.get(i).getId(), new Point(x, MARGEN + (i + 1) * paso));
                }
                columna++;
            }
            return resultado;
        }

        private void dibujarRuta(Graphics2D g, Arista ruta, Map<String, Point> posiciones) {
            Point desde = posiciones.get(ruta.getOrigen());
            Point hasta = posiciones.get(ruta.getDestino());
            if (desde == null || hasta == null) return;
            boolean destacada = ruta.isActiva() && mst.contains(clave(ruta.getOrigen(), ruta.getDestino()));
            Color color = destacada ? new Color(35, 104, 190)
                    : ruta.isActiva() ? new Color(46, 125, 50) : new Color(155, 155, 155);
            g.setColor(color);
            g.setStroke(ruta.isActiva()
                    ? new BasicStroke(destacada ? 3f : 1.8f)
                    : new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                    new float[]{6f, 6f}, 0f));

            double dx = hasta.x - desde.x;
            double dy = hasta.y - desde.y;
            double longitud = Math.max(1, Math.hypot(dx, dy));
            double ux = dx / longitud;
            double uy = dy / longitud;
            double sx = desde.x + ux * RADIO;
            double sy = desde.y + uy * RADIO;
            double ex = hasta.x - ux * (RADIO + 7);
            double ey = hasta.y - uy * (RADIO + 7);
            g.draw(new Line2D.Double(sx, sy, ex, ey));
            dibujarFlecha(g, ex, ey, ux, uy);
            boolean vertical = Math.abs(dx) < Math.abs(dy) * 0.55;
            String[] etiquetas = vertical
                    ? new String[]{"costo " + ruta.getCostoDistancia(), "cap. " + ruta.getCapacidadMax()}
                    : new String[]{"costo " + ruta.getCostoDistancia() + " · cap. " + ruta.getCapacidadMax()};
            int mx = (int) ((sx + ex) / 2);
            int my = (int) ((sy + ey) / 2);
            FontMetrics fm = g.getFontMetrics();
            int w = 0;
            for (String linea : etiquetas) w = Math.max(w, fm.stringWidth(linea));
            if (vertical) {
                FontMetrics fmNodo = g.getFontMetrics(g.getFont().deriveFont(Font.PLAIN, 11f));
                Nodo nodoOrigen = buscarNodo(ruta.getOrigen());
                Nodo nodoDestino = buscarNodo(ruta.getDestino());
                String nombreOrigen = nodoOrigen == null ? "" : nodoOrigen.getNombre().replace('_', ' ');
                String nombreDestino = nodoDestino == null ? "" : nodoDestino.getNombre().replace('_', ' ');
                int anchoNombre = Math.max(fmNodo.stringWidth(nombreOrigen), fmNodo.stringWidth(nombreDestino));
                int desplazamiento = anchoNombre / 2 + w / 2 + 14;
                int espacioDerecha = getWidth() - (mx + desplazamiento + w / 2);
                mx += espacioDerecha >= 0 ? desplazamiento : -desplazamiento;
            } else {
                mx += (int) (-uy * 18);
                my += (int) (ux * 18);
            }
            my += vertical ? 0 : 4;
            int alto = fm.getHeight() * etiquetas.length;
            g.setColor(new Color(255, 255, 255, 235));
            g.fillRoundRect(mx - w / 2 - 4, my - fm.getAscent(), w + 8, alto, 7, 7);
            g.setColor(color);
            for (int i = 0; i < etiquetas.length; i++) {
                g.drawString(etiquetas[i], mx - w / 2, my + i * fm.getHeight());
            }
        }

        private Nodo buscarNodo(String id) {
            return nodosPorId.get(id);
        }

        private void dibujarFlecha(Graphics2D g, double x, double y, double ux, double uy) {
            double baseX = x - ux * 12;
            double baseY = y - uy * 12;
            double px = -uy * 5;
            double py = ux * 5;
            Polygon flecha = new Polygon();
            flecha.addPoint((int) x, (int) y);
            flecha.addPoint((int) (baseX + px), (int) (baseY + py));
            flecha.addPoint((int) (baseX - px), (int) (baseY - py));
            g.fillPolygon(flecha);
        }

        private void dibujarNodo(Graphics2D g, Nodo nodo, Point punto) {
            if (punto == null) return;
            Color relleno = colorNodo(nodo.getTipo());
            g.setColor(new Color(0, 0, 0, 25));
            g.fillOval(punto.x - RADIO + 2, punto.y - RADIO + 3, RADIO * 2, RADIO * 2);
            g.setColor(relleno);
            g.fillOval(punto.x - RADIO, punto.y - RADIO, RADIO * 2, RADIO * 2);
            g.setColor(relleno.darker());
            g.setStroke(new BasicStroke(1.5f));
            g.drawOval(punto.x - RADIO, punto.y - RADIO, RADIO * 2, RADIO * 2);
            g.setColor(Color.WHITE);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(nodo.getId(), punto.x - fm.stringWidth(nodo.getId()) / 2,
                    punto.y + fm.getAscent() / 3);
            g.setColor(Color.DARK_GRAY);
            String nombre = nodo.getNombre().replace('_', ' ');
            Font fuente = g.getFont().deriveFont(Font.PLAIN, 11f);
            g.setFont(fuente);
            fm = g.getFontMetrics();
            g.drawString(nombre, punto.x - fm.stringWidth(nombre) / 2, punto.y + RADIO + 17);
            String tipo = nodo.getTipo().replace('_', ' ');
            g.drawString(tipo, punto.x - fm.stringWidth(tipo) / 2, punto.y + RADIO + 32);
        }

        private Color colorNodo(String tipo) {
            if ("bodega".equalsIgnoreCase(tipo)) return new Color(67, 86, 130);
            if ("centro".equalsIgnoreCase(tipo)) return new Color(0, 137, 123);
            if ("punto_entrega".equalsIgnoreCase(tipo)) return new Color(239, 145, 58);
            return new Color(115, 103, 153);
        }
    }
}
