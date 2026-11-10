package GUI;

import Control.Cancion;
import Control.ReproductorMp3;
import Archivos.GeneradorPDF;
import java.awt.Desktop;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Consulta de informacion, portada y letra. Permite guardar/ver/imprimir un PDF. */
public class VentanaDetalleCancion extends JDialog {
    private ReproductorMp3 reproductor;
    private JLabel audioEstado;
    public VentanaDetalleCancion(JFrame padre, Cancion cancion) {
        super(padre, "Detalle de cancion", true);
        setSize(790, 665);
        setLayout(null);
        setLocationRelativeTo(padre);
        setResizable(false);
        getContentPane().setBackground(new Color(28, 30, 37));
        componentes(cancion);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) {
                reproductor.detener();
            }
        });
        setVisible(true);
    }

    private void componentes(Cancion c) {
        etiqueta(c.getTitulo(), 28, 16, 725, 38, 23, true);
        etiqueta(c.getArtista() + "  |  " + c.getAlbum(), 28, 58, 710, 26, 15, false);
        etiqueta("Clave: " + c.getClave() + "   Genero: " + c.getGenero(), 28, 94, 720, 24, 13, false);
        etiqueta("Año: " + c.getAnio() + "   Duracion: " + String.format("%d:%02d", c.getDuracionSegundos()/60, c.getDuracionSegundos()%60),
                28, 120, 720, 24, 13, false);

        JLabel portada = new JLabel("Sin caratula", JLabel.CENTER);
        portada.setForeground(Color.WHITE);
        portada.setOpaque(true);
        portada.setBackground(new Color(58, 61, 71));
        portada.setBounds(28, 165, 255, 255);
        if (c.getRutaCaratula() != null) {
            File archivo = new File(c.getRutaCaratula());
            if (archivo.isFile()) {
                ImageIcon imagen = new ImageIcon(archivo.getAbsolutePath());
                if (imagen.getIconWidth() > 0) {
                    Image escala = imagen.getImage().getScaledInstance(255, 255, Image.SCALE_SMOOTH);
                    portada.setIcon(new ImageIcon(escala));
                    portada.setText("");
                }
            }
        }
        add(portada);

        etiqueta("Letra de la cancion", 309, 155, 435, 30, 16, true);
        JTextArea letra = new JTextArea(c.getLetra() == null ? "" : c.getLetra());
        letra.setEditable(false);
        letra.setLineWrap(true);
        letra.setWrapStyleWord(true);
        letra.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(letra);
        scroll.setBounds(309, 191, 435, 260);
        add(scroll);
        JButton guardarPdf = new JButton("Guardar PDF");
        guardarPdf.setBounds(28, 478, 155, 36);
        guardarPdf.addActionListener(e -> guardarPDF(c));
        add(guardarPdf);
        JButton verPdf = new JButton("Ver PDF");
        verPdf.setBounds(195, 478, 130, 36);
        verPdf.addActionListener(e -> abrirPDF(c, false));
        add(verPdf);
        JButton imprimir = new JButton("Imprimir PDF");
        imprimir.setBounds(337, 478, 150, 36);
        imprimir.addActionListener(e -> abrirPDF(c, true));
        add(imprimir);
        JButton cerrar = new JButton("Cerrar");
        cerrar.setBounds(612, 480, 132, 36);
        cerrar.addActionListener(e -> dispose());
        add(cerrar);

        audioEstado = new JLabel(c.getRutaAudio().isBlank()
                ? "Audio no disponible para esta cancion."
                : "MP3 disponible. Pulsa Reproducir.");
        audioEstado.setForeground(new Color(191, 210, 219));
        audioEstado.setBounds(29, 574, 720, 25);
        add(audioEstado);
        reproductor = new ReproductorMp3(m -> audioEstado.setText(m));
        JButton reproducir = new JButton("Reproducir MP3");
        reproducir.setBounds(28, 528, 172, 34);
        reproducir.addActionListener(e -> reproductor.reproducir(c));
        JButton pausar = new JButton("Pausar / seguir");
        pausar.setBounds(212, 528, 158, 34);
        pausar.addActionListener(e -> reproductor.alternarPausa());
        JButton detener = new JButton("Detener");
        detener.setBounds(381, 528, 128, 34);
        detener.addActionListener(e -> {
            reproductor.detener();
            audioEstado.setText("Reproduccion detenida.");
        });
        add(reproducir);
        add(pausar);
        add(detener);
    }

    private void guardarPDF(Cancion cancion) {
        GeneradorPDF generador = new GeneradorPDF();
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar letra como PDF");
        selector.setSelectedFile(generador.archivoPredeterminado(cancion));
        selector.setFileFilter(new FileNameExtensionFilter("Documentos PDF", "pdf"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".pdf")) destino = new File(destino + ".pdf");
        if (destino.exists() && JOptionPane.showConfirmDialog(this,
                "El archivo ya existe. ¿Deseas reemplazarlo?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            generador.generar(cancion, destino);
            JOptionPane.showMessageDialog(this, "PDF guardado en:\n" + destino.getAbsolutePath());
        } catch (IOException ex) { mostrarErrorPDF(ex); }
    }

    private void abrirPDF(Cancion cancion, boolean imprimir) {
        try {
            if (!Desktop.isDesktopSupported()) {
                throw new IOException("El equipo no permite abrir o imprimir PDF automaticamente.");
            }
            GeneradorPDF generador = new GeneradorPDF();
            File destino = generador.archivoPredeterminado(cancion);
            File creado = generador.generar(cancion, destino);
            Desktop escritorio = Desktop.getDesktop();
            Desktop.Action accion = imprimir ? Desktop.Action.PRINT : Desktop.Action.OPEN;
            if (!escritorio.isSupported(accion)) {
                throw new IOException("No hay una aplicacion compatible con esta accion. Usa Guardar PDF.");
            }
            if (imprimir) escritorio.print(creado);
            else escritorio.open(creado);
        } catch (IOException | RuntimeException ex) {
            mostrarErrorPDF(ex);
        }
    }

    private void mostrarErrorPDF(Exception error) {
        JOptionPane.showMessageDialog(this, error.getMessage(),
                "No se pudo procesar el PDF", JOptionPane.ERROR_MESSAGE);
    }

    private void etiqueta(String texto, int x, int y, int ancho, int alto, int tam, boolean negrita) {
        JLabel label = new JLabel(texto);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, tam));
        label.setBounds(x, y, ancho, alto);
        add(label);
    }
}
