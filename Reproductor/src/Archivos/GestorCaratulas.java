package Archivos;

import Control.Cancion;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;

/**
 * Administra las imagenes de caratula: valida, copia a la carpeta caratulas/
 * (convertidas a PNG), localiza el archivo de cada cancion y elimina copias.
 */
public class GestorCaratulas {
    private final Path carpeta = Paths.get("caratulas").toAbsolutePath().normalize();

    /**
     * Convierte la ruta guardada en un archivo del sistema actual.
     * Los registros pueden tener separadores de Windows (\) o de Linux/Mac (/);
     * se cambian por el separador del equipo donde se ejecuta el programa.
     */
    public static File resolver(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            return null;
        }
        String normalizada = ruta.trim().replace('\\', File.separatorChar)
                .replace('/', File.separatorChar);
        return new File(normalizada).getAbsoluteFile();
    }

    /** Ruta absoluta de la imagen si existe; null si no esta disponible. */
    public String rutaDisponible(String ruta) {
        File archivo = resolver(ruta);
        if (archivo == null || !archivo.isFile()) {
            return null;
        }
        return archivo.getAbsolutePath();
    }

    /**
     * Si la caratula elegida es la misma que ya tenia la cancion, la conserva.
     * Si es nueva, la copia a caratulas/ en formato PNG y devuelve la ruta relativa.
     */
    public String preparar(Cancion cancion, String rutaAnterior) throws IOException {
        File origen = resolver(cancion.getRutaCaratula());
        validarImagen(origen);
        File anterior = resolver(rutaAnterior);
        if (anterior != null && origen.toPath().normalize().equals(anterior.toPath().normalize())) {
            return rutaAnterior;
        }
        Files.createDirectories(carpeta);
        String base = cancion.getClave().replaceAll("[^A-Za-z0-9_-]", "_");
        Path destino = Files.createTempFile(carpeta, base + "_", ".png");
        try {
            BufferedImage imagen = ImageIO.read(origen);
            if (imagen == null || !ImageIO.write(imagen, "png", destino.toFile())) {
                throw new IOException("No fue posible convertir la carátula a PNG.");
            }
            return Paths.get("caratulas").resolve(destino.getFileName()).toString();
        } catch (IOException ex) {
            Files.deleteIfExists(destino);
            throw ex;
        }
    }

    /** Valida la imagen elegida antes de guardar (tambien para avisos en vivo). */
    public void validarRuta(String ruta) throws IOException {
        validarImagen(resolver(ruta));
    }

    private void validarImagen(File archivo) throws IOException {
        if (archivo == null || !archivo.isFile() || !archivo.canRead()) {
            throw new IOException("La imagen no existe o no se puede leer");
        }
        String nombre = archivo.getName().toLowerCase();
        if (!nombre.endsWith(".png") && !nombre.endsWith(".jpg") && !nombre.endsWith(".jpeg")) {
            throw new IOException("La carátula debe ser JPG o PNG");
        }
        BufferedImage imagen;
        try {
            imagen = ImageIO.read(archivo);
        } catch (IOException | RuntimeException ex) {
            throw new IOException("El archivo no es una imagen válida");
        }
        if (imagen == null) {
            throw new IOException("El archivo no es una imagen válida");
        }
        if (imagen.getWidth() < 150 || imagen.getHeight() < 150) {
            throw new IOException("La imagen debe medir al menos 150 x 150 px");
        }
        if (imagen.getWidth() > 6000 || imagen.getHeight() > 6000) {
            throw new IOException("La imagen supera 6000 x 6000 px");
        }
    }

    /** Elimina una copia solo si esta dentro de caratulas/ (nunca archivos del usuario). */
    public void eliminarSiEsDelProyecto(String ruta) {
        File archivo = resolver(ruta);
        if (archivo == null) {
            return;
        }
        try {
            Path objetivo = archivo.toPath().normalize();
            if (objetivo.startsWith(carpeta) && !objetivo.equals(carpeta)) {
                Files.deleteIfExists(objetivo);
            }
        } catch (IOException ex) {
            // Si la imagen no se puede borrar, el registro ya quedo guardado correctamente.
        }
    }
}
