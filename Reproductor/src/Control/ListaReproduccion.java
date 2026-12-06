package Control;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.io.Serializable;

/**
 * Lista de canciones. Solo guarda las CLAVES de las canciones en un arreglo
 * de cadenas, asi no se duplican los objetos Cancion del catalogo.
 */
public class ListaReproduccion implements Serializable {
    /** Se conserva el mismo numero de version que usaban los archivos anteriores. */
    private static final long serialVersionUID = 1L;

    private String nombre;
    /** Formato actual: arreglo de claves. */
    private String[] claves;
    /** No se guarda: indica si el objeto se leyo con el formato anterior. */
    private transient boolean formatoAnterior;

    public ListaReproduccion(String nombre) {
        this.nombre = nombre;
        this.claves = new String[0];
        this.formatoAnterior = false;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** Cantidad de canciones de la lista. */
    public int getCantidad() {
        return claves.length;
    }

    /** Devuelve una copia del arreglo para que nadie modifique la lista desde fuera. */
    public String[] getClavesCanciones() {
        String[] copia = new String[claves.length];
        for (int i = 0; i < claves.length; i++) {
            copia[i] = claves[i];
        }
        return copia;
    }

    /** Busca una clave sin distinguir mayusculas y minusculas. Devuelve su posicion o -1. */
    public int buscarPosicion(String clave) {
        if (clave == null) {
            return -1;
        }
        for (int i = 0; i < claves.length; i++) {
            if (claves[i].equalsIgnoreCase(clave.trim())) {
                return i;
            }
        }
        return -1;
    }

    public boolean contiene(String clave) {
        return buscarPosicion(clave) >= 0;
    }

    /** Agrega al final: crea un arreglo una posicion mas grande y copia los elementos. */
    public boolean agregarCancion(String clave) {
        if (clave == null || clave.isBlank() || contiene(clave)) {
            return false;
        }
        String[] nuevo = new String[claves.length + 1];
        for (int i = 0; i < claves.length; i++) {
            nuevo[i] = claves[i];
        }
        nuevo[claves.length] = clave.trim();
        claves = nuevo;
        return true;
    }

    /** Quita una clave: crea un arreglo una posicion mas chico sin ese elemento. */
    public boolean quitarCancion(String clave) {
        int posicion = buscarPosicion(clave);
        if (posicion < 0) {
            return false;
        }
        String[] nuevo = new String[claves.length - 1];
        int destino = 0;
        for (int i = 0; i < claves.length; i++) {
            if (i != posicion) {
                nuevo[destino] = claves[i];
                destino++;
            }
        }
        claves = nuevo;
        return true;
    }

    /** true si este objeto se recupero de un archivo con el formato anterior. */
    public boolean vieneDeFormatoAnterior() {
        return formatoAnterior;
    }

    /**
     * Lectura compatible con los dos formatos del archivo listas.dat.
     * Formato actual: campo "claves" (String[]).
     * Formato anterior: campo "clavesCanciones", que era una coleccion de Java.
     * En el segundo caso cada clave se copia, una por una, al arreglo.
     */
    private void readObject(ObjectInputStream entrada) throws IOException, ClassNotFoundException {
        ObjectInputStream.GetField campos = entrada.readFields();
        ObjectStreamClass descripcion = campos.getObjectStreamClass();
        nombre = (String) campos.get("nombre", null);
        claves = new String[0];
        formatoAnterior = false;

        if (descripcion.getField("claves") != null) {
            Object guardadas = campos.get("claves", null);
            if (guardadas instanceof String[]) {
                String[] arreglo = (String[]) guardadas;
                for (int i = 0; i < arreglo.length; i++) {
                    agregarCancion(arreglo[i]);
                }
            }
        } else if (descripcion.getField("clavesCanciones") != null) {
            formatoAnterior = true;
            Object anteriores = campos.get("clavesCanciones", null);
            if (anteriores instanceof Iterable) {
                for (Object clave : (Iterable<?>) anteriores) {
                    if (clave instanceof String) {
                        agregarCancion((String) clave);
                    }
                }
            }
        }
        if (nombre == null) {
            throw new IOException("Una lista guardada no tiene nombre.");
        }
    }
}
