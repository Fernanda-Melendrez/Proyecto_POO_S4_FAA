package GUI;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Identidad visual comun de todas las ventanas: colores, fuentes y metodos
 * que crean componentes ya decorados. Solo contiene DISENO, ninguna regla
 * de negocio.
 */
public final class Estilo {
    // Colores de fondo
    public static final Color FONDO_ARRIBA = new Color(32, 29, 52);
    public static final Color FONDO_ABAJO = new Color(13, 13, 20);
    public static final Color PANEL = new Color(30, 30, 44);
    public static final Color PANEL_ALTERNO = new Color(36, 36, 52);
    public static final Color PANEL_CLARO = new Color(46, 45, 66);
    public static final Color BORDE = new Color(66, 63, 92);
    // Colores de texto
    public static final Color TEXTO = new Color(242, 242, 248);
    public static final Color TEXTO_SECUNDARIO = new Color(172, 172, 194);
    // Colores de acento y estado
    public static final Color ACENTO = new Color(108, 92, 231);
    public static final Color ACENTO_CLARO = new Color(162, 155, 254);
    public static final Color EXITO = new Color(85, 214, 160);
    public static final Color PELIGRO = new Color(225, 84, 98);
    public static final Color ERROR = new Color(255, 143, 150);
    public static final Color SELECCION = new Color(76, 66, 160);

    // Fuentes
    public static final String FAMILIA = "SansSerif";
    public static final Font TITULO = new Font(FAMILIA, Font.BOLD, 24);
    public static final Font SUBTITULO = new Font(FAMILIA, Font.BOLD, 16);
    public static final Font NORMAL = new Font(FAMILIA, Font.PLAIN, 13);
    public static final Font NEGRITA = new Font(FAMILIA, Font.BOLD, 13);
    public static final Font PEQUENA = new Font(FAMILIA, Font.PLAIN, 11);
    public static final Font BOTON = new Font(FAMILIA, Font.BOLD, 13);

    private Estilo() {
    }

    // ---------------------------------------------------------------- etiquetas

