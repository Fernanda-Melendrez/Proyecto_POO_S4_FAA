package Control;

import Archivos.GestorAudios;
import Archivos.GestorCaratulas;
import java.io.IOException;
import java.time.Year;

/**
 * Reglas de validacion de una cancion. Es el UNICO lugar donde se definen.
 * La interfaz solo pregunta aqui si un dato es correcto y muestra el mensaje.
 */
public class ValidadorCanciones {
    /** Nombres internos de los campos, en el orden del formulario. */
    public static final String[] CAMPOS = {"Clave", "Titulo", "Genero", "Artista", "Anio",
        "Album", "Duracion", "Caratula", "Letra", "Audio"};
    /** Nombres para mostrar al usuario (mismo orden que CAMPOS). */
    public static final String[] ETIQUETAS = {"Clave", "Título", "Género", "Artista", "Año",
        "Álbum", "Duración", "Carátula", "Letra", "Audio MP3"};
    /** Longitud maxima de cada campo (mismo orden que CAMPOS). */
    private static final int[] MAXIMOS = {20, 120, 60, 120, 4, 120, 6, 500, 25000, 500};

    public static final int ANIO_MINIMO = 1877;
    private static final int DURACION_MAXIMA = 36000;

    private final GestorCaratulas gestorCaratulas;
    private final GestorAudios gestorAudios;

    public ValidadorCanciones() {
        gestorCaratulas = new GestorCaratulas();
        gestorAudios = new GestorAudios();
    }

    /** Posicion de un campo dentro de CAMPOS, o -1 si no existe. */
    public static int posicionCampo(String nombre) {
        for (int i = 0; i < CAMPOS.length; i++) {
            if (CAMPOS[i].equals(nombre)) {
                return i;
            }
        }
        return -1;
    }

    public static int anioMaximo() {
        return Year.now().getValue() + 1;
    }

    /**
     * Valida un campo. Devuelve null si el dato es correcto o un mensaje corto
     * que explica el error.
     */
    public String validarCampo(String nombre, String valor) {
        int posicion = posicionCampo(nombre);
        if (posicion < 0) {
            return "Campo desconocido";
        }
        String dato = valor == null ? "" : valor.trim();
        if (dato.isEmpty()) {
            if (nombre.equals("Audio")) {
                return null;            // El audio es opcional.
            }
            return "Campo obligatorio";
        }
        if (dato.length() > MAXIMOS[posicion]) {
            return "Máximo " + MAXIMOS[posicion] + " caracteres";
        }
        if (!nombre.equals("Letra") && contieneSaltoDeLinea(dato)) {
            return "No se permiten saltos de línea";
        }

        String error = null;
        switch (nombre) {
            case "Clave":
                if (!dato.matches("[A-Za-z0-9_-]+")) {
                    error = "Solo letras, números, guion (-) y guion bajo (_)";
                }
                break;
            case "Titulo":
            case "Album":
                if (!contieneLetraONumero(dato)) {
                    error = "Debe contener letras o números";
                }
                break;
            case "Genero":
                if (!dato.matches("[\\p{L} &/.'-]+")) {
                    error = "Solo letras, espacios y - & / . '";
                } else if (!contieneLetra(dato)) {
                    error = "Debe contener letras";
                }
                break;
            case "Artista":
                if (!contieneLetra(dato)) {
                    error = "Debe contener letras";
                }
                break;
            case "Anio":
                error = validarAnio(dato);
                break;
            case "Duracion":
                error = validarDuracion(dato);
                break;
            case "Caratula":
                try {
                    gestorCaratulas.validarRuta(dato);
                } catch (IOException ex) {
                    error = ex.getMessage();
                }
                break;
            case "Audio":
                try {
                    gestorAudios.validarRuta(dato);
                } catch (IOException ex) {
                    error = ex.getMessage();
                }
                break;
            default:
                break;
        }
        return error;
    }

    /**
     * Revisa todos los campos. Devuelve un arreglo con un mensaje por campo
     * (null en las posiciones correctas), en el mismo orden que CAMPOS.
     */
    public String[] validarTodos(DatosCancion datos) {
        String[] errores = new String[CAMPOS.length];
        String[] valores = datos.comoArreglo();
        for (int i = 0; i < CAMPOS.length; i++) {
            errores[i] = validarCampo(CAMPOS[i], valores[i]);
        }
        return errores;
    }

