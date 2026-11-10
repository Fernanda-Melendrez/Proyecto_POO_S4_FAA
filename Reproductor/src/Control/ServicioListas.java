package Control;

import Archivos.RepositorioListas;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.JFrame;

/** Gestiona listas usando solo claves, sin duplicar canciones del catalogo. */
public class ServicioListas {
    private final JFrame ventana;
    private final Sesion sesion;
    private final ServicioCatalogo catalogo;
    private final RepositorioListas repositorio = new RepositorioListas();
    private ArrayList<ListaReproduccion> listas;

    public ServicioListas(JFrame ventana, Sesion sesion, ServicioCatalogo catalogo) {
        if (sesion == null || catalogo == null) throw new IllegalArgumentException("Sesion o catalogo no valido.");
        this.ventana = ventana;
        this.sesion = sesion;
        this.catalogo = catalogo;
        recargar();
    }

    public final synchronized void recargar() {
        listas = repositorio.cargarListas();
        for (ListaReproduccion lista : listas) {
            if (lista == null || lista.getNombre() == null) {
                throw new IllegalStateException("El archivo de listas contiene informacion invalida.");
            }
        }
        ordenar(listas);
    }

    public synchronized ArrayList<ListaReproduccion> listar() {
        ArrayList<ListaReproduccion> copia = copiar(listas);
        ordenar(copia);
        return copia;
    }

    public synchronized ListaReproduccion buscar(String nombre) {
        ListaReproduccion encontrada = encontrar(listas, nombre);
        return encontrada == null ? null : copiarUna(encontrada);
    }

    public synchronized ArrayList<Cancion> cancionesDe(String nombre) {
        ListaReproduccion lista = encontrar(listas, nombre);
        ArrayList<Cancion> canciones = new ArrayList<>();
        if (lista == null) return canciones;
        for (String clave : lista.getClavesCanciones()) {
            Cancion cancion = catalogo.buscar(clave);
            if (cancion != null) canciones.add(cancion);
        }
        return canciones;
    }

    public synchronized void crear(String nombre) {
        exigirAdministrador();
        String limpio = validarNombre(nombre);
        recargar();
        if (encontrar(listas, limpio) != null) throw new IllegalArgumentException("Ya existe una lista con ese nombre.");
        ArrayList<ListaReproduccion> nuevas = copiar(listas);
        nuevas.add(new ListaReproduccion(limpio));
        persistir(nuevas);
    }

    public synchronized void eliminar(String nombre) {
        exigirAdministrador();
        recargar();
        ArrayList<ListaReproduccion> nuevas = copiar(listas);
        ListaReproduccion lista = encontrar(nuevas, nombre);
        if (lista == null) throw new IllegalArgumentException("La lista seleccionada ya no existe.");
        nuevas.remove(lista);
        persistir(nuevas);
    }

    public synchronized void agregarCancion(String nombre, String clave) {
        exigirAdministrador();
        recargar();
        if (catalogo.buscar(clave) == null) throw new IllegalArgumentException("La cancion no existe en el catalogo.");
        ArrayList<ListaReproduccion> nuevas = copiar(listas);
        ListaReproduccion lista = encontrar(nuevas, nombre);
        if (lista == null) throw new IllegalArgumentException("Selecciona una lista valida.");
        if (lista.getClavesCanciones().stream().anyMatch(k -> k.equalsIgnoreCase(clave))) {
            throw new IllegalArgumentException("La cancion ya pertenece a esta lista.");
        }
        if (!lista.agregarCancion(clave)) throw new IllegalArgumentException("No se pudo agregar la cancion.");
        persistir(nuevas);
    }

    public synchronized void quitarCancion(String nombre, String clave) {
        exigirAdministrador();
        recargar();
        ArrayList<ListaReproduccion> nuevas = copiar(listas);
        ListaReproduccion lista = encontrar(nuevas, nombre);
        if (lista == null) throw new IllegalArgumentException("Selecciona una lista valida.");
        String claveExistente = null;
        for (String k : lista.getClavesCanciones()) {
            if (k.equalsIgnoreCase(clave)) { claveExistente = k; break; }
        }
        if (claveExistente == null) throw new IllegalArgumentException("La cancion no esta en la lista.");
        lista.quitarCancion(claveExistente);
        persistir(nuevas);
    }

    /** Depura claves que dejaron de existir tras eliminar una cancion del catalogo. */
    public synchronized int quitarReferenciasInexistentes() {
        exigirAdministrador();
        recargar();
        ArrayList<ListaReproduccion> nuevas = copiar(listas);
        int retiradas = 0;
        for (ListaReproduccion lista : nuevas) {
            for (String clave : lista.getClavesCanciones()) {
                if (catalogo.buscar(clave) == null) {
                    lista.quitarCancion(clave);
                    retiradas++;
                }
            }
        }
        if (retiradas > 0) persistir(nuevas);
        return retiradas;
    }

    private void persistir(ArrayList<ListaReproduccion> nuevas) {
        ordenar(nuevas);
        repositorio.guardarListas(ventana, nuevas);
        listas = nuevas;
    }

    private void exigirAdministrador() {
        if (!sesion.esAdministrador()) throw new SecurityException("Solo el administrador puede modificar listas.");
    }

    private String validarNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.isBlank() || limpio.length() > 60 || limpio.contains("\n")) {
            throw new IllegalArgumentException("Escribe un nombre de lista de 1 a 60 caracteres.");
        }
        return limpio;
    }

    private ListaReproduccion encontrar(ArrayList<ListaReproduccion> origen, String nombre) {
        if (nombre == null) return null;
        for (ListaReproduccion lista : origen) {
            if (lista.getNombre().equalsIgnoreCase(nombre.trim())) return lista;
        }
        return null;
    }

    private ArrayList<ListaReproduccion> copiar(ArrayList<ListaReproduccion> origen) {
        ArrayList<ListaReproduccion> copia = new ArrayList<>();
        for (ListaReproduccion lista : origen) copia.add(copiarUna(lista));
        return copia;
    }

    private ListaReproduccion copiarUna(ListaReproduccion lista) {
        ListaReproduccion copia = new ListaReproduccion(lista.getNombre());
        for (String clave : lista.getClavesCanciones()) copia.agregarCancion(clave);
        return copia;
    }

    private void ordenar(ArrayList<ListaReproduccion> origen) {
        origen.sort(Comparator.comparing(ListaReproduccion::getNombre, String.CASE_INSENSITIVE_ORDER));
    }
}
