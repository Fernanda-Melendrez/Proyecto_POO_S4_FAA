package Control;

import java.util.ArrayList;
import java.util.Comparator;

/** Administra el catalogo en memoria. La validacion avanzada se agrega despues. */
public class ControlCanciones {
    private final ArrayList<Cancion> canciones;

    public ControlCanciones() {
        canciones = new ArrayList<>();
    }

    public boolean agregarCancion(Cancion nueva) {
        if (nueva == null || nueva.getClave() == null ||
                nueva.getClave().isBlank() || consultarCancion(nueva.getClave()) != null) {
            return false;
        }
        canciones.add(nueva);
        ordenarPorTitulo();
        return true;
    }

    public Cancion consultarCancion(String clave) {
        if (clave == null) return null;
        for (Cancion cancion : canciones) {
            if (clave.equalsIgnoreCase(cancion.getClave())) {
                return cancion;
            }
        }
        return null;
    }

    public boolean modificarCancion(Cancion actualizada) {
        if (actualizada == null || actualizada.getClave() == null) return false;
        for (int i = 0; i < canciones.size(); i++) {
            if (canciones.get(i).getClave().equalsIgnoreCase(actualizada.getClave())) {
                canciones.set(i, actualizada);
                ordenarPorTitulo();
                return true;
            }
        }
        return false;
    }

    public boolean eliminarCancion(String clave) {
        Cancion existente = consultarCancion(clave);
        return existente != null && canciones.remove(existente);
    }

    public ArrayList<Cancion> listarCanciones() {
        return new ArrayList<>(canciones);
    }

    private void ordenarPorTitulo() {
        canciones.sort(Comparator.comparing(Cancion::getTitulo,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
    }
}
