package Control;

import Archivos.RepositorioListas;

/**
 * Administra las listas de canciones (crear, consultar, eliminar, agregar y
 * quitar canciones). Las listas se guardan en un arreglo ListaReproduccion[]
 * y cada lista guarda solo las claves de sus canciones.
 * Las listas son agrupaciones: el programa no reproduce audio.
 */
public class ServicioListas {
    private static final int MAXIMO_NOMBRE = 60;

    private final Sesion sesion;
    private final ServicioCatalogo catalogo;
    private final RepositorioListas repositorio;
    private ListaReproduccion[] listas;

    public ServicioListas(Sesion sesion, ServicioCatalogo catalogo) {
        if (sesion == null || catalogo == null) {
            throw new IllegalArgumentException("Sesión o catálogo no válido.");
        }
        this.sesion = sesion;
        this.catalogo = catalogo;
        this.repositorio = new RepositorioListas();
        recargar();
    }

    public boolean esAdministrador() {
        return sesion.esAdministrador();
    }

    /** Vuelve a leer listas.dat y las ordena por nombre. */
    public final void recargar() {
        ListaReproduccion[] leidas = repositorio.cargarListas();
        for (int i = 0; i < leidas.length; i++) {
            if (leidas[i] == null || leidas[i].getNombre() == null) {
                throw new IllegalStateException("El archivo de listas contiene información inválida.");
            }
        }
        ordenar(leidas);
        listas = leidas;
    }

    // ================================================================ consultas

    /** Copia de todas las listas, ordenadas por nombre. */
    public ListaReproduccion[] listar() {
        return copiar(listas);
    }

    /** Nombres de las listas, en el mismo orden que listar(). */
    public String[] nombres() {
        String[] nombres = new String[listas.length];
        for (int i = 0; i < listas.length; i++) {
            nombres[i] = listas[i].getNombre();
        }
        return nombres;
    }

    public ListaReproduccion buscar(String nombre) {
        int posicion = posicion(listas, nombre);
        if (posicion < 0) {
            return null;
        }
        return copiarUna(listas[posicion]);
    }

    /** Canciones de una lista, tomadas del catalogo. Se omiten claves inexistentes. */
    public Cancion[] cancionesDe(String nombre) {
        int posicion = posicion(listas, nombre);
        if (posicion < 0) {
            return new Cancion[0];
        }
        String[] claves = listas[posicion].getClavesCanciones();
        Cancion[] temporal = new Cancion[claves.length];
        int cantidad = 0;
        for (int i = 0; i < claves.length; i++) {
            Cancion cancion = catalogo.buscar(claves[i]);
            if (cancion != null) {
                temporal[cantidad] = cancion;
                cantidad++;
            }
        }
        Cancion[] canciones = new Cancion[cantidad];
        for (int i = 0; i < cantidad; i++) {
            canciones[i] = temporal[i];
        }
        return canciones;
    }

    // ================================================================ operaciones (solo administrador)

    public void crear(String nombre) {
        exigirAdministrador();
        String limpio = validarNombre(nombre);
        recargar();
        if (posicion(listas, limpio) >= 0) {
            throw new IllegalArgumentException("Ya existe una lista llamada \"" + limpio + "\".");
        }
        ListaReproduccion[] nuevas = new ListaReproduccion[listas.length + 1];
        ListaReproduccion[] copias = copiar(listas);
        for (int i = 0; i < copias.length; i++) {
            nuevas[i] = copias[i];
        }
        nuevas[copias.length] = new ListaReproduccion(limpio);
        persistir(nuevas);
    }

    /** Cambia el nombre de una lista conservando sus canciones. */
    public void renombrar(String nombreActual, String nombreNuevo) {
        exigirAdministrador();
        String limpio = validarNombre(nombreNuevo);
        recargar();
        ListaReproduccion[] nuevas = copiar(listas);
        int posicion = posicion(nuevas, nombreActual);
        if (posicion < 0) {
            throw new IllegalArgumentException("La lista seleccionada ya no existe.");
        }
        int otra = posicion(nuevas, limpio);
        if (otra >= 0 && otra != posicion) {
            throw new IllegalArgumentException("Ya existe una lista llamada \"" + limpio + "\".");
        }
        nuevas[posicion].setNombre(limpio);
        persistir(nuevas);
    }

    public void eliminar(String nombre) {
        exigirAdministrador();
        recargar();
        int posicion = posicion(listas, nombre);
        if (posicion < 0) {
            throw new IllegalArgumentException("La lista seleccionada ya no existe.");
        }
        ListaReproduccion[] copias = copiar(listas);
        ListaReproduccion[] nuevas = new ListaReproduccion[copias.length - 1];
        int destino = 0;
        for (int i = 0; i < copias.length; i++) {
            if (i != posicion) {
                nuevas[destino] = copias[i];
                destino++;
            }
        }
        persistir(nuevas);
    }

