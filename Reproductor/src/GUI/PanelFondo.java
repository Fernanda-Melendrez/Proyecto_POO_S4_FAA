package GUI;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Panel con posicionamiento absoluto (setBounds) que pinta su propio fondo:
 * - FONDO: degradado vertical con dos circulos decorativos (fondo de ventana).
 * - TARJETA: rectangulo redondeado de color solido con borde (agrupa controles).
 */
public class PanelFondo extends JPanel {
    public static final int FONDO = 0;
    public static final int TARJETA = 1;

    private final int tipo;

    public PanelFondo(int tipo) {
        super(null);
        this.tipo = tipo;
        setOpaque(tipo == FONDO);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = getWidth();
        int alto = getHeight();
        if (tipo == FONDO) {
            g2.setPaint(new GradientPaint(0, 0, Estilo.FONDO_ARRIBA, 0, alto, Estilo.FONDO_ABAJO));
            g2.fillRect(0, 0, ancho, alto);
            // Circulos translucidos de decoracion en las esquinas.
            g2.setColor(new Color(108, 92, 231, 28));
            g2.fillOval(ancho - 260, -140, 360, 360);
            g2.setColor(new Color(85, 214, 160, 14));
            g2.fillOval(-160, alto - 200, 340, 340);
        } else {
            g2.setColor(Estilo.PANEL);
            g2.fillRoundRect(0, 0, ancho - 1, alto - 1, 18, 18);
            g2.setColor(Estilo.BORDE);
            g2.drawRoundRect(0, 0, ancho - 1, alto - 1, 18, 18);
        }
        g2.dispose();
    }
}
