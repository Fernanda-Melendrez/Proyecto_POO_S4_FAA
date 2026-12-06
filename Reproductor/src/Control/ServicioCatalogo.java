package Control;

import Archivos.GeneradorPDF;
import Archivos.GestorAudios;
import Archivos.GestorCaratulas;
import Archivos.RepositorioBinario;
import java.io.File;
import java.io.IOException;

/**
 * Funcionalidad del catalogo de canciones. La interfaz grafica SOLO llama a
 * estos metodos; aqui se valida, se verifican permisos, se busca, se filtra,
 * se ordena y se coordina el guardado binario y la generacion de PDF.
 *
 * Regla de seguridad: el catalogo en memoria solo cambia si el archivo se
 * guardo correctamente.
 */
public class ServicioCatalogo {
    public static final String POR_ALBUM = "ALBUM";
    public static final String POR_ARTISTA = "ARTISTA";

    private final Sesion sesion;
    private final RepositorioBinario repositorio;
    private final GestorCaratulas caratulas;
    private final GestorAudios audios;
    private final ValidadorCanciones validador;
    private final GeneradorPDF generadorPDF;
    private ControlCanciones control;

    public ServicioCatalogo(Sesion sesion) {
        if (sesion == null) {
            throw new IllegalArgumentException("Debes iniciar sesión.");
        }
        this.sesion = sesion;
        repositorio = new RepositorioBinario();
        caratulas = new GestorCaratulas();
        audios = new GestorAudios();
        validador = new ValidadorCanciones();
        generadorPDF = new GeneradorPDF();
        recargar();
    }

    // ================================================================ sesion y permisos

    public boolean esAdministrador() {
        return sesion.esAdministrador();
    }

    public Sesion getSesion() {
        return sesion;
    }

    /** Verificacion en Control: no basta con ocultar botones en la interfaz. */
    private void comprobarAdministrador() {
        if (!sesion.esAdministrador()) {
            throw new SecurityException("No tienes permiso: solo el administrador puede modificar canciones.");
        }
    }

    // ================================================================ lectura (Read)

    /** Vuelve a leer catalogo.dat. */
    public final void recargar() {
        Cancion[] almacenadas = repositorio.cargarCatalogo();
        control = prepararControl(almacenadas);
    }

    public Cancion[] listar() {
        return control.listarCanciones();
    }

    public int getCantidad() {
        return control.getCantidad();
    }

    public Cancion buscar(String clave) {
        if (clave == null) {
            return null;
        }
        return control.consultarCancion(clave.trim());
    }

    // ================================================================ validaciones

    /**
     * Valida un campo del formulario. Si es un registro NUEVO tambien revisa que
     * la clave no exista; al modificar, la clave existente es correcta.
     */
    public String validarCampo(String campo, String valor, boolean registroNuevo) {
        String error = validador.validarCampo(campo, valor);
        if (error == null && registroNuevo && campo.equals("Clave") && buscar(valor) != null) {
            error = "La clave ya está registrada";
        }
        return error;
    }

    /** Errores de todo el formulario (null donde el dato es correcto). */
    public String[] validarFormulario(DatosCancion datos, boolean registroNuevo) {
        String[] valores = datos.comoArreglo();
        String[] errores = new String[ValidadorCanciones.CAMPOS.length];
        for (int i = 0; i < errores.length; i++) {
            errores[i] = validarCampo(ValidadorCanciones.CAMPOS[i], valores[i], registroNuevo);
        }
        return errores;
    }

    /** Para bloquear caracteres incorrectos mientras se escribe. */
    public boolean esEscrituraPermitida(String campo, String textoCompleto) {
        return validador.esEscrituraPermitida(campo, textoCompleto);
    }

    // ================================================================ Create / Update / Delete

    public void agregar(DatosCancion datos) {
        comprobarAdministrador();
        Cancion nueva = validador.convertir(datos);
        if (buscar(nueva.getClave()) != null) {
            throw new IllegalArgumentException("Ya existe una canción con la clave " + nueva.getClave() + ".");
        }
        String caratulaNueva = null;
        String audioNuevo = null;
        try {
            caratulaNueva = caratulas.preparar(nueva, null);
            nueva.setRutaCaratula(caratulaNueva);
            audioNuevo = audios.preparar(nueva, null);
            nueva.setRutaAudio(audioNuevo);

            ControlCanciones proximo = prepararControl(control.listarCanciones());
            if (!proximo.agregarCancion(nueva)) {
                throw new IllegalArgumentException("No se pudo agregar la canción.");
            }
            repositorio.guardarCatalogo(proximo.listarCanciones());
            control = proximo;
        } catch (IOException | RuntimeException ex) {
            caratulas.eliminarSiEsDelProyecto(caratulaNueva);
            audios.eliminarSiEsDelProyecto(audioNuevo);
            throw new IllegalArgumentException("No se pudo registrar: " + ex.getMessage(), ex);
        }
    }