    /**
     * Indica si un texto que el usuario esta escribiendo puede llegar a ser valido.
     * Se usa para bloquear caracteres incorrectos en Clave, Anio y Duracion.
     */
    public boolean esEscrituraPermitida(String nombre, String textoCompleto) {
        String texto = textoCompleto == null ? "" : textoCompleto;
        boolean permitido = true;
        switch (nombre) {
            case "Clave":
                permitido = texto.matches("[A-Za-z0-9_-]{0,20}");
                break;
            case "Anio":
                permitido = texto.matches("[0-9]{0,4}");
                break;
            case "Duracion":
                permitido = texto.matches("[0-9]{0,3}(:([0-5][0-9]?)?)?");
                break;
            default:
                break;
        }
        return permitido;
    }

    /** Valida y convierte los textos del formulario en un objeto Cancion. */
    public Cancion convertir(DatosCancion datos) {
        if (datos == null) {
            throw new IllegalArgumentException("No se recibieron datos de la canción.");
        }
        String[] errores = validarTodos(datos);
        for (int i = 0; i < errores.length; i++) {
            if (errores[i] != null) {
                throw new IllegalArgumentException("Campo " + ETIQUETAS[i] + ": " + errores[i] + ".");
            }
        }
        int anio;
        int segundos;
        try {
            anio = Integer.parseInt(datos.getAnio().trim());
            segundos = convertirDuracion(datos.getDuracion());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Año o duración con números no válidos.");
        }
        return new Cancion(datos.getClave().trim(),
                limpiarEspacios(datos.getTitulo()),
                limpiarEspacios(datos.getGenero()),
                limpiarEspacios(datos.getArtista()),
                anio,
                limpiarEspacios(datos.getAlbum()),
                segundos,
                datos.getRutaCaratula().trim(),
                datos.getLetra().trim(),
                datos.getRutaAudio().trim());
    }

    /** Convierte "m:ss" a segundos. Lanza NumberFormatException si no es numero. */
    public int convertirDuracion(String texto) {
        String[] partes = texto.trim().split(":");
        if (partes.length != 2) {
            throw new NumberFormatException("Formato de duración incorrecto");
        }
        int minutos = Integer.parseInt(partes[0]);
        int segundos = Integer.parseInt(partes[1]);
        return minutos * 60 + segundos;
    }

    /** Quita espacios al inicio y al final, y deja un solo espacio entre palabras. */
    public String limpiarEspacios(String texto) {
        if (texto == null) {
            return "";
        }
        String limpio = texto.trim();
        while (limpio.contains("  ")) {
            limpio = limpio.replace("  ", " ");
        }
        return limpio;
    }

    private String validarAnio(String dato) {
        if (!dato.matches("[0-9]{4}")) {
            return "Escribe el año con 4 dígitos";
        }
        try {
            int anio = Integer.parseInt(dato);
            if (anio < ANIO_MINIMO || anio > anioMaximo()) {
                return "Año entre " + ANIO_MINIMO + " y " + anioMaximo();
            }
        } catch (NumberFormatException ex) {
            return "El año debe ser numérico";
        }
        return null;
    }

    private String validarDuracion(String dato) {
        if (!dato.matches("[0-9]{1,3}:[0-5][0-9]")) {
            return "Formato m:ss (ejemplo 3:45)";
        }
        try {
            int segundos = convertirDuracion(dato);
            if (segundos <= 0 || segundos > DURACION_MAXIMA) {
                return "Duración de 0:01 a 600:00";
            }
        } catch (NumberFormatException ex) {
            return "La duración debe ser numérica";
        }
        return null;
    }

    private boolean contieneLetra(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isLetter(texto.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean contieneLetraONumero(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isLetterOrDigit(texto.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean contieneSaltoDeLinea(String texto) {
        return texto.indexOf('\n') >= 0 || texto.indexOf('\r') >= 0;
    }
}
