package Control;

import java.io.Serializable;

/** Representa una cancion del catalogo. */
public class Cancion implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String clave;
    private String titulo;
    private String genero;
    private String artista;
    private int anio;
    private String album;
    private int duracionSegundos;
    private String rutaCaratula;
    private String letra;
    /** Archivo MP3 opcional, relativo a la carpeta del proyecto. */
    private String rutaAudio;

    public Cancion(String clave, String titulo, String genero, String artista,
            int anio, String album, int duracionSegundos,
            String rutaCaratula, String letra) {
        this.clave = clave;
        this.titulo = titulo;
        this.genero = genero;
        this.artista = artista;
        this.anio = anio;
        this.album = album;
        this.duracionSegundos = duracionSegundos;
        this.rutaCaratula = rutaCaratula;
        this.letra = letra;
        this.rutaAudio = "";
    }

    public Cancion(String clave, String titulo, String genero, String artista,
            int anio, String album, int duracionSegundos,
            String rutaCaratula, String letra, String rutaAudio) {
        this(clave, titulo, genero, artista, anio, album, duracionSegundos, rutaCaratula, letra);
        this.rutaAudio = rutaAudio == null ? "" : rutaAudio;
    }

    public String getClave() { return clave; }
    public String getTitulo() { return titulo; }
    public String getGenero() { return genero; }
    public String getArtista() { return artista; }
    public int getAnio() { return anio; }
    public String getAlbum() { return album; }
    public int getDuracionSegundos() { return duracionSegundos; }
    public String getRutaCaratula() { return rutaCaratula; }
    public String getLetra() { return letra; }
    public String getRutaAudio() { return rutaAudio == null ? "" : rutaAudio; }

    /** Duracion con formato m:ss, por ejemplo 3:45. */
    public String getDuracionTexto() {
        int minutos = duracionSegundos / 60;
        int segundos = duracionSegundos % 60;
        if (segundos < 10) {
            return minutos + ":0" + segundos;
        }
        return minutos + ":" + segundos;
    }

    /** Indica si la cancion tiene un archivo MP3 asociado (solo como dato). */
    public boolean tieneAudio() {
        return rutaAudio != null && !rutaAudio.isBlank();
    }

    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setGenero(String genero) { this.genero = genero; }
    public void setArtista(String artista) { this.artista = artista; }
    public void setAnio(int anio) { this.anio = anio; }
    public void setAlbum(String album) { this.album = album; }
    public void setDuracionSegundos(int duracionSegundos) {
        this.duracionSegundos = duracionSegundos;
    }
    public void setRutaCaratula(String rutaCaratula) {
        this.rutaCaratula = rutaCaratula;
    }
    public void setLetra(String letra) { this.letra = letra; }
    public void setRutaAudio(String rutaAudio) { this.rutaAudio = rutaAudio == null ? "" : rutaAudio; }

    @Override
    public String toString() {
        return titulo + " - " + artista;
    }
}