    public void agregarCancion(String nombre, String clave) {
        exigirAdministrador();
        recargar();
        if (catalogo.buscar(clave) == null) {
            throw new IllegalArgumentException("La canción no existe en el catálogo.");
        }
        ListaReproduccion[] nuevas = copiar(listas);
        int posicion = posicion(nuevas, nombre);
        if (posicion < 0) {
            throw new IllegalArgumentException("Selecciona una lista válida.");
        }
        if (nuevas[posicion].contiene(clave)) {
            throw new IllegalArgumentException("La canción ya pertenece a esta lista.");
        }
        nuevas[posicion].agregarCancion(clave);
        persistir(nuevas);
    }

    public void quitarCancion(String nombre, String clave) {
        exigirAdministrador();
        recargar();
        ListaReproduccion[] nuevas = copiar(listas);
        int posicion = posicion(nuevas, nombre);
        if (posicion < 0) {
            throw new IllegalArgumentException("Selecciona una lista válida.");
        }
        if (!nuevas[posicion].quitarCancion(clave)) {
            throw new IllegalArgumentException("La canción no está en la lista.");
        }
        persistir(nuevas);
    }

    /** Quita de todas las listas las claves que ya no existen en el catalogo. */
    public int quitarReferenciasInexistentes() {
        exigirAdministrador();
        recargar();
        ListaReproduccion[] nuevas = copiar(listas);
        int retiradas = 0;
        for (int i = 0; i < nuevas.length; i++) {
            String[] claves = nuevas[i].getClavesCanciones();
            for (int j = 0; j < claves.length; j++) {
                if (catalogo.buscar(claves[j]) == null) {
                    nuevas[i].quitarCancion(claves[j]);
                    retiradas++;
                }
            }
        }
        if (retiradas > 0) {
            persistir(nuevas);
        }
        return retiradas;
    }

    // ================================================================ auxiliares

    /** Guarda en disco y, solo si se guardo bien, actualiza la memoria. */
    private void persistir(ListaReproduccion[] nuevas) {
        ordenar(nuevas);
        repositorio.guardarListas(nuevas);
        listas = nuevas;
    }

    private void exigirAdministrador() {
        if (!sesion.esAdministrador()) {
            throw new SecurityException("No tienes permiso: solo el administrador puede modificar listas.");
        }
    }

    private String validarNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        while (limpio.contains("  ")) {
            limpio = limpio.replace("  ", " ");
        }
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("Escribe el nombre de la lista.");
        }
        if (limpio.length() > MAXIMO_NOMBRE) {
            throw new IllegalArgumentException("El nombre de la lista admite máximo " + MAXIMO_NOMBRE + " caracteres.");
        }
        if (limpio.indexOf('\n') >= 0 || limpio.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("El nombre de la lista no puede tener saltos de línea.");
        }
        boolean tieneLetraONumero = false;
        for (int i = 0; i < limpio.length(); i++) {
            if (Character.isLetterOrDigit(limpio.charAt(i))) {
                tieneLetraONumero = true;
            }
        }
        if (!tieneLetraONumero) {
            throw new IllegalArgumentException("El nombre de la lista debe contener letras o números.");
        }
        return limpio;
    }

    private int posicion(ListaReproduccion[] origen, String nombre) {
        if (nombre == null) {
            return -1;
        }
        for (int i = 0; i < origen.length; i++) {
            if (origen[i].getNombre().equalsIgnoreCase(nombre.trim())) {
                return i;
            }
        }
        return -1;
    }

    private ListaReproduccion[] copiar(ListaReproduccion[] origen) {
        ListaReproduccion[] copia = new ListaReproduccion[origen.length];
        for (int i = 0; i < origen.length; i++) {
            copia[i] = copiarUna(origen[i]);
        }
        return copia;
    }

    private ListaReproduccion copiarUna(ListaReproduccion lista) {
        ListaReproduccion copia = new ListaReproduccion(lista.getNombre());
        String[] claves = lista.getClavesCanciones();
        for (int i = 0; i < claves.length; i++) {
            copia.agregarCancion(claves[i]);
        }
        return copia;
    }

    /** Ordenamiento por seleccion segun el nombre de la lista. */
    private void ordenar(ListaReproduccion[] origen) {
        for (int i = 0; i < origen.length - 1; i++) {
            int menor = i;
            for (int j = i + 1; j < origen.length; j++) {
                if (origen[j].getNombre().compareToIgnoreCase(origen[menor].getNombre()) < 0) {
                    menor = j;
                }
            }
            ListaReproduccion auxiliar = origen[i];
            origen[i] = origen[menor];
            origen[menor] = auxiliar;
        }
    }
}
