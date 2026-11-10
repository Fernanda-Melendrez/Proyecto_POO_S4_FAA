package Archivos;

import Control.ListaReproduccion;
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

/** Almacena listas sin modificar el archivo del catalogo. */
public class RepositorioListas {
    private final Path ruta = Paths.get("datos", "listas.dat");

    public ArrayList<ListaReproduccion> cargarListas() {
        if (!Files.exists(ruta)) return new ArrayList<>();
        try {
            return leer(ruta);
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("No se pudieron leer las listas existentes: " + ex.getMessage(), ex);
        }
    }

    public void guardarListas(JFrame ventana, ArrayList<ListaReproduccion> listas) {
        Path temporal = null;
        try {
            Path carpeta = ruta.toAbsolutePath().getParent();
            Files.createDirectories(carpeta);
            temporal = Files.createTempFile(carpeta, "listas_temporal_", ".dat");
            Archivos.guarda(ventana, listas.toArray(new ListaReproduccion[0]), temporal.toString());
            ArrayList<ListaReproduccion> comprobadas = leer(temporal);
            if (comprobadas.size() != listas.size()) {
                throw new IOException("El archivo temporal de listas quedo incompleto.");
            }
            for (int i = 0; i < listas.size(); i++) {
                if (!comprobadas.get(i).getNombre().equals(listas.get(i).getNombre()) ||
                        !comprobadas.get(i).getClavesCanciones().equals(listas.get(i).getClavesCanciones())) {
                    throw new IOException("Los datos guardados de las listas no coinciden.");
                }
            }
            try {
                Files.move(temporal, ruta.toAbsolutePath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporal, ruta.toAbsolutePath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("No se pudieron guardar las listas: " + ex.getMessage(), ex);
        } finally {
            if (temporal != null) {
                try { Files.deleteIfExists(temporal); } catch (IOException ignored) { }
            }
        }
    }

    private ArrayList<ListaReproduccion> leer(Path archivo) throws IOException, ClassNotFoundException {
        ArrayList<ListaReproduccion> listas = new ArrayList<>();
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof Object[])) throw new IOException("Formato de listas no reconocido.");
            for (Object registro : (Object[]) objeto) {
                if (!(registro instanceof ListaReproduccion)) {
                    throw new IOException("Registro incompatible en el archivo de listas.");
                }
                listas.add((ListaReproduccion) registro);
            }
        }
        return listas;
    }
}
