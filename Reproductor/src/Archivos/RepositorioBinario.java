package Archivos;

import Control.Cancion;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import poo.Archivos;

/**
 * Guarda y recupera el catalogo (datos/catalogo.dat) como un arreglo Cancion[].
 * Escribe con la biblioteca ArchivosBinarios.jar (clase poo.Archivos).
 *
 * Para no dañar el archivo bueno si algo falla:
 * 1) se escribe primero un archivo temporal,
 * 2) se vuelve a leer y se compara con lo que se queria guardar,
 * 3) solo entonces se reemplaza catalogo.dat.
 */
public class RepositorioBinario {
    private final Path rutaCatalogo;

    public RepositorioBinario() {
        rutaCatalogo = Paths.get("datos", "catalogo.dat").toAbsolutePath();
    }

    public Cancion[] cargarCatalogo() {
        if (!Files.exists(rutaCatalogo)) {
            return new Cancion[0];
        }
        try {
            return leerArchivo(rutaCatalogo);
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("No se pudo leer el catálogo (datos/catalogo.dat): "
                    + ex.getMessage(), ex);
        }
    }

    public void guardarCatalogo(Cancion[] canciones) {
        Path temporal = null;
        try {
            Path carpeta = rutaCatalogo.getParent();
            Files.createDirectories(carpeta);
            temporal = Files.createTempFile(carpeta, "catalogo_temporal_", ".dat");
            // La biblioteca recibe un arreglo de objetos y lo serializa completo.
            Archivos.guarda(null, canciones, temporal.toString());

            Cancion[] comprobadas = leerArchivo(temporal);
            if (comprobadas.length != canciones.length) {
                throw new IOException("El archivo temporal quedó incompleto.");
            }
            for (int i = 0; i < canciones.length; i++) {
                if (!comprobadas[i].getClave().equals(canciones[i].getClave())) {
                    throw new IOException("Los datos escritos no coinciden con el catálogo.");
                }
            }
            reemplazar(temporal, rutaCatalogo);
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("No se pudo guardar el catálogo: " + ex.getMessage(), ex);
        } finally {
            borrarTemporal(temporal);
        }
    }

    private Cancion[] leerArchivo(Path ruta) throws IOException, ClassNotFoundException {
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(ruta))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof Object[])) {
                throw new IOException("Formato incorrecto del archivo binario.");
            }
            Object[] registros = (Object[]) objeto;
            Cancion[] canciones = new Cancion[registros.length];
            for (int i = 0; i < registros.length; i++) {
                if (!(registros[i] instanceof Cancion)) {
                    throw new IOException("El archivo contiene un registro incompatible.");
                }
                canciones[i] = (Cancion) registros[i];
            }
            return canciones;
        }
    }

    /** Sustituye el archivo original por el temporal ya comprobado. */
    static void reemplazar(Path temporal, Path destino) throws IOException {
        try {
            Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    static void borrarTemporal(Path temporal) {
        if (temporal == null) {
            return;
        }
        try {
            Files.deleteIfExists(temporal);
        } catch (IOException ex) {
            // Un temporal que no se pudo borrar no afecta al archivo original.
        }
    }
}
