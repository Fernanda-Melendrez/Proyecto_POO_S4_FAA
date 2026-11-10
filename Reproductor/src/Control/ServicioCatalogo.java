package Control;

import Archivos.GestorCaratulas;
import Archivos.GestorAudios;
import Archivos.RepositorioBinario;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JFrame;

/**
 * Coordina las operaciones del catalogo y su almacenamiento.
 * Solo actualiza el catalogo en memoria si se guardo el archivo correctamente.
 */
public class ServicioCatalogo {
    private final JFrame ventana;
    private final Sesion sesion;
    private final RepositorioBinario repositorio;
    private final GestorCaratulas caratulas;
    private final GestorAudios audios;
    private final ValidadorCanciones validador;
    private ControlCanciones control;

    public ServicioCatalogo(JFrame ventana, Sesion sesion) {
        this.ventana = ventana;
        if (sesion == null) throw new IllegalArgumentException("Debes iniciar sesion.");
        this.sesion = sesion;
        repositorio = new RepositorioBinario();
        caratulas = new GestorCaratulas();
        audios = new GestorAudios();
        validador = new ValidadorCanciones();
        recargar();
    }

    public final synchronized void recargar() {
        ArrayList<Cancion> almacenadas = repositorio.cargarCatalogo(ventana);
        ControlCanciones temporal = prepararControl(almacenadas);
        control = temporal;
    }

    public boolean esAdministrador() { return sesion.esAdministrador(); }

    private void comprobarAdministrador() {
        if (!sesion.esAdministrador()) {
            throw new SecurityException("Solo el administrador puede modificar canciones.");
        }
    }

    public synchronized ArrayList<Cancion> listar() {
        return control.listarCanciones();
    }

    public synchronized Cancion buscar(String clave) {
        return control.consultarCancion(clave == null ? null : clave.trim());
    }

    public synchronized void agregar(DatosCancion datos) {
        comprobarAdministrador();
        Cancion nueva = validador.convertir(datos);
        if (buscar(nueva.getClave()) != null) {
            throw new IllegalArgumentException("Ya existe una cancion con esa clave.");
        }
        String copiaNueva = null;
        String audioNuevo = null;
        try {
            copiaNueva = caratulas.preparar(nueva, null);
            nueva.setRutaCaratula(copiaNueva);
            audioNuevo = audios.preparar(nueva, null);
            nueva.setRutaAudio(audioNuevo);
            ControlCanciones proximo = prepararControl(control.listarCanciones());
            if (!proximo.agregarCancion(nueva)) {
                throw new IllegalArgumentException("No se pudo agregar la cancion.");
            }
            repositorio.guardarCatalogo(ventana, proximo.listarCanciones());
            control = proximo;
        } catch (IOException | RuntimeException ex) {
            caratulas.eliminarSiEsDelProyecto(copiaNueva);
            audios.eliminarSiEsDelProyecto(audioNuevo);
            throw new IllegalArgumentException("No se pudo registrar: " + ex.getMessage(), ex);
        }
    }

    public synchronized void modificar(DatosCancion datos) {
        comprobarAdministrador();
        Cancion nueva = validador.convertir(datos);
        Cancion anterior = buscar(nueva.getClave());
        if (anterior == null) {
            throw new IllegalArgumentException("No existe una cancion con esa clave.");
        }
        String copiaNueva = null;
        String audioNuevo = null;
        try {
            copiaNueva = caratulas.preparar(nueva, anterior.getRutaCaratula());
            nueva.setRutaCaratula(copiaNueva);
            audioNuevo = audios.preparar(nueva, anterior.getRutaAudio());
            nueva.setRutaAudio(audioNuevo);
            ControlCanciones proximo = prepararControl(control.listarCanciones());
            if (!proximo.modificarCancion(nueva)) {
                throw new IllegalArgumentException("No se pudo modificar la cancion.");
            }
            repositorio.guardarCatalogo(ventana, proximo.listarCanciones());
            control = proximo;
            if (!anterior.getRutaCaratula().equals(copiaNueva)) {
                caratulas.eliminarSiEsDelProyecto(anterior.getRutaCaratula());
            }
            if (!anterior.getRutaAudio().equals(audioNuevo)) {
                audios.eliminarSiEsDelProyecto(anterior.getRutaAudio());
            }
        } catch (IOException | RuntimeException ex) {
            if (copiaNueva != null && !copiaNueva.equals(anterior.getRutaCaratula())) {
                caratulas.eliminarSiEsDelProyecto(copiaNueva);
            }
            if (audioNuevo != null && !audioNuevo.equals(anterior.getRutaAudio())) {
                audios.eliminarSiEsDelProyecto(audioNuevo);
            }
            throw new IllegalArgumentException("No se pudo modificar: " + ex.getMessage(), ex);
        }
    }

    public synchronized void eliminar(String clave) {
        comprobarAdministrador();
        Cancion anterior = buscar(clave);
        if (anterior == null) {
            throw new IllegalArgumentException("No existe una cancion con esa clave.");
        }
        ControlCanciones proximo = prepararControl(control.listarCanciones());
        proximo.eliminarCancion(anterior.getClave());
        repositorio.guardarCatalogo(ventana, proximo.listarCanciones());
        control = proximo;
        caratulas.eliminarSiEsDelProyecto(anterior.getRutaCaratula());
        audios.eliminarSiEsDelProyecto(anterior.getRutaAudio());
    }


    /**
     * Agrega solo canciones DEMO que aun no existan. Nunca borra ni sustituye registros reales.
     * Requiere permiso de administrador; el guardado se realiza una sola vez.
     */
    public synchronized int cargarCincuentaEjemplos() {
        comprobarAdministrador();
        try {
            ArrayList<Cancion> muestras = new CatalogoDemostracion().generar();
            ControlCanciones proximo = prepararControl(control.listarCanciones());
            int agregadas = 0;
            for (Cancion demo : muestras) {
                if (proximo.consultarCancion(demo.getClave()) == null) {
                    if (!proximo.agregarCancion(demo)) {
                        throw new IllegalStateException("No se pudo agregar " + demo.getClave());
                    }
                    agregadas++;
                }
            }
            if (agregadas > 0) {
                repositorio.guardarCatalogo(ventana, proximo.listarCanciones());
                control = proximo;
            }
            return agregadas;
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudieron crear las caratulas demo: " + ex.getMessage(), ex);
        }
    }

    private ControlCanciones prepararControl(ArrayList<Cancion> lista) {
        ControlCanciones nuevo = new ControlCanciones();
        for (Cancion cancion : lista) {
            if (!nuevo.agregarCancion(cancion)) {
                throw new IllegalStateException("El catalogo tiene claves repetidas o invalidas.");
            }
        }
        return nuevo;
    }
}