    public void modificar(DatosCancion datos) {
        comprobarAdministrador();
        Cancion nueva = validador.convertir(datos);
        Cancion anterior = buscar(nueva.getClave());
        if (anterior == null) {
            throw new IllegalArgumentException("No existe una canción con la clave " + nueva.getClave() + ".");
        }
        String caratulaNueva = null;
        String audioNuevo = null;
        try {
            caratulaNueva = caratulas.preparar(nueva, anterior.getRutaCaratula());
            nueva.setRutaCaratula(caratulaNueva);
            audioNuevo = audios.preparar(nueva, anterior.getRutaAudio());
            nueva.setRutaAudio(audioNuevo);

            ControlCanciones proximo = prepararControl(control.listarCanciones());
            if (!proximo.modificarCancion(nueva)) {
                throw new IllegalArgumentException("No se pudo modificar la canción.");
            }
            repositorio.guardarCatalogo(proximo.listarCanciones());
            control = proximo;
        } catch (IOException | RuntimeException ex) {
            if (caratulaNueva != null && !caratulaNueva.equals(anterior.getRutaCaratula())) {
                caratulas.eliminarSiEsDelProyecto(caratulaNueva);
            }
            if (audioNuevo != null && !audioNuevo.equals(anterior.getRutaAudio())) {
                audios.eliminarSiEsDelProyecto(audioNuevo);
            }
            throw new IllegalArgumentException("No se pudo modificar: " + ex.getMessage(), ex);
        }
        // Ya guardado: se borran archivos anteriores solo si ninguna otra cancion los usa.
        if (!caratulaNueva.equals(anterior.getRutaCaratula())) {
            eliminarCaratulaSinUso(anterior.getRutaCaratula());
        }
        if (!audioNuevo.equals(anterior.getRutaAudio())) {
            eliminarAudioSinUso(anterior.getRutaAudio());
        }
    }

    /**
     * Elimina la cancion del catalogo y despues quita su clave de las listas
     * para que no queden referencias huerfanas. Devuelve cuantas listas se
     * actualizaron.
     */
    public int eliminar(String clave) {
        comprobarAdministrador();
        Cancion anterior = buscar(clave);
        if (anterior == null) {
            throw new IllegalArgumentException("No existe una canción con esa clave.");
        }
        ControlCanciones proximo = prepararControl(control.listarCanciones());
        proximo.eliminarCancion(anterior.getClave());
        repositorio.guardarCatalogo(proximo.listarCanciones());
        control = proximo;

        eliminarCaratulaSinUso(anterior.getRutaCaratula());
        eliminarAudioSinUso(anterior.getRutaAudio());
        try {
            ServicioListas listas = new ServicioListas(sesion, this);
            return listas.quitarReferenciasInexistentes();
        } catch (RuntimeException ex) {
            // La cancion ya se elimino. Las listas se depuran despues con "Actualizar".
            return -1;
        }
    }

