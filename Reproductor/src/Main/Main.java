package Main;

import GUI.VentanaLogin;
import javax.swing.SwingUtilities;

/** Inicia el programa en el hilo de eventos Swing. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaLogin());
    }
}
