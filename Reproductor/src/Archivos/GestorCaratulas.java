package Archivos;

import Control.Cancion;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;

/** Copia caratulas elegidas a la carpeta del proyecto (en PNG). */
public class GestorCaratulas {
    private final Path carpeta = Paths.get("caratulas").toAbsolutePath().normalize();

    public String preparar(Cancion cancion, String rutaAnterior) throws IOException {
        String origenTexto = cancion.getRutaCaratula();
        Path origen = Paths.get(origenTexto).toAbsolutePath().normalize();
        if (rutaAnterior != null && !rutaAnterior.isBlank()
                && origen.equals(Paths.get(rutaAnterior).toAbsolutePath().normalize())) {
            validarImagen(origen);
            return rutaAnterior;
        }
        validarImagen(origen);
        Files.createDirectories(carpeta);
        String base = cancion.getClave().replaceAll("[^A-Za-z0-9_-]", "_");
        Path destino = Files.createTempFile(carpeta, base + "_", ".png");
        try {
            BufferedImage imagen = ImageIO.read(origen.toFile());
            if (!ImageIO.write(imagen, "png", destino.toFile())) {
                throw new IOException("No fue posible convertir la caratula a PNG.");
            }
            return Paths.get("caratulas").resolve(destino.getFileName()).toString();
        } catch (IOException | RuntimeException ex) {
            Files.deleteIfExists(destino);
            throw ex;
        }
    }

    /** Valida la imagen elegida antes de guardar, tambien para avisos en vivo. */
    public void validarRuta(String ruta) throws IOException {
        validarImagen(Paths.get(ruta).toAbsolutePath().normalize());
    }

    private void validarImagen(Path origen) throws IOException {
        File archivo = origen.toFile();
        if (!archivo.isFile() || !archivo.canRead()) {
            throw new IOException("Selecciona una imagen de caratula existente.");
        }
        String nombre = archivo.getName().toLowerCase();
        if (!nombre.endsWith(".png") && !nombre.endsWith(".jpg")
                && !nombre.endsWith(".jpeg")) {
            throw new IOException("La caratula debe ser JPG o PNG.");
        }
        BufferedImage imagen = ImageIO.read(archivo);
        if (imagen == null) {
            throw new IOException("No se puede leer la imagen seleccionada.");
        }
        if (imagen.getWidth() < 150 || imagen.getHeight() < 150) {
            throw new IOException("La imagen debe medir al menos 150 x 150 pixeles.");
        }
        if (imagen.getWidth() > 6000 || imagen.getHeight() > 6000) {
            throw new IOException("La imagen es demasiado grande (maximo 6000 x 6000 pixeles).");
        }
    }

    public void eliminarSiEsDelProyecto(String ruta) {
        if (ruta == null || ruta.isBlank()) return;
        try {
            Path objetivo = Paths.get(ruta).toAbsolutePath().normalize();
            if (objetivo.startsWith(carpeta) && !objetivo.equals(carpeta)) {
                Files.deleteIfExists(objetivo);
            }
        } catch (IOException ex) {
            // Una imagen no eliminada no debe borrar el registro de la cancion.
        }
    }
}
