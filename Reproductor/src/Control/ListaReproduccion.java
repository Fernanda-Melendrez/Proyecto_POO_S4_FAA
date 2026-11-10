package Control;

import java.io.Serializable;
import java.util.ArrayList;

/** Almacena claves de canciones, evitando duplicar los objetos Cancion. */
public class ListaReproduccion implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private final ArrayList<String> clavesCanciones;

    public ListaReproduccion(String nombre) {
        this.nombre = nombre;
        this.clavesCanciones = new ArrayList<>();
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public boolean agregarCancion(String clave) {
        if (clave == null || clave.isBlank() || clavesCanciones.contains(clave)) {
            return false;
        }
        return clavesCanciones.add(clave);
    }

    public boolean quitarCancion(String clave) {
        return clavesCanciones.remove(clave);
    }

    public ArrayList<String> getClavesCanciones() {
        return new ArrayList<>(clavesCanciones);
    }
}
