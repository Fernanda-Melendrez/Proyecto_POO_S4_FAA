package GUI;

import Control.Cancion;
import Control.ServicioCatalogo;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Consulta de una cancion: caratula, datos y letra. Permite guardar, ver o
 * imprimir el PDF; la generacion del documento la coordina Control.
 * Disponible para administrador y usuario comun.
 */
public class VentanaDetalleCancion extends JDialog {
    private final ServicioCatalogo servicio;
    private final Cancion cancion;
    private PanelFondo fondo;
    private BotonRedondeado bGuardarPdf, bVerPdf, bImprimir, bCerrar;

    public VentanaDetalleCancion(JFrame padre, ServicioCatalogo servicio, Cancion cancion) {
        super(padre, "Detalle de la canción", true);
        this.servicio = servicio;
        this.cancion = cancion;
        setSize(830, 690);
        setLocationRelativeTo(padre);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        fondo = new PanelFondo(PanelFondo.FONDO);
        setContentPane(fondo);
        componentes();
        eventos();
        setVisible(true);
    }

    private void componentes() {
        Portada portada = new Portada(240);
        portada.setBounds(28, 26, 240, 240);
        portada.mostrar(servicio.rutaCaratula(cancion));
        fondo.add(portada);

        JLabel ficha = Estilo.etiqueta("FICHA DE CANCIÓN", Estilo.PEQUENA, Estilo.ACENTO_CLARO);
        ficha.setBounds(292, 28, 300, 18);
        fondo.add(ficha);
        JLabel titulo = Estilo.etiqueta("<html>" + escapar(cancion.getTitulo()) + "</html>",
                Estilo.TITULO, Estilo.TEXTO);
        titulo.setBounds(292, 46, 500, 64);
        fondo.add(titulo);
        JLabel artista = Estilo.etiqueta(cancion.getArtista(), Estilo.SUBTITULO, Estilo.ACENTO_CLARO);
        artista.setIcon(new Icono("artista", 16, Estilo.ACENTO_CLARO));
        artista.setBounds(292, 112, 500, 24);
        fondo.add(artista);

        // Matriz de datos: cada fila es {etiqueta, valor}.
        String[][] datos = {
            {"Clave", cancion.getClave()},
            {"Álbum", cancion.getAlbum()},
            {"Género", cancion.getGenero()},
            {"Año", String.valueOf(cancion.getAnio())},
            {"Duración", cancion.getDuracionTexto()},
            {"Archivo MP3", cancion.tieneAudio() ? "Asociado (dato opcional)" : "Sin archivo"}
        };
        PanelFondo tarjeta = new PanelFondo(PanelFondo.TARJETA);
        tarjeta.setBounds(292, 146, 498, 120);
        fondo.add(tarjeta);
        for (int i = 0; i < datos.length; i++) {
            int columna = i % 2;
            int fila = i / 2;
            int x = 16 + columna * 244;
            int y = 12 + fila * 34;
            JLabel etiqueta = Estilo.etiqueta(datos[i][0].toUpperCase(), Estilo.PEQUENA, Estilo.TEXTO_SECUNDARIO);
            etiqueta.setBounds(x, y, 90, 30);
            tarjeta.add(etiqueta);
            JLabel valor = Estilo.etiqueta(datos[i][1], Estilo.NEGRITA, Estilo.TEXTO);
            valor.setToolTipText(datos[i][1]);
            valor.setBounds(x + 88, y, 146, 30);
            tarjeta.add(valor);
        }

        JLabel lLetra = Estilo.etiqueta("Letra de la canción", Estilo.SUBTITULO, Estilo.TEXTO);
        lLetra.setIcon(new Icono("musica", 16, Estilo.ACENTO_CLARO));
        lLetra.setBounds(28, 284, 400, 26);
        fondo.add(lLetra);
        JTextArea letra = Estilo.areaTexto();
        letra.setText(cancion.getLetra() == null ? "" : cancion.getLetra());
        letra.setEditable(false);
        letra.setCaretPosition(0);
        JScrollPane scroll = Estilo.desplazable(letra);
        scroll.setBounds(28, 316, 762, 244);
        fondo.add(scroll);

        bGuardarPdf = Estilo.boton("Guardar PDF", "guardar", BotonRedondeado.PRIMARIO);
        bGuardarPdf.setBounds(28, 580, 160, 42);
        fondo.add(bGuardarPdf);
        bVerPdf = Estilo.boton("Ver PDF", "ver", BotonRedondeado.SECUNDARIO);
        bVerPdf.setBounds(200, 580, 140, 42);
        fondo.add(bVerPdf);
        bImprimir = Estilo.boton("Imprimir PDF", "imprimir", BotonRedondeado.SECUNDARIO);
        bImprimir.setBounds(352, 580, 160, 42);
        fondo.add(bImprimir);
        bCerrar = Estilo.boton("Cerrar", "cerrar", BotonRedondeado.SECUNDARIO);
        bCerrar.setBounds(650, 580, 140, 42);
        fondo.add(bCerrar);
    }

    private void eventos() {
        bGuardarPdf.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarPDF();
            }
        });
        bVerPdf.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirPDF(false);
            }
        });
        bImprimir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirPDF(true);
            }
        });
        bCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void guardarPDF() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar la canción como PDF");
        selector.setSelectedFile(servicio.archivoPDFSugerido(cancion));
        selector.setFileFilter(new FileNameExtensionFilter("Documentos PDF", "pdf"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = selector.getSelectedFile();
        if (destino.exists() && !Estilo.confirmar(this, "Confirmar reemplazo",
                "El archivo ya existe. ¿Deseas reemplazarlo?")) {
            return;
        }
        try {
            File creado = servicio.generarPDF(cancion.getClave(), destino);
            Estilo.informar(this, "PDF generado", "PDF guardado en:\n" + creado.getAbsolutePath());
        } catch (IOException ex) {
            Estilo.error(this, "No se pudo generar el PDF", ex.getMessage());
        }
    }

    private void abrirPDF(boolean imprimir) {
        try {
            servicio.abrirPDF(cancion.getClave(), imprimir);
        } catch (IOException ex) {
            Estilo.error(this, "No se pudo abrir el PDF", ex.getMessage());
        }
    }

    /** Evita que caracteres como < o & rompan el texto HTML de la etiqueta. */
    private String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
