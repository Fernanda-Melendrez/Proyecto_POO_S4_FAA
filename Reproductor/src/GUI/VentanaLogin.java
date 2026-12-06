package GUI;

import Control.ServicioAutenticacion;
import Control.Sesion;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Inicio de sesion. La verificacion de usuario y contrasena se hace en Control. */
public class VentanaLogin extends JFrame {
    private final ServicioAutenticacion autenticacion;
    private PanelFondo fondo;
    private JTextField tUsuario;
    private JPasswordField pContrasena;
    private JLabel aviso;
    private BotonRedondeado bAcceder;
    private BotonRedondeado bLimpiar;

    public VentanaLogin() {
        autenticacion = new ServicioAutenticacion();
        setTitle("Reproductor - Inicio de sesión");
        setSize(480, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fondo = new PanelFondo(PanelFondo.FONDO);
        setContentPane(fondo);
        componentes();
        eventos();
        setVisible(true);
    }

    public void componentes() {
        JLabel logo = new JLabel(new Icono("musica", 54, Estilo.ACENTO_CLARO));
        logo.setBounds(0, 34, 466, 60);
        fondo.add(logo);

        JLabel titulo = Estilo.etiqueta("REPRODUCTOR", Estilo.TITULO, Estilo.TEXTO);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setBounds(0, 100, 466, 36);
        fondo.add(titulo);

        JLabel subtitulo = Estilo.etiqueta("Catálogo y administrador de canciones",
                Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
        subtitulo.setHorizontalAlignment(SwingConstants.CENTER);
        subtitulo.setBounds(0, 136, 466, 22);
        fondo.add(subtitulo);

        PanelFondo tarjeta = new PanelFondo(PanelFondo.TARJETA);
        tarjeta.setBounds(38, 180, 390, 300);
        fondo.add(tarjeta);

        JLabel lUsuario = Estilo.etiquetaCampo("Usuario *");
        lUsuario.setIcon(new Icono("usuario", 14, Estilo.ACENTO_CLARO));
        lUsuario.setBounds(28, 22, 200, 22);
        tarjeta.add(lUsuario);
        tUsuario = Estilo.campo();
        tUsuario.setBounds(28, 48, 334, 38);
        tarjeta.add(tUsuario);

        JLabel lContrasena = Estilo.etiquetaCampo("Contraseña *");
        lContrasena.setIcon(new Icono("candado", 14, Estilo.ACENTO_CLARO));
        lContrasena.setBounds(28, 100, 200, 22);
        tarjeta.add(lContrasena);
        pContrasena = Estilo.campoContrasena();
        pContrasena.setBounds(28, 126, 334, 38);
        tarjeta.add(pContrasena);

        bAcceder = Estilo.boton("Acceder", "candado", BotonRedondeado.PRIMARIO);
        bAcceder.setBounds(28, 188, 160, 42);
        tarjeta.add(bAcceder);
        bLimpiar = Estilo.boton("Limpiar", "cerrar", BotonRedondeado.SECUNDARIO);
        bLimpiar.setBounds(202, 188, 160, 42);
        tarjeta.add(bLimpiar);

        aviso = Estilo.etiqueta("* Campos obligatorios", Estilo.PEQUENA, Estilo.TEXTO_SECUNDARIO);
        aviso.setBounds(28, 246, 334, 36);
        tarjeta.add(aviso);

        getRootPane().setDefaultButton(bAcceder);
    }

    private void eventos() {
        bAcceder.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarSesion();
            }
        });
        bLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiar();
            }
        });
    }

    private void iniciarSesion() {
        char[] clave = pContrasena.getPassword();
        try {
            Sesion sesion = autenticacion.iniciarSesion(tUsuario.getText(), clave);
            dispose();
            new VentanaCatalogo(sesion);
        } catch (IllegalArgumentException ex) {
            aviso.setText(ex.getMessage());
            aviso.setForeground(Estilo.ERROR);
            Estilo.advertir(this, "No se pudo iniciar sesión", ex.getMessage());
        } finally {
            // La contrasena no se conserva en memoria ni en el campo.
            for (int i = 0; i < clave.length; i++) {
                clave[i] = '\0';
            }
            pContrasena.setText("");
        }
    }

    private void limpiar() {
        tUsuario.setText("");
        pContrasena.setText("");
        aviso.setText("* Campos obligatorios");
        aviso.setForeground(Estilo.TEXTO_SECUNDARIO);
        tUsuario.requestFocusInWindow();
    }
}
