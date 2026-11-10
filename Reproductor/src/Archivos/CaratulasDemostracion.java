package Archivos;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;

/** Genera portadas originales sencillas para las canciones FICTICIAS de prueba. */
public class CaratulasDemostracion {
    public String crear(String clave, String album, String artista, int indice) throws IOException {
        Path carpeta = Paths.get("caratulas");
        Files.createDirectories(carpeta);
        Path ruta = carpeta.resolve(clave + "_demo.png");
        if (Files.exists(ruta)) return ruta.toString();
        BufferedImage portada = new BufferedImage(420, 420, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = portada.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float tono = (indice % 50) / 50f;
            Color superior = Color.getHSBColor(tono, .60f, .60f);
            Color inferior = Color.getHSBColor((tono + .13f) % 1f, .72f, .18f);
            g.setPaint(new GradientPaint(0, 0, superior, 420, 420, inferior));
            g.fillRect(0, 0, 420, 420);
            g.setColor(new Color(255, 255, 255, 44));
            g.fillOval(140, 62, 350, 350);
            g.fillOval(-150, -110, 320, 320);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 30));
            dibujarCentrado(g, album, 300);
            g.setFont(new Font("SansSerif", Font.PLAIN, 18));
            dibujarCentrado(g, artista, 343);
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            dibujarCentrado(g, "CATALOGO DEMO · PORTADA ORIGINAL", 391);
        } finally { g.dispose(); }
        if (!ImageIO.write(portada, "png", ruta.toFile())) {
            throw new IOException("No se pudo crear la portada de demostracion.");
        }
        return ruta.toString();
    }

    private void dibujarCentrado(Graphics2D g, String texto, int y) {
        String visible = texto.length() > 23 ? texto.substring(0, 23) : texto;
        int x = Math.max(10, (420 - g.getFontMetrics().stringWidth(visible)) / 2);
        g.drawString(visible, x, y);
    }
}
