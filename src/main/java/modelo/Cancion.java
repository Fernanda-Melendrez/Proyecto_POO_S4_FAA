package modelo;

public class Cancion {
    private String clave;
    private String titulo;
    private String genero;
    private String artista;
    private int anio;
    private String album;
    private String duracion;
    private String rutaImagenCaratula;
    private String rutaPdfLetra;

    public Cancion(String clave, String titulo, String genero, String artista, int anio, String album, String duracion, String rutaImagenCaratula, String rutaPdfLetra) {
        this.clave = clave;
        this.titulo = titulo;
        this.genero = genero;
        this.artista = artista;
        this.anio = anio;
        this.album = album;
        this.duracion = duracion;
        this.rutaImagenCaratula = rutaImagenCaratula;
        this.rutaPdfLetra = rutaPdfLetra;
    }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getArtista() { return artista; }
    public void setArtista(String artista) { this.artista = artista; }

    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }

    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    public String getDuracion() { return duracion; }
    public void setDuracion(String duracion) { this.duracion = duracion; }

    public String getRutaImagenCaratula() { return rutaImagenCaratula; }
    public void setRutaImagenCaratula(String rutaImagenCaratula) { this.rutaImagenCaratula = rutaImagenCaratula; }

    public String getRutaPdfLetra() { return rutaPdfLetra; }
    public void setRutaPdfLetra(String rutaPdfLetra) { this.rutaPdfLetra = rutaPdfLetra; }
}