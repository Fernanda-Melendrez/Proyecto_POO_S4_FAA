package GUI;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

/**
 * Muestra una caratula cuadrada con esquinas redondeadas.
 * Recibe la ruta absoluta que entrega Control (ya comprobada); si es null
 * dibuja un recuadro con una nota musical.
 */
public class Portada extends JPanel {
    private Image imagen;

    public Portada(int lado) {
        Dimension medida = new Dimension(lado, lado);
        setPreferredSize(medida);
        setMinimumSize(medida);
        setMaximumSize(medida);
        setOpaque(false);
    }

    public void mostrar(String rutaAbsoluta) {
        imagen = null;
        if (rutaAbsoluta != null) {
            ImageIcon icono = new ImageIcon(rutaAbsoluta);
            if (icono.getIconWidth() > 0 && icono.getIconHeight() > 0) {
                imagen = icono.getImage();
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        int ancho = getWidth();
        int alto = getHeight();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.clip(new RoundRectangle2D.Double(0, 0, ancho, alto, 18, 18));
        if (imagen == null) {
            g2.setColor(Estilo.PANEL_CLARO);
            g2.fillRect(0, 0, ancho, alto);
            g2.setColor(Estilo.TEXTO_SECUNDARIO);
            int tamLetra = Math.max(16, Math.min(ancho / 3, 54));
            g2.setFont(new Font(Estilo.FAMILIA, Font.PLAIN, tamLetra));
            String nota = "♫";
            int anchoNota = g2.getFontMetrics().stringWidth(nota);
            g2.drawString(nota, (ancho - anchoNota) / 2, alto / 2 + tamLetra / 3);
        } else {
            // Recorte centrado: la imagen cubre todo el cuadro sin deformarse.
            int anchoImagen = imagen.getWidth(null);
            int altoImagen = imagen.getHeight(null);
            double escala = Math.max((double) ancho / anchoImagen, (double) alto / altoImagen);
            int dibujoAncho = (int) Math.ceil(anchoImagen * escala);
            int dibujoAlto = (int) Math.ceil(altoImagen * escala);
            g2.drawImage(imagen, (ancho - dibujoAncho) / 2, (alto - dibujoAlto) / 2,
                    dibujoAncho, dibujoAlto, null);
        }
        g2.dispose();
    }
}
