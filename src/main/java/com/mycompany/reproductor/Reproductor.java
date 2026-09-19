package com.mycompany.reproductor;

import control.AdministradorCanciones;
import gui.VentanaLogin;

public class Reproductor {
    public static void main(String[] args) {
      
        AdministradorCanciones admin = new AdministradorCanciones();
        
        gui.VentanaLogin login = new gui.VentanaLogin(admin);
        login.setVisible(true);
    }
}