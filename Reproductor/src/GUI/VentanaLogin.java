package GUI;

import Control.ServicioAutenticacion;
import Control.Sesion;
import java.awt.Color;
import java.awt.Font;
import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Formulario de acceso hecho completamente por codigo Swing. */
public class VentanaLogin extends JFrame {
    private JTextField tUsuario;
    private JPasswordField pContrasena;
    private JLabel aviso;
    private JButton acceder, limpiar;
    private final ServicioAutenticacion autenticacion = new ServicioAutenticacion();

    public VentanaLogin() {
        setTitle("Reproductor - Inicio de sesion");
        setSize(490, 420);
        setLayout(null);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        componentes();
        setVisible(true);
    }

    public void componentes() {
        getContentPane().setBackground(new Color(28, 30, 37));
        JLabel titulo = new JLabel("REPRODUCTOR");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 27));
        titulo.setForeground(Color.WHITE);
        titulo.setBounds(42, 23, 385, 44);
        add(titulo);

        JLabel subtitulo = new JLabel("Inicia sesion para consultar tu musica");
        subtitulo.setForeground(new Color(193, 205, 225));
        subtitulo.setBounds(42, 70, 400, 24);
        add(subtitulo);

        JLabel lUsuario = new JLabel("Usuario *");
        lUsuario.setForeground(Color.WHITE);
        lUsuario.setBounds(42, 111, 130, 25);
        add(lUsuario);
        tUsuario = new JTextField();
        tUsuario.setBounds(42, 140, 390, 33);
        add(tUsuario);

        JLabel lContrasena = new JLabel("Contrasena *");
        lContrasena.setForeground(Color.WHITE);
        lContrasena.setBounds(42, 184, 130, 25);
        add(lContrasena);
        pContrasena = new JPasswordField();
        pContrasena.setBounds(42, 214, 390, 33);
        pContrasena.addActionListener(e -> iniciarSesion());
        add(pContrasena);

        acceder = new JButton("Acceder");
        acceder.setBounds(42, 269, 187, 38);
        acceder.addActionListener(e -> iniciarSesion());
        add(acceder);

        limpiar = new JButton("Limpiar");
        limpiar.setBounds(245, 269, 187, 38);
        limpiar.addActionListener(e -> limpiar());
        add(limpiar);

        aviso = new JLabel("* Campos obligatorios.");
        aviso.setFont(new Font("SansSerif", Font.PLAIN, 11));
        aviso.setForeground(new Color(202, 208, 219));
        aviso.setBounds(42, 334, 410, 22);
        add(aviso);
    }

    private void iniciarSesion() {
        char[] clave = pContrasena.getPassword();
        try {
            Sesion sesion = autenticacion.iniciarSesion(tUsuario.getText(), clave);
            new VentanaCatalogo(sesion);
            dispose();
        } catch (IllegalArgumentException ex) {
            aviso.setText(ex.getMessage());
            aviso.setForeground(new Color(255, 145, 145));
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo iniciar sesion", JOptionPane.WARNING_MESSAGE);
        } finally {
            Arrays.fill(clave, '\0');
            pContrasena.setText("");
        }
    }

    private void limpiar() {
        tUsuario.setText("");
        pContrasena.setText("");
        aviso.setText("* Campos obligatorios");
        aviso.setForeground(new Color(202, 208, 219));
        tUsuario.requestFocusInWindow();
    }
}
