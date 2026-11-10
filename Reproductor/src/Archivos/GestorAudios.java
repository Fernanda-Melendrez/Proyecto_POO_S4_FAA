package Archivos;

import Control.Cancion;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/** Copia un MP3 opcional a audios/ y permite reemplazarlo o quitarlo. */
public class GestorAudios {
    private final Path carpeta = Paths.get("audios").toAbsolutePath().normalize();
    private static final long MAX_BYTES = 100L * 1024 * 1024;

    public void validarRuta(String texto) throws IOException {
        if (texto == null || texto.isBlank()) return;
        Path ruta = Paths.get(texto).toAbsolutePath().normalize();
        if (!Files.isRegularFile(ruta) || !Files.isReadable(ruta)) {
            throw new IOException("El MP3 seleccionado no existe o no se puede leer.");
        }
        if (!ruta.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".mp3")) {
            throw new IOException("Selecciona un archivo .mp3.");
        }
        long n = Files.size(ruta);
        if (n < 128 || n > MAX_BYTES) {
            throw new IOException("El MP3 debe ocupar entre 128 bytes y 100 MB.");
        }
        // Comprobacion basica de cabecera. No sustituye la decodificacion al reproducir.
        byte[] inicio = new byte[8192];
        int usados;
        try (InputStream entrada = Files.newInputStream(ruta)) {
            usados = entrada.read(inicio);
        }
        boolean id3 = usados >= 3 && inicio[0] == 'I' && inicio[1] == 'D' && inicio[2] == '3';
        boolean trama = false;
        for (int i = 0; i + 1 < usados; i++) {
            if ((inicio[i] & 255) == 255 && (inicio[i + 1] & 0xE0) == 0xE0) {
                trama = true;
                break;
            }
        }
        if (!id3 && !trama) throw new IOException("No parece un archivo MP3 valido.");
    }

    public String preparar(Cancion cancion, String rutaAnterior) throws IOException {
        String texto = cancion.getRutaAudio();
        if (texto == null || texto.isBlank()) return "";
        Path origen = Paths.get(texto).toAbsolutePath().normalize();
        validarRuta(texto);
        if (rutaAnterior != null && !rutaAnterior.isBlank()
                && origen.equals(Paths.get(rutaAnterior).toAbsolutePath().normalize())) {
            return rutaAnterior;
        }
        Files.createDirectories(carpeta);
        String prefijo = cancion.getClave().replaceAll("[^A-Za-z0-9_-]", "_") + "_";
        Path destino = Files.createTempFile(carpeta, prefijo, ".mp3");
        try {
            Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING);
            return Paths.get("audios").resolve(destino.getFileName()).toString();
        } catch (IOException ex) {
            Files.deleteIfExists(destino);
            throw ex;
        }
    }

    public void eliminarSiEsDelProyecto(String texto) {
        if (texto == null || texto.isBlank()) return;
        try {
            Path ruta = Paths.get(texto).toAbsolutePath().normalize();
            if (ruta.startsWith(carpeta) && !ruta.equals(carpeta)) Files.deleteIfExists(ruta);
        } catch (IOException ignored) { /* La base de datos ya se guardo. */ }
    }
}
