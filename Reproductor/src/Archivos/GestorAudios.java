package Archivos;

import Control.Cancion;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Administra el archivo MP3 OPCIONAL asociado a una cancion.
 * El programa no reproduce audio: el MP3 solo se conserva como dato
 * (se valida, se copia a audios/ y se elimina cuando deja de usarse).
 */
public class GestorAudios {
    private final Path carpeta = Paths.get("audios").toAbsolutePath().normalize();
    private static final long MAX_BYTES = 100L * 1024 * 1024;

    public void validarRuta(String texto) throws IOException {
        if (texto == null || texto.isBlank()) {
            return;
        }
        File archivo = GestorCaratulas.resolver(texto);
        if (archivo == null || !archivo.isFile() || !archivo.canRead()) {
            throw new IOException("El MP3 no existe o no se puede leer");
        }
        if (!archivo.getName().toLowerCase().endsWith(".mp3")) {
            throw new IOException("Selecciona un archivo .mp3");
        }
        long tamanio = archivo.length();
        if (tamanio < 128 || tamanio > MAX_BYTES) {
            throw new IOException("El MP3 debe medir entre 128 bytes y 100 MB");
        }
        // Revision basica de la cabecera: etiqueta ID3 o inicio de trama MP3.
        byte[] inicio = new byte[8192];
        int leidos;
        try (InputStream entrada = Files.newInputStream(archivo.toPath())) {
            leidos = entrada.read(inicio);
        }
        boolean id3 = leidos >= 3 && inicio[0] == 'I' && inicio[1] == 'D' && inicio[2] == '3';
        boolean trama = false;
        int i = 0;
        while (i + 1 < leidos && !trama) {
            if ((inicio[i] & 255) == 255 && (inicio[i + 1] & 0xE0) == 0xE0) {
                trama = true;
            }
            i++;
        }
        if (!id3 && !trama) {
            throw new IOException("No parece un archivo MP3 válido");
        }
    }

    /** Copia el MP3 elegido a audios/ o conserva el anterior si no cambio. */
    public String preparar(Cancion cancion, String rutaAnterior) throws IOException {
        String texto = cancion.getRutaAudio();
        if (texto == null || texto.isBlank()) {
            return "";
        }
        validarRuta(texto);
        File origen = GestorCaratulas.resolver(texto);
        File anterior = GestorCaratulas.resolver(rutaAnterior);
        if (anterior != null && origen.toPath().normalize().equals(anterior.toPath().normalize())) {
            return rutaAnterior;
        }
        Files.createDirectories(carpeta);
        String prefijo = cancion.getClave().replaceAll("[^A-Za-z0-9_-]", "_") + "_";
        Path destino = Files.createTempFile(carpeta, prefijo, ".mp3");
        try {
            Files.copy(origen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
            return Paths.get("audios").resolve(destino.getFileName()).toString();
        } catch (IOException ex) {
            Files.deleteIfExists(destino);
            throw ex;
        }
    }

    /** Elimina una copia solo si esta dentro de audios/. */
    public void eliminarSiEsDelProyecto(String texto) {
        File archivo = GestorCaratulas.resolver(texto);
        if (archivo == null) {
            return;
        }
        try {
            Path ruta = archivo.toPath().normalize();
            if (ruta.startsWith(carpeta) && !ruta.equals(carpeta)) {
                Files.deleteIfExists(ruta);
            }
        } catch (IOException ex) {
            // El catalogo ya se guardo; un archivo sin borrar no afecta los datos.
        }
    }
}
