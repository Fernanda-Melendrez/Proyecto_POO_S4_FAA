package control;

import modelo.Cancion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class AdministradorCanciones {
    private ArrayList<Cancion> listaCanciones;

    public AdministradorCanciones() {
        this.listaCanciones = new ArrayList<>();
    }

    public boolean agregarCancion(Cancion nuevaCancion) {
        for (Cancion c : listaCanciones) {
            if (c.getClave().equalsIgnoreCase(nuevaCancion.getClave())) {
                return false; 
            }
        }
        listaCanciones.add(nuevaCancion);
        ordenarAlfabeticamente();
        return true;
    }

    public Cancion consultarCancion(String clave) {
        for (Cancion c : listaCanciones) {
            if (c.getClave().equalsIgnoreCase(clave)) {
                return c;
            }
        }
        return null; 
    }

    public boolean modificarCancion(String clave, String nuevoTitulo, String nuevoGenero, String nuevoArtista, int nuevoAnio, String nuevoAlbum, String nuevaDuracion, String nuevaRutaCaratula, String nuevaRutaPdf) {
        Cancion c = consultarCancion(clave);
        if (c != null) {
            c.setTitulo(nuevoTitulo);
            c.setGenero(nuevoGenero);
            c.setArtista(nuevoArtista);
            c.setAnio(nuevoAnio);
            c.setAlbum(nuevoAlbum);
            c.setDuracion(nuevaDuracion);
            c.setRutaImagenCaratula(nuevaRutaCaratula);
            c.setRutaPdfLetra(nuevaRutaPdf);
            ordenarAlfabeticamente();
            return true;
        }
        return false;
    }

    public boolean eliminarCancion(String clave) {
        Cancion c = consultarCancion(clave);
        if (c != null) {
            listaCanciones.remove(c);
            return true;
        }
        return false;
    }

    private void ordenarAlfabeticamente() {
        Collections.sort(listaCanciones, new Comparator<Cancion>() {
            @Override
            public int compare(Cancion c1, Cancion c2) {
                return c1.getTitulo().compareToIgnoreCase(c2.getTitulo());
            }
        });
    }

    public ArrayList<Cancion> getListaCanciones() {
        return listaCanciones;
    }
}

