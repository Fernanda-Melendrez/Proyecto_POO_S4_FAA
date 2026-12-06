package Control;

/**
 * Datos del formulario tal como los escribe el usuario (todos como texto),
 * antes de validarlos y convertirlos a un objeto Cancion.
 */
public class DatosCancion {
    private final String clave;
    private final String titulo;
    private final String genero;
    private final String artista;
    private final String anio;
    private final String album;
    private final String duracion;
    private final String rutaCaratula;
    private final String letra;
    private final String rutaAudio;

    public DatosCancion(String clave, String titulo, String genero, String artista,
            String anio, String album, String duracion, String rutaCaratula,
            String letra, String rutaAudio) {
        this.clave = clave;
        this.titulo = titulo;
        this.genero = genero;
        this.artista = artista;
        this.anio = anio;
        this.album = album;
        this.duracion = duracion;
        this.rutaCaratula = rutaCaratula;
        this.letra = letra;
        this.rutaAudio = rutaAudio == null ? "" : rutaAudio;
    }

    public String getClave() { return clave; }
    public String getTitulo() { return titulo; }
    public String getGenero() { return genero; }
    public String getArtista() { return artista; }
    public String getAnio() { return anio; }
    public String getAlbum() { return album; }
    public String getDuracion() { return duracion; }
    public String getRutaCaratula() { return rutaCaratula; }
    public String getLetra() { return letra; }
    public String getRutaAudio() { return rutaAudio; }

    /**
     * Devuelve los valores en el mismo orden que ValidadorCanciones.CAMPOS.
     * Permite validar todo el formulario con un ciclo for.
     */
    public String[] comoArreglo() {
        String[] valores = {clave, titulo, genero, artista, anio, album,
            duracion, rutaCaratula, letra, rutaAudio};
        return valores;
    }
}
