package GUI;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.SwingConstants;

/**
 * Boton con esquinas redondeadas, icono y colores segun su tipo.
 * Cambia de color al pasar el mouse (rollover) y al presionarlo.
 */
public class BotonRedondeado extends JButton {
    public static final int PRIMARIO = 0;
    public static final int SECUNDARIO = 1;
    public static final int PELIGRO = 2;
    public static final int MENU = 3;

    private final int tipo;
    private boolean activo;

    public BotonRedondeado(String texto, Icon icono, int tipo) {
        super(texto, icono);
        this.tipo = tipo;
        this.activo = false;
        setFont(Estilo.BOTON);
        setForeground(Estilo.TEXTO);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setIconTextGap(8);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (tipo == MENU) {
            setHorizontalAlignment(SwingConstants.LEFT);
            setForeground(Estilo.TEXTO_SECUNDARIO);
        }
    }

    /** Para botones de menu: marca la seccion que se esta viendo. */
    public void setActivo(boolean activo) {
        this.activo = activo;
        if (tipo == MENU) {
            setForeground(activo ? Estilo.TEXTO : Estilo.TEXTO_SECUNDARIO);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ButtonModel modelo = getModel();
        int ancho = getWidth();
        int alto = getHeight();
        Color relleno = colorBase();

        if (!isEnabled()) {
            relleno = new Color(60, 60, 72);
        } else if (modelo.isPressed()) {
            relleno = relleno.darker();
        } else if (modelo.isRollover()) {
            relleno = aclarar(relleno);
        }

        if (tipo == MENU) {
            if (activo || modelo.isRollover()) {
                g2.setColor(activo ? Estilo.PANEL_CLARO : Estilo.PANEL);
                g2.fillRoundRect(0, 0, ancho, alto, 12, 12);
            }
            if (activo) {
                g2.setColor(Estilo.ACENTO);
                g2.fillRoundRect(0, 6, 4, alto - 12, 4, 4);
            }
        } else {
            g2.setColor(relleno);
            g2.fillRoundRect(0, 0, ancho - 1, alto - 1, 14, 14);
            if (tipo == SECUNDARIO) {
                g2.setColor(modelo.isRollover() ? Estilo.ACENTO_CLARO : Estilo.BORDE);
                g2.drawRoundRect(0, 0, ancho - 1, alto - 1, 14, 14);
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }

    private Color colorBase() {
        Color color;
        switch (tipo) {
            case PRIMARIO:
                color = Estilo.ACENTO;
                break;
            case PELIGRO:
                color = Estilo.PELIGRO;
                break;
            case SECUNDARIO:
                color = Estilo.PANEL_CLARO;
                break;
            default:
                color = Estilo.PANEL;
                break;
        }
        return color;
    }

    private Color aclarar(Color color) {
        int rojo = Math.min(255, color.getRed() + 22);
        int verde = Math.min(255, color.getGreen() + 22);
        int azul = Math.min(255, color.getBlue() + 22);
        return new Color(rojo, verde, azul);
    }
}
