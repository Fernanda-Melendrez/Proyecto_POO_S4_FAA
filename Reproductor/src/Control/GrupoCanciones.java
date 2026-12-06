package Control;

/**
 * Agrupacion de canciones bajo un mismo nombre (un album o un artista).
 * La usa la Biblioteca visual para mostrar una tarjeta por grupo.
 */
public class GrupoCanciones {
    private final String nombre;
    private Cancion[] canciones;

    public GrupoCanciones(String nombre) {
        this.nombre = nombre;
        this.canciones = new Cancion[0];
    }

    public String getNombre() { return nombre; }

    public int getCantidad() { return canciones.length; }

    /** Primera cancion del grupo: de ella se toma la caratula de la tarjeta. */
    public Cancion getPrimera() {
        if (canciones.length == 0) {
            return null;
        }
        return canciones[0];
    }

    public Cancion[] getCanciones() {
        Cancion[] copia = new Cancion[canciones.length];
        for (int i = 0; i < canciones.length; i++) {
            copia[i] = canciones[i];
        }
        return copia;
    }

    /** Agrega al final creando un arreglo una posicion mas grande. */
    void agregar(Cancion cancion) {
        Cancion[] nuevo = new Cancion[canciones.length + 1];
        for (int i = 0; i < canciones.length; i++) {
            nuevo[i] = canciones[i];
        }
        nuevo[canciones.length] = cancion;
        canciones = nuevo;
    }
}
