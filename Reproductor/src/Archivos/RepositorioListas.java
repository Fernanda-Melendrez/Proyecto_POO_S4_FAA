package Archivos;

import Control.ListaReproduccion;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import poo.Archivos;

/**
 * Guarda y recupera las listas (datos/listas.dat) como un arreglo ListaReproduccion[].
 * Usa el mismo procedimiento seguro que el catalogo: temporal, comprobacion y reemplazo.
 *
 * Migracion: si el archivo fue creado por la version anterior del programa,
 * primero se guarda una copia en datos/respaldos_migracion/ y despues se
 * reescribe con el formato nuevo (arreglos).
 */
public class RepositorioListas {
    private final Path ruta;

    public RepositorioListas() {
        ruta = Paths.get("datos", "listas.dat").toAbsolutePath();
    }

    public ListaReproduccion[] cargarListas() {
        if (!Files.exists(ruta)) {
            return new ListaReproduccion[0];
        }
        ListaReproduccion[] listas;
        try {
            listas = leer(ruta);
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("No se pudieron leer las listas (datos/listas.dat): "
                    + ex.getMessage(), ex);
        }
        if (requiereMigracion(listas)) {
            migrar(listas);
        }
        return listas;
    }

    public void guardarListas(ListaReproduccion[] listas) {
        Path temporal = null;
        try {
            Path carpeta = ruta.getParent();
            Files.createDirectories(carpeta);
            temporal = Files.createTempFile(carpeta, "listas_temporal_", ".dat");
            Archivos.guarda(null, listas, temporal.toString());

            ListaReproduccion[] comprobadas = leer(temporal);
            if (comprobadas.length != listas.length) {
                throw new IOException("El archivo temporal de listas quedó incompleto.");
            }
            for (int i = 0; i < listas.length; i++) {
                if (!mismaLista(comprobadas[i], listas[i])) {
                    throw new IOException("Los datos guardados de las listas no coinciden.");
                }
            }
            RepositorioBinario.reemplazar(temporal, ruta);
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("No se pudieron guardar las listas: " + ex.getMessage(), ex);
        } finally {
            RepositorioBinario.borrarTemporal(temporal);
        }
    }

    private boolean requiereMigracion(ListaReproduccion[] listas) {
        for (int i = 0; i < listas.length; i++) {
            if (listas[i].vieneDeFormatoAnterior()) {
                return true;
            }
        }
        return false;
    }

    /** Respalda el archivo anterior y lo reescribe con el formato de arreglos. */
    private void migrar(ListaReproduccion[] listas) {
        try {
            Path carpeta = ruta.getParent().resolve("respaldos_migracion");
            Files.createDirectories(carpeta);
            String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Files.copy(ruta, carpeta.resolve("listas_formato_anterior_" + fecha + ".dat"),
                    StandardCopyOption.REPLACE_EXISTING);
            guardarListas(listas);
        } catch (IOException | RuntimeException ex) {
            // Si no se pudo migrar, el archivo anterior sigue intacto y se puede leer.
        }
    }

    private boolean mismaLista(ListaReproduccion a, ListaReproduccion b) {
        if (!a.getNombre().equals(b.getNombre())) {
            return false;
        }
        String[] clavesA = a.getClavesCanciones();
        String[] clavesB = b.getClavesCanciones();
        if (clavesA.length != clavesB.length) {
            return false;
        }
        for (int i = 0; i < clavesA.length; i++) {
            if (!clavesA[i].equals(clavesB[i])) {
                return false;
            }
        }
        return true;
    }

    private ListaReproduccion[] leer(Path archivo) throws IOException, ClassNotFoundException {
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof Object[])) {
                throw new IOException("Formato de listas no reconocido.");
            }
            Object[] registros = (Object[]) objeto;
            ListaReproduccion[] listas = new ListaReproduccion[registros.length];
            for (int i = 0; i < registros.length; i++) {
                if (!(registros[i] instanceof ListaReproduccion)) {
                    throw new IOException("Registro incompatible en el archivo de listas.");
                }
                listas[i] = (ListaReproduccion) registros[i];
            }
            return listas;
        }
    }
}