    /**
     * Agrega las 50 canciones ficticias de demostracion que aun no existan.
     * Nunca borra ni sustituye registros. Requiere permiso de administrador.
     */
    public int cargarCincuentaEjemplos() {
        comprobarAdministrador();
        try {
            Cancion[] muestras = new CatalogoDemostracion().generar();
            ControlCanciones proximo = prepararControl(control.listarCanciones());
            int agregadas = 0;
            for (int i = 0; i < muestras.length; i++) {
                if (proximo.consultarCancion(muestras[i].getClave()) == null) {
                    proximo.agregarCancion(muestras[i]);
                    agregadas++;
                }
            }
            if (agregadas > 0) {
                repositorio.guardarCatalogo(proximo.listarCanciones());
                control = proximo;
            }
            return agregadas;
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudieron crear las carátulas de demostración: "
                    + ex.getMessage(), ex);
        }
    }

    // ================================================================ busquedas y filtros

    /**
     * Filtra el catalogo. artista o album en null significan "todos".
     * El texto se busca en clave, titulo, artista y album.
     */
    public Cancion[] filtrar(String artista, String album, String texto) {
        Cancion[] todas = control.listarCanciones();
        Cancion[] resultado = new Cancion[todas.length];
        int cantidad = 0;
        for (int i = 0; i < todas.length; i++) {
            Cancion c = todas[i];
            boolean coincide = true;
            if (artista != null && !c.getArtista().equalsIgnoreCase(artista)) {
                coincide = false;
            }
            if (album != null && !c.getAlbum().equalsIgnoreCase(album)) {
                coincide = false;
            }
            if (!coincideTexto(c, texto)) {
                coincide = false;
            }
            if (coincide) {
                resultado[cantidad] = c;
                cantidad++;
            }
        }
        return recortar(resultado, cantidad);
    }

    /** Busca un texto dentro de un arreglo de canciones ya obtenido. */
    public Cancion[] buscarTexto(Cancion[] origen, String texto) {
        Cancion[] resultado = new Cancion[origen.length];
        int cantidad = 0;
        for (int i = 0; i < origen.length; i++) {
            if (coincideTexto(origen[i], texto)) {
                resultado[cantidad] = origen[i];
                cantidad++;
            }
        }
        return recortar(resultado, cantidad);
    }

    /** Nombres de artistas sin repetir y ordenados alfabeticamente. */
    public String[] artistas() {
        return valoresDistintos(POR_ARTISTA);
    }

    /** Nombres de albumes sin repetir y ordenados alfabeticamente. */
    public String[] albumes() {
        return valoresDistintos(POR_ALBUM);
    }

    /**
     * Agrupa las canciones por album o por artista (un GrupoCanciones por nombre).
     * Orden: grupos ordenados alfabeticamente; los de demostracion (DEMO) al final.
     */
    public GrupoCanciones[] agrupar(String criterio) {
        String[] nombres = valoresDistintos(criterio);
        GrupoCanciones[] grupos = new GrupoCanciones[nombres.length];
        for (int i = 0; i < nombres.length; i++) {
            grupos[i] = new GrupoCanciones(nombres[i]);
        }
        Cancion[] todas = control.listarCanciones();
        for (int i = 0; i < todas.length; i++) {
            String nombre = valorDe(todas[i], criterio);
            for (int g = 0; g < grupos.length; g++) {
                if (grupos[g].getNombre().equalsIgnoreCase(nombre)) {
                    grupos[g].agregar(todas[i]);
                    break;
                }
            }
        }
        ordenarGruposDemoAlFinal(grupos);
        return grupos;
    }

    /** Conserva los grupos cuyo nombre o alguna de sus canciones coincide con el texto. */
    public GrupoCanciones[] filtrarGrupos(GrupoCanciones[] grupos, String texto) {
        GrupoCanciones[] resultado = new GrupoCanciones[grupos.length];
        int cantidad = 0;
        String buscado = texto == null ? "" : texto.trim().toLowerCase();
        for (int i = 0; i < grupos.length; i++) {
            boolean coincide = grupos[i].getNombre().toLowerCase().contains(buscado);
            if (!coincide) {
                coincide = buscarTexto(grupos[i].getCanciones(), buscado).length > 0;
            }
            if (coincide) {
                resultado[cantidad] = grupos[i];
                cantidad++;
            }
        }
        GrupoCanciones[] exacto = new GrupoCanciones[cantidad];
        for (int i = 0; i < cantidad; i++) {
            exacto[i] = resultado[i];
        }
        return exacto;
    }

    public GrupoCanciones buscarGrupo(String criterio, String nombre) {
        GrupoCanciones[] grupos = agrupar(criterio);
        for (int i = 0; i < grupos.length; i++) {
            if (grupos[i].getNombre().equalsIgnoreCase(nombre)) {
                return grupos[i];
            }
        }
        return null;
    }

    // ================================================================ imagenes y PDF

    /** Ruta absoluta de la caratula de la cancion, o null si el archivo no existe. */
    public String rutaCaratula(Cancion cancion) {
        if (cancion == null) {
            return null;
        }
        return caratulas.rutaDisponible(cancion.getRutaCaratula());
    }

    /** Ruta absoluta de una imagen elegida en el formulario, solo si es una imagen valida. */
    public String rutaImagenValida(String ruta) {
        if (validador.validarCampo("Caratula", ruta) != null) {
            return null;
        }
        return caratulas.rutaDisponible(ruta);
    }

    public File archivoPDFSugerido(Cancion cancion) {
        return generadorPDF.archivoPredeterminado(cancion);
    }

    /** Crea el PDF de la cancion en el archivo indicado. Disponible para todos los usuarios. */
    public File generarPDF(String clave, File destino) throws IOException {
        Cancion cancion = buscar(clave);
        if (cancion == null) {
            throw new IOException("La canción ya no existe en el catálogo.");
        }
        File archivo = destino;
        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            archivo = new File(archivo.getPath() + ".pdf");
        }
        return generadorPDF.generar(cancion, archivo);
    }

    /** Genera el PDF en letras/ y lo abre o lo manda a imprimir. */
    public File abrirPDF(String clave, boolean imprimir) throws IOException {
        Cancion cancion = buscar(clave);
        if (cancion == null) {
            throw new IOException("La canción ya no existe en el catálogo.");
        }
        File creado = generadorPDF.generar(cancion, generadorPDF.archivoPredeterminado(cancion));
        generadorPDF.abrirConSistema(creado, imprimir);
        return creado;
    }

    // ================================================================ metodos auxiliares

    private ControlCanciones prepararControl(Cancion[] canciones) {
        ControlCanciones nuevo = new ControlCanciones();
        for (int i = 0; i < canciones.length; i++) {
            if (!nuevo.agregarCancion(canciones[i])) {
                throw new IllegalStateException("El catálogo tiene claves repetidas o inválidas.");
            }
        }
        return nuevo;
    }

    private boolean coincideTexto(Cancion c, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String contenido = (c.getClave() + " " + c.getTitulo() + " " + c.getArtista() + " "
                + c.getAlbum()).toLowerCase();
        return contenido.contains(texto.trim().toLowerCase());
    }

    private String valorDe(Cancion c, String criterio) {
        String valor = POR_ARTISTA.equals(criterio) ? c.getArtista() : c.getAlbum();
        if (valor == null || valor.isBlank()) {
            return "Sin especificar";
        }
        return valor;
    }

    private String[] valoresDistintos(String criterio) {
        Cancion[] todas = control.listarCanciones();
        String[] temporal = new String[todas.length];
        int cantidad = 0;
        for (int i = 0; i < todas.length; i++) {
            String valor = valorDe(todas[i], criterio);
            boolean repetido = false;
            for (int j = 0; j < cantidad; j++) {
                if (temporal[j].equalsIgnoreCase(valor)) {
                    repetido = true;
                    break;
                }
            }
            if (!repetido) {
                temporal[cantidad] = valor;
                cantidad++;
            }
        }
        String[] distintos = new String[cantidad];
        for (int i = 0; i < cantidad; i++) {
            distintos[i] = temporal[i];
        }
        ordenarTextos(distintos);
        return distintos;
    }

    /** Ordenamiento burbuja alfabetico, sin distinguir mayusculas. */
    private void ordenarTextos(String[] textos) {
        for (int i = 0; i < textos.length - 1; i++) {
            for (int j = 0; j < textos.length - 1 - i; j++) {
                if (textos[j].compareToIgnoreCase(textos[j + 1]) > 0) {
                    String auxiliar = textos[j];
                    textos[j] = textos[j + 1];
                    textos[j + 1] = auxiliar;
                }
            }
        }
    }

    /** Mueve al final los grupos formados solo por canciones DEMO (conserva el orden). */
    private void ordenarGruposDemoAlFinal(GrupoCanciones[] grupos) {
        for (int i = 1; i < grupos.length; i++) {
            GrupoCanciones actual = grupos[i];
            int j = i - 1;
            while (j >= 0 && esDemo(grupos[j]) && !esDemo(actual)) {
                grupos[j + 1] = grupos[j];
                j--;
            }
            grupos[j + 1] = actual;
        }
    }

    private boolean esDemo(GrupoCanciones grupo) {
        Cancion primera = grupo.getPrimera();
        return primera != null && primera.getClave().toUpperCase().startsWith("DEMO");
    }

    private Cancion[] recortar(Cancion[] origen, int cantidad) {
        Cancion[] exacto = new Cancion[cantidad];
        for (int i = 0; i < cantidad; i++) {
            exacto[i] = origen[i];
        }
        return exacto;
    }

    /** true si alguna cancion del catalogo actual usa ese archivo. */
    private boolean rutaEnUso(String ruta, boolean esCaratula) {
        File buscado = GestorCaratulas.resolver(ruta);
        if (buscado == null) {
            return false;
        }
        Cancion[] todas = control.listarCanciones();
        for (int i = 0; i < todas.length; i++) {
            String otra = esCaratula ? todas[i].getRutaCaratula() : todas[i].getRutaAudio();
            File archivo = GestorCaratulas.resolver(otra);
            if (archivo != null && archivo.getAbsolutePath().equals(buscado.getAbsolutePath())) {
                return true;
            }
        }
        return false;
    }

    /** Varias canciones de un album comparten la portada: solo se borra si ya nadie la usa. */
    private void eliminarCaratulaSinUso(String ruta) {
        if (!rutaEnUso(ruta, true)) {
            caratulas.eliminarSiEsDelProyecto(ruta);
        }
    }

    private void eliminarAudioSinUso(String ruta) {
        if (!rutaEnUso(ruta, false)) {
            audios.eliminarSiEsDelProyecto(ruta);
        }
    }
}
