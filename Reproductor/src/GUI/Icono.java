package GUI;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * Iconos dibujados con Java2D (sin archivos de imagen externos), para
 * etiquetas y botones. Cada icono se dibuja en una cuadricula de 16 x 16
 * y se escala al tamano pedido.
 */
public class Icono implements Icon {
    private final String nombre;
    private final int tamano;
    private final Color color;

    public Icono(String nombre, int tamano, Color color) {
        this.nombre = nombre;
        this.tamano = tamano;
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return tamano;
    }

    @Override
    public int getIconHeight() {
        return tamano;
    }

    @Override
    public void paintIcon(Component componente, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        double escala = tamano / 16.0;
        g2.scale(escala, escala);
        g2.setColor(componente != null && !componente.isEnabled() ? Color.GRAY : color);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dibujar(g2);
        g2.dispose();
    }

    private void dibujar(Graphics2D g) {
        switch (nombre) {
            case "buscar":
                g.drawOval(2, 2, 9, 9);
                g.drawLine(10, 10, 14, 14);
                break;
            case "agregar":
                g.drawLine(8, 3, 8, 13);
                g.drawLine(3, 8, 13, 8);
                break;
            case "quitar":
                g.drawLine(3, 8, 13, 8);
                break;
            case "guardar":
                g.drawRoundRect(2, 2, 12, 12, 2, 2);
                g.drawRect(5, 2, 6, 4);
                g.drawRect(5, 9, 6, 5);
                break;
            case "editar":
                g.drawLine(3, 13, 4, 10);
                g.drawLine(4, 10, 11, 3);
                g.drawLine(11, 3, 13, 5);
                g.drawLine(13, 5, 6, 12);
                g.drawLine(6, 12, 3, 13);
                break;
            case "eliminar":
                g.drawLine(2, 4, 14, 4);
                g.drawLine(6, 4, 6, 2);
                g.drawLine(6, 2, 10, 2);
                g.drawLine(10, 2, 10, 4);
                g.drawRoundRect(4, 4, 8, 10, 2, 2);
                g.drawLine(7, 7, 7, 11);
                g.drawLine(9, 7, 9, 11);
                break;
            case "nuevo":
                g.drawLine(3, 2, 9, 2);
                g.drawLine(9, 2, 13, 6);
                g.drawLine(13, 6, 13, 14);
                g.drawLine(13, 14, 3, 14);
                g.drawLine(3, 14, 3, 2);
                g.drawLine(8, 8, 8, 12);
                g.drawLine(6, 10, 10, 10);
                break;
            case "pdf":
                g.drawLine(3, 2, 9, 2);
                g.drawLine(9, 2, 13, 6);
                g.drawLine(13, 6, 13, 14);
                g.drawLine(13, 14, 3, 14);
                g.drawLine(3, 14, 3, 2);
                g.drawLine(9, 2, 9, 6);
                g.drawLine(9, 6, 13, 6);
                g.drawLine(5, 9, 11, 9);
                g.drawLine(5, 12, 9, 12);
                break;
            case "ver":
                Path2D ojo = new Path2D.Double();
                ojo.moveTo(1.5, 8);
                ojo.quadTo(8, 1, 14.5, 8);
                ojo.quadTo(8, 15, 1.5, 8);
                g.draw(ojo);
                g.fillOval(6, 6, 4, 4);
                break;
            case "imprimir":
                g.drawRect(4, 2, 8, 4);
                g.drawRoundRect(2, 6, 12, 6, 2, 2);
                g.drawRect(4, 10, 8, 4);
                break;
            case "lista":
                g.fillOval(2, 3, 2, 2);
                g.fillOval(2, 7, 2, 2);
                g.fillOval(2, 11, 2, 2);
                g.drawLine(6, 4, 14, 4);
                g.drawLine(6, 8, 14, 8);
                g.drawLine(6, 12, 14, 12);
                break;
            case "musica":
                g.drawLine(6, 12, 6, 3);
                g.drawLine(6, 3, 13, 2);
                g.drawLine(13, 2, 13, 11);
                g.fillOval(2, 10, 5, 4);
                g.fillOval(9, 9, 5, 4);
                break;
            case "disco":
                g.drawOval(2, 2, 12, 12);
                g.drawOval(6, 6, 4, 4);
                break;
            case "artista":
            case "usuario":
                g.drawOval(5, 2, 6, 6);
                g.drawArc(2, 9, 12, 10, 0, 180);
                break;
            case "inicio":
                g.drawLine(2, 8, 8, 2);
                g.drawLine(8, 2, 14, 8);
                g.drawLine(4, 7, 4, 14);
                g.drawLine(4, 14, 12, 14);
                g.drawLine(12, 14, 12, 7);
                g.drawRect(7, 10, 2, 4);
                break;
            case "salir":
                g.drawLine(9, 2, 3, 2);
                g.drawLine(3, 2, 3, 14);
                g.drawLine(3, 14, 9, 14);
                g.drawLine(7, 8, 14, 8);
                g.drawLine(11, 5, 14, 8);
                g.drawLine(14, 8, 11, 11);
                break;
            case "actualizar":
                g.drawArc(2, 2, 12, 12, 40, 280);
                g.drawLine(13, 2, 13, 6);
                g.drawLine(13, 6, 9, 6);
                break;
            case "biblioteca":
                g.drawRoundRect(2, 2, 5, 5, 2, 2);
                g.drawRoundRect(9, 2, 5, 5, 2, 2);
                g.drawRoundRect(2, 9, 5, 5, 2, 2);
                g.drawRoundRect(9, 9, 5, 5, 2, 2);
                break;
            case "admin":
                g.drawOval(5, 5, 6, 6);
                g.drawLine(8, 1, 8, 4);
                g.drawLine(8, 12, 8, 15);
                g.drawLine(1, 8, 4, 8);
                g.drawLine(12, 8, 15, 8);
                g.drawLine(3, 3, 5, 5);
                g.drawLine(11, 11, 13, 13);
                g.drawLine(3, 13, 5, 11);
                g.drawLine(11, 5, 13, 3);
                break;
            case "cerrar":
                g.drawLine(4, 4, 12, 12);
                g.drawLine(12, 4, 4, 12);
                break;
            case "candado":
                g.drawRoundRect(3, 7, 10, 7, 2, 2);
                g.drawArc(5, 2, 6, 9, 0, 180);
                g.drawLine(5, 6, 5, 7);
                g.drawLine(11, 6, 11, 7);
                break;
            case "imagen":
                g.drawRoundRect(2, 3, 12, 10, 2, 2);
                g.drawLine(3, 12, 7, 7);
                g.drawLine(7, 7, 10, 10);
                g.drawLine(10, 10, 11, 9);
                g.drawLine(11, 9, 13, 12);
                g.fillOval(10, 5, 2, 2);
                break;
            case "abajo":
                g.drawLine(4, 6, 8, 10);
                g.drawLine(8, 10, 12, 6);
                break;
            case "volver":
                g.drawLine(13, 8, 3, 8);
                g.drawLine(7, 4, 3, 8);
                g.drawLine(3, 8, 7, 12);
                break;
            case "filtro":
                g.drawLine(2, 3, 14, 3);
                g.drawLine(2, 3, 7, 9);
                g.drawLine(14, 3, 9, 9);
                g.drawLine(7, 9, 7, 14);
                g.drawLine(9, 9, 9, 13);
                break;
            default:
                g.drawOval(4, 4, 8, 8);
                break;
        }
    }
}
