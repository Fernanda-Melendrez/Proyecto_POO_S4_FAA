package Control;

/**
 * Administra el catalogo en memoria usando un arreglo de objetos Cancion.
 * El arreglo siempre mide exactamente la cantidad de canciones registradas:
 * para agregar o eliminar se crea un arreglo nuevo y se copian los elementos.
 */
public class ControlCanciones {
    private Cancion[] canciones;

    public ControlCanciones() {
        canciones = new Cancion[0];
    }

    /** Agrega una cancion si su clave no existe. Mantiene el orden por titulo. */
    public boolean agregarCancion(Cancion nueva) {
        if (nueva == null || nueva.getClave() == null || nueva.getClave().isBlank()) {
            return false;
        }
        if (buscarPosicion(nueva.getClave()) >= 0) {
            return false;
        }
        Cancion[] nuevo = new Cancion[canciones.length + 1];
        for (int i = 0; i < canciones.length; i++) {
            nuevo[i] = canciones[i];
        }
        nuevo[canciones.length] = nueva;
        canciones = nuevo;
        ordenarPorTitulo();
        return true;
    }

    /** Busqueda secuencial por clave, sin distinguir mayusculas y minusculas. */
    public Cancion consultarCancion(String clave) {
        int posicion = buscarPosicion(clave);
        if (posicion < 0) {
            return null;
        }
        return canciones[posicion];
    }

    /** Sustituye la cancion que tenga la misma clave. La clave nunca cambia. */
    public boolean modificarCancion(Cancion actualizada) {
        if (actualizada == null) {
            return false;
        }
        int posicion = buscarPosicion(actualizada.getClave());
        if (posicion < 0) {
            return false;
        }
        canciones[posicion] = actualizada;
        ordenarPorTitulo();
        return true;
    }

    /** Elimina la cancion creando un arreglo sin ella. */
    public boolean eliminarCancion(String clave) {
        int posicion = buscarPosicion(clave);
        if (posicion < 0) {
            return false;
        }
        Cancion[] nuevo = new Cancion[canciones.length - 1];
        int destino = 0;
        for (int i = 0; i < canciones.length; i++) {
            if (i != posicion) {
                nuevo[destino] = canciones[i];
                destino++;
            }
        }
        canciones = nuevo;
        return true;
    }

    /** Copia del arreglo, para que la interfaz no modifique el catalogo directamente. */
    public Cancion[] listarCanciones() {
        Cancion[] copia = new Cancion[canciones.length];
        for (int i = 0; i < canciones.length; i++) {
            copia[i] = canciones[i];
        }
        return copia;
    }

    public int getCantidad() {
        return canciones.length;
    }

    private int buscarPosicion(String clave) {
        if (clave == null) {
            return -1;
        }
        String buscada = clave.trim();
        for (int i = 0; i < canciones.length; i++) {
            if (canciones[i].getClave().equalsIgnoreCase(buscada)) {
                return i;
            }
        }
        return -1;
    }

    /** Ordenamiento por insercion segun el titulo (sin distinguir mayusculas). */
    private void ordenarPorTitulo() {
        for (int i = 1; i < canciones.length; i++) {
            Cancion actual = canciones[i];
            int j = i - 1;
            while (j >= 0 && compararTitulos(canciones[j], actual) > 0) {
                canciones[j + 1] = canciones[j];
                j--;
            }
            canciones[j + 1] = actual;
        }
    }

    private int compararTitulos(Cancion a, Cancion b) {
        String tituloA = a.getTitulo() == null ? "" : a.getTitulo();
        String tituloB = b.getTitulo() == null ? "" : b.getTitulo();
        return tituloA.compareToIgnoreCase(tituloB);
    }
}
