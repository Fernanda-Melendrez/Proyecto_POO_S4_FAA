package gui;

import control.AdministradorCanciones;
import modelo.Cancion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaUsuario extends JFrame {
    private AdministradorCanciones admin;

    public VentanaUsuario(AdministradorCanciones admin) {
        this.admin = admin;
        setTitle("Meloré - Reproductor (Modo Usuario)");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        Color fondoOscuro = new Color(18, 18, 24);
        Color panelLateral = new Color(24, 24, 32);
        Color textoClaro = new Color(220, 220, 230);

        getContentPane().setBackground(fondoOscuro);

        JPanel menu = new JPanel();
        menu.setBounds(0, 0, 220, 650);
        menu.setBackground(panelLateral);
        menu.setLayout(null);
        add(menu);

        JLabel logo = new JLabel("♫ meloré");
        logo.setBounds(20, 20, 150, 30);
        logo.setForeground(new Color(140, 100, 255));
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        menu.add(logo);

        String[] opcionesMenu = {"Inicio", "Explorar", "Biblioteca", "Favoritos", "Playlists", "Recientes"};
        int yInicio = 80;
        for (String op : opcionesMenu) {
            JLabel lblOp = new JLabel("  " + op);
            lblOp.setBounds(15, yInicio, 190, 30);
            lblOp.setForeground(textoClaro);
            lblOp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            menu.add(lblOp);
            yInicio += 40;
        }

        JPanel panelCentral = new JPanel();
        panelCentral.setBounds(240, 20, 720, 580);
        panelCentral.setBackground(fondoOscuro);
        panelCentral.setLayout(null);
        add(panelCentral);

        JLabel lblBiblioteca = new JLabel("Biblioteca de Canciones Disponibles");
        lblBiblioteca.setBounds(20, 20, 400, 25);
        lblBiblioteca.setForeground(Color.WHITE);
        lblBiblioteca.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelCentral.add(lblBiblioteca);

        String[] columnas = {"Título", "Artista", "Álbum", "Género", "Año", "Duración"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        JTable tabla = new JTable(modelo);
        
        tabla.setBackground(new Color(30, 30, 42));
        tabla.setForeground(Color.WHITE);
        tabla.setSelectionBackground(new Color(110, 65, 220));
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setRowHeight(25);
        
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(20, 60, 680, 480);
        scroll.getViewport().setBackground(new Color(30, 30, 42));
        panelCentral.add(scroll);

        for (Cancion c : admin.getListaCanciones()) {
            modelo.addRow(new Object[]{
                c.getTitulo(),
                c.getArtista(),
                c.getAlbum(),
                c.getGenero(),
                c.getAnio(),
                c.getDuracion()
            });
        }
    }
}