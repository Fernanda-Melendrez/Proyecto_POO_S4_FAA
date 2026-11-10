package Control;

/** Datos del formulario, antes de convertirlos a los tipos de la clase Cancion. */
public class DatosCancion {
    public String clave;
    public String titulo;
    public String genero;
    public String artista;
    public String anio;
    public String album;
    public String duracion;
    public String rutaCaratula;
    public String letra;
    public String rutaAudio;

    public DatosCancion(String clave, String titulo, String genero, String artista,
            String anio, String album, String duracion, String rutaCaratula, String letra) {
        this.clave = clave;
        this.titulo = titulo;
        this.genero = genero;
        this.artista = artista;
        this.anio = anio;
        this.album = album;
        this.duracion = duracion;
        this.rutaCaratula = rutaCaratula;
        this.letra = letra;
        this.rutaAudio = "";
    }

    public DatosCancion(String clave, String titulo, String genero, String artista,
            String anio, String album, String duracion, String rutaCaratula,
            String letra, String rutaAudio) {
        this(clave, titulo, genero, artista, anio, album, duracion, rutaCaratula, letra);
        this.rutaAudio = rutaAudio == null ? "" : rutaAudio;
    }
}
