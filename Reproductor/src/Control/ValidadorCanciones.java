package Control;

import Archivos.GestorCaratulas;
import Archivos.GestorAudios;
import java.io.IOException;
import java.time.Year;

/** Reglas comunes para validacion en vivo y al guardar o modificar. */
public class ValidadorCanciones {
    private final GestorCaratulas gestorCaratulas = new GestorCaratulas();
    private final GestorAudios gestorAudios = new GestorAudios();

    /** Devuelve null cuando el dato es valido; si no, un mensaje corto. */
    public String validarCampo(String nombre, String valor) {
        String dato = valor == null ? "" : valor.trim();
        if ("Audio".equals(nombre) && dato.isEmpty()) return null;
        if (dato.isEmpty()) return "Obligatorio";
        int maximo = switch (nombre) {
            case "Clave" -> 20;
            case "Genero" -> 60;
            case "Caratula", "Audio" -> 500;
            case "Letra" -> 25000;
            case "Anio" -> 4;
            case "Duracion" -> 8;
            default -> 120;
        };
        if (dato.length() > maximo) return "Maximo " + maximo + " caracteres";
        switch (nombre) {
            case "Clave":
                if (!dato.matches("[A-Za-z0-9_-]+"))
                    return "Solo letras, numeros, - y _";
                break;
            case "Genero":
            case "Artista":
                if (!dato.matches("(?s).*\\p{L}.*"))
                    return "Debe incluir letras";
                break;
            case "Anio":
                if (!dato.matches("\\d{4}")) return "Escribe 4 digitos";
                int anio = Integer.parseInt(dato);
                if (anio < 1877 || anio > Year.now().getValue() + 1)
                    return "Año entre 1877 y " + (Year.now().getValue() + 1);
                break;
            case "Duracion":
                if (!dato.matches("\\d{1,3}:[0-5]\\d"))
                    return "Formato m:ss (ej. 3:45)";
                String[] partes = dato.split(":");
                int segundos = Integer.parseInt(partes[0]) * 60 + Integer.parseInt(partes[1]);
                if (segundos <= 0 || segundos > 36000)
                    return "Duracion: 1 segundo a 10 horas";
                break;
            case "Caratula":
                try {
                    gestorCaratulas.validarRuta(dato);
                } catch (IOException | RuntimeException ex) {
                    return ex.getMessage() == null ? "Imagen no valida" : ex.getMessage();
                }
                break;
            case "Audio":
                try {
                    gestorAudios.validarRuta(dato);
                } catch (IOException | RuntimeException ex) {
                    return ex.getMessage() == null ? "Audio MP3 no valido" : ex.getMessage();
                }
                break;
            default:
                break;
        }
        return null;
    }

    public Cancion convertir(DatosCancion datos) {
        if (datos == null)
            throw new IllegalArgumentException("No se recibieron datos de la cancion.");
        String[] nombres = {"Clave", "Titulo", "Genero", "Artista", "Anio", "Album", "Duracion", "Caratula", "Letra"};
        String[] valores = {datos.clave, datos.titulo, datos.genero, datos.artista, datos.anio, datos.album, datos.duracion, datos.rutaCaratula, datos.letra};
        for (int i = 0; i < nombres.length; i++) {
            String error = validarCampo(nombres[i], valores[i]);
            if (error != null)
                throw new IllegalArgumentException("Campo " + nombres[i] + ": " + error + ".");
        }
        String errorAudio = validarCampo("Audio", datos.rutaAudio);
        if (errorAudio != null) throw new IllegalArgumentException("Campo Audio MP3: " + errorAudio);
        String[] duracion = datos.duracion.trim().split(":");
        int segundos = Integer.parseInt(duracion[0]) * 60 + Integer.parseInt(duracion[1]);
        return new Cancion(datos.clave.trim(), datos.titulo.trim(), datos.genero.trim(),
                datos.artista.trim(), Integer.parseInt(datos.anio.trim()), datos.album.trim(),
                segundos, datos.rutaCaratula.trim(), datos.letra.trim(),
                datos.rutaAudio == null ? "" : datos.rutaAudio.trim());
    }
}
