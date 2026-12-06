package Control;

import Archivos.CaratulasDemostracion;
import java.io.IOException;

/** 50 canciones ORIGINALES FICTICIAS para probar la aplicacion (no son artistas reales). */
public class CatalogoDemostracion {
    private static final String[] ARTISTAS = {
        "Luz del Norte", "Mar de Cristal", "Horizonte Sur", "Nube Azul", "Ruta Solar",
        "La Estacion", "Eco del Valle", "Mirada Polar", "Viento Claro", "Noche Serena"
    };
    private static final String[] ALBUMES = {
        "Constelaciones", "Rutas de Agua", "Punto de Partida", "A Contraluz", "Movimiento",
        "Estaciones", "Paisajes", "Aurora", "Voces", "Entre Luces"
    };
    private static final String[] GENEROS = {
        "Pop", "Alternativo", "Indie", "Electronica", "Acustico",
        "Rock", "Instrumental", "Ambiental", "Pop", "Indie"
    };
    private static final String[][] TITULOS = {
        {"Caminos nuevos", "Brillos lentos", "Sin fronteras", "Ultimo tren", "Antes de amanecer"},
        {"Marea tranquila", "Islas de papel", "Olas de enero", "La corriente", "Rumbo al mar"},
        {"Lado este", "Kilometros", "Ciudad abierta", "Un paso mas", "Cruzar el puente"},
        {"Cielo naranja", "Rosas del viento", "Luz de domingo", "Sombras suaves", "Tarde infinita"},
        {"Orbita", "Movimiento circular", "Pulso solar", "Tiempo nuevo", "Viaje de regreso"},
        {"Otra estacion", "Pasos en la nieve", "Junio", "Las hojas", "Volver a casa"},
        {"Montanas", "Valle azul", "Rio de estrellas", "Mapa del cielo", "Sendero"},
        {"Amanecer", "Primeras luces", "Noche violeta", "Cerca del sol", "Espejo lunar"},
        {"Entre palabras", "Voces de ayer", "Nuestro lugar", "Quiero recordar", "Nada se pierde"},
        {"Medianoche", "Faros", "Nubes de invierno", "Luces de ciudad", "Hasta pronto"}
    };

    /** Genera las 50 canciones en un arreglo (10 artistas x 5 pistas). */
    public Cancion[] generar() throws IOException {
        Cancion[] canciones = new Cancion[ARTISTAS.length * 5];
        CaratulasDemostracion caratulas = new CaratulasDemostracion();
        int n = 0;
        for (int artista = 0; artista < ARTISTAS.length; artista++) {
            for (int pista = 0; pista < 5; pista++) {
                n++;
                String clave = String.format("DEMO%03d", n);
                String titulo = TITULOS[artista][pista];
                String letra = "[Letra original de demostracion]\n\n"
                        + "Guardo un instante para recordar,\n"
                        + "una luz pequeña me invita a caminar.\n"
                        + "Cuando suena " + titulo + ", vuelvo a comenzar,\n"
                        + "y el mundo gira sin dejar de soñar.\n\n"
                        + "[Final de la demostracion]";
                String ruta = caratulas.crear(clave, ALBUMES[artista], ARTISTAS[artista], n);
                canciones[n - 1] = new Cancion(clave, titulo, GENEROS[artista], ARTISTAS[artista],
                        2016 + artista, ALBUMES[artista], 153 + (n * 7) % 142, ruta, letra);
            }
        }
        return canciones;
    }
}
