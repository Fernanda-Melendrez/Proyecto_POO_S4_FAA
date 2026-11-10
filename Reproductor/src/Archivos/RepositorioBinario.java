package Archivos;

import Control.Cancion;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import javax.swing.JFrame;
import poo.Archivos;

/**
 * Usa la biblioteca ArchivosBinarios.jar para escribir los objetos.
 * Escribe primero un archivo temporal y comprueba su contenido para evitar
 * reemplazar un catalogo bueno con un archivo incompleto.
 */
public class RepositorioBinario {
    private final Path rutaCatalogo = Paths.get("datos", "catalogo.dat");

    public void guardarCatalogo(JFrame ventana, ArrayList<Cancion> canciones) {
        Path temporal = null;
        try {
            Files.createDirectories(rutaCatalogo.toAbsolutePath().getParent());
            temporal = Files.createTempFile(rutaCatalogo.toAbsolutePath().getParent(),
                    "catalogo_temporal_", ".dat");
            Archivos.guarda(ventana, canciones.toArray(new Cancion[0]), temporal.toString());
            // La biblioteca original no devuelve estado y atrapa sus excepciones.
            // Se comprueba la escritura antes de sustituir el archivo original.
            ArrayList<Cancion> comprobadas = leerArchivo(temporal);
            if (comprobadas.size() != canciones.size()) {
                throw new IOException("El catalogo temporal quedo incompleto.");
            }
            try {
                Files.move(temporal, rutaCatalogo.toAbsolutePath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporal, rutaCatalogo.toAbsolutePath(),
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("No se pudo guardar el catalogo: " + ex.getMessage(), ex);
        } finally {
            if (temporal != null) {
                try { Files.deleteIfExists(temporal); } catch (IOException ignored) { }
            }
        }
    }

    public ArrayList<Cancion> cargarCatalogo(JFrame ventana) {
        if (!Files.exists(rutaCatalogo)) return new ArrayList<>();
        try {
            return leerArchivo(rutaCatalogo);
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("No se pudo cargar el catalogo existente: " + ex.getMessage(), ex);
        }
    }

    private ArrayList<Cancion> leerArchivo(Path ruta) throws IOException, ClassNotFoundException {
        ArrayList<Cancion> resultado = new ArrayList<>();
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(ruta))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof Object[] registros)) {
                throw new IOException("Formato incorrecto del archivo binario.");
            }
            for (Object registro : registros) {
                if (!(registro instanceof Cancion cancion)) {
                    throw new IOException("El archivo contiene un registro incompatible.");
                }
                resultado.add(cancion);
            }
        }
        return resultado;
    }
}