    public static JLabel etiqueta(String texto, Font fuente, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente);
        etiqueta.setForeground(color);
        return etiqueta;
    }

    public static JLabel titulo(String texto, Icon icono) {
        JLabel etiqueta = etiqueta(texto, TITULO, TEXTO);
        etiqueta.setIcon(icono);
        etiqueta.setIconTextGap(12);
        return etiqueta;
    }

    /** Etiqueta de campo con un pequeno icono a la izquierda. */
    public static JLabel etiquetaCampo(String texto) {
        return etiqueta(texto, NEGRITA, TEXTO_SECUNDARIO);
    }

    /** Insignia redondeada (por ejemplo: rol del usuario). */
    public static JLabel insignia(String texto, Icon icono, Color fondo) {
        JLabel etiqueta = new JLabel(texto, icono, SwingConstants.CENTER);
        etiqueta.setFont(NEGRITA);
        etiqueta.setForeground(TEXTO);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(fondo);
        etiqueta.setIconTextGap(7);
        etiqueta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fondo.brighter(), 1),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)));
        return etiqueta;
    }

    // ---------------------------------------------------------------- botones

    public static BotonRedondeado boton(String texto, String icono, int tipo) {
        Icon imagen = icono == null ? null : new Icono(icono, 16, TEXTO);
        return new BotonRedondeado(texto, imagen, tipo);
    }

    // ---------------------------------------------------------------- campos

    public static Border bordeCampo() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10));
    }

    public static Border bordeError() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PELIGRO, 2),
                BorderFactory.createEmptyBorder(3, 9, 3, 9));
    }

    public static JTextField campo() {
        JTextField campo = new JTextField();
        decorarCampo(campo);
        return campo;
    }

    public static JPasswordField campoContrasena() {
        JPasswordField campo = new JPasswordField();
        decorarCampo(campo);
        return campo;
    }

    private static void decorarCampo(JTextField campo) {
        campo.setFont(new Font(FAMILIA, Font.PLAIN, 14));
        campo.setBackground(PANEL_CLARO);
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setSelectionColor(SELECCION);
        campo.setSelectedTextColor(TEXTO);
        campo.setDisabledTextColor(TEXTO_SECUNDARIO);
        campo.setBorder(bordeCampo());
    }

    public static JTextArea areaTexto() {
        JTextArea area = new JTextArea();
        area.setFont(new Font(FAMILIA, Font.PLAIN, 14));
        area.setBackground(PANEL_CLARO);
        area.setForeground(TEXTO);
        area.setCaretColor(TEXTO);
        area.setSelectionColor(SELECCION);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return area;
    }

    public static <T> JComboBox<T> combo() {
        JComboBox<T> combo = new JComboBox<T>();
        combo.setUI(new ComboOscuro());
        combo.setRenderer(new RenderCombo());
        combo.setFont(NORMAL);
        combo.setBackground(PANEL_CLARO);
        combo.setForeground(TEXTO);
        combo.setBorder(BorderFactory.createLineBorder(BORDE));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return combo;
    }

    public static JScrollPane desplazable(Component contenido) {
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.setBackground(PANEL);
        scroll.getViewport().setBackground(PANEL);
        barrasOscuras(scroll);
        JPanel esquina = new JPanel();
        esquina.setBackground(FONDO_ARRIBA);
        scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, esquina);
        return scroll;
    }

    /** Barras de desplazamiento delgadas y oscuras. */
    public static void barrasOscuras(JScrollPane scroll) {
        scroll.getVerticalScrollBar().setUI(new BarraOscura());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getHorizontalScrollBar().setUI(new BarraOscura());
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
    }

    private static class BarraOscura extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = BORDE;
            thumbDarkShadowColor = BORDE;
            thumbHighlightColor = BORDE;
            thumbLightShadowColor = BORDE;
            trackColor = PANEL;
            trackHighlightColor = PANEL;
        }

        @Override
        protected JButton createDecreaseButton(int orientacion) {
            return botonInvisible();
        }

        @Override
        protected JButton createIncreaseButton(int orientacion) {
            return botonInvisible();
        }

        private JButton botonInvisible() {
            JButton boton = new JButton();
            boton.setPreferredSize(new Dimension(0, 0));
            boton.setMinimumSize(new Dimension(0, 0));
            boton.setMaximumSize(new Dimension(0, 0));
            return boton;
        }
    }

    /** Combo oscuro con flecha dibujada como icono. */
    private static class ComboOscuro extends BasicComboBoxUI {
        @Override
        public void installUI(JComponent componente) {
            super.installUI(componente);
            listBox.setBackground(PANEL);
            listBox.setForeground(TEXTO);
            listBox.setSelectionBackground(SELECCION);
            listBox.setSelectionForeground(Color.WHITE);
        }

        @Override
        protected JButton createArrowButton() {
            JButton flecha = new JButton(new Icono("abajo", 12, TEXTO_SECUNDARIO));
            flecha.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 8));
            flecha.setContentAreaFilled(false);
            flecha.setFocusPainted(false);
            flecha.setOpaque(false);
            return flecha;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle limites, boolean foco) {
            g.setColor(PANEL_CLARO);
            g.fillRect(limites.x, limites.y, limites.width, limites.height);
        }
    }

    /** Elementos de los combos con margen y colores del tema. */
    private static class RenderCombo extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean seleccionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, false);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 8));
            if (seleccionado) {
                setBackground(SELECCION);
                setForeground(Color.WHITE);
            } else {
                setBackground(indice < 0 ? PANEL_CLARO : PANEL);
                setForeground(TEXTO);
            }
            return this;
        }
    }

    // ---------------------------------------------------------------- tablas

    /** Filas alternadas, encabezado oscuro y seleccion con el color de acento. */
    public static void tabla(JTable tabla) {
        tabla.setRowHeight(30);
        tabla.setFont(NORMAL);
        tabla.setBackground(PANEL);
        tabla.setForeground(TEXTO);
        tabla.setSelectionBackground(SELECCION);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setGridColor(BORDE);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.setDefaultRenderer(Object.class, new RenderFila());
        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setReorderingAllowed(false);
        encabezado.setPreferredSize(new Dimension(10, 34));
        encabezado.setDefaultRenderer(new RenderEncabezado());
    }

    /** Pinta las celdas con filas alternadas y margen interno. */
    private static class RenderFila extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor,
                boolean seleccionada, boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
            if (!seleccionada) {
                if (fila % 2 == 0) {
                    setBackground(PANEL);
                } else {
                    setBackground(PANEL_ALTERNO);
                }
                setForeground(columna == 0 ? ACENTO_CLARO : TEXTO);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
            return this;
        }
    }

    /** Encabezado de tabla en negritas sobre fondo oscuro. */
    private static class RenderEncabezado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor,
                boolean seleccionada, boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
            setFont(new Font(FAMILIA, Font.BOLD, 12));
            setBackground(FONDO_ARRIBA);
            setForeground(TEXTO_SECUNDARIO);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, ACENTO),
                    BorderFactory.createEmptyBorder(0, 12, 0, 8)));
            return this;
        }
    }

    // ---------------------------------------------------------------- mensajes emergentes

    public static void informar(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void advertir(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component padre, String titulo, String mensaje) {
        int respuesta = JOptionPane.showConfirmDialog(padre, mensaje, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return respuesta == JOptionPane.YES_OPTION;
    }

    /** Mensaje para errores de permisos, datos o archivos que vienen de Control. */
    public static void mostrarExcepcion(Component padre, RuntimeException ex) {
        if (ex instanceof SecurityException) {
            advertir(padre, "Permiso denegado", ex.getMessage());
        } else if (ex instanceof IllegalStateException) {
            error(padre, "Error de lectura o escritura", ex.getMessage());
        } else {
            advertir(padre, "Revisa la información", ex.getMessage());
        }
    }
}
