package gui;

import control.AdministradorCanciones;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaLogin extends JFrame {
    private AdministradorCanciones admin;

    public VentanaLogin(AdministradorCanciones admin) {
        this.admin = admin;
        setTitle("Acceso al Reproductor");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(20, 20, 30));

        JLabel lblTitulo = new JLabel("Seleccione su Rol", SwingConstants.CENTER);
        lblTitulo.setBounds(50, 20, 300, 30);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblTitulo);

        JButton btnAdmin = new JButton("Modo Administrador");
        btnAdmin.setBounds(80, 80, 240, 40);
        btnAdmin.setBackground(new Color(110, 65, 220));
        btnAdmin.setForeground(Color.WHITE);
        btnAdmin.setFocusPainted(false);
        add(btnAdmin);

        JButton btnUsuario = new JButton("Modo Usuario (Oyente)");
        btnUsuario.setBounds(80, 140, 240, 40);
        btnUsuario.setBackground(new Color(40, 40, 55));
        btnUsuario.setForeground(Color.WHITE);
        btnUsuario.setFocusPainted(false);
        add(btnUsuario);

        // Evento Administrador (Pide Contraseña)
        btnAdmin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JPasswordField pwdField = new JPasswordField();
                Object[] mensaje = {"Ingrese la contraseña de Administrador:", pwdField};
                int opcion = JOptionPane.showConfirmDialog(null, mensaje, "Seguridad", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                
                if (opcion == JOptionPane.OK_OPTION) {
                    String password = new String(pwdField.getPassword());
                    if (password.equals("admin123")) { // Contraseña por defecto
                        dispose(); // Cierra login
                        VentanaAdministrador ventanaAdmin = new VentanaAdministrador(admin);
                        ventanaAdmin.setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(null, "Contraseña incorrecta.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        btnUsuario.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); // Cierra login
                VentanaUsuario ventanaUsr = new VentanaUsuario(admin);
                ventanaUsr.setVisible(true);
            }
        });
    }
}