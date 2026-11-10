package GUI;

import Control.Cancion;
import Control.DatosCancion;
import Control.ServicioCatalogo;
import Control.ValidadorCanciones;
import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.BorderFactory;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

/** CRUD de canciones con validacion en vivo, creado completamente por codigo Swing. */
public class VentanaAdministrarCanciones extends JFrame {
    private static final Color COLOR_ERROR = new Color(255, 143, 143);
    private static final Color COLOR_NORMAL = new Color(201, 204, 213);
    private final ServicioCatalogo servicio;
    private final Runnable alActualizarCatalogo;
    private final ValidadorCanciones validador = new ValidadorCanciones();
    private final Map<JTextComponent, String> nombres = new LinkedHashMap<>();
    private final Map<JTextComponent, JLabel> avisos = new HashMap<>();
    private final Map<JTextComponent, JComponent> bordes = new HashMap<>();
    private final Map<JTextComponent, Border> bordesOriginales = new HashMap<>();
    private final Set<JTextComponent> tocados = new HashSet<>();
    private boolean actualizando = false;
    private boolean intentoGuardar = false;

    private JTextField tClave, tTitulo, tGenero, tArtista, tAnio, tAlbum, tDuracion, tCaratula, tAudio;
    private JTextArea tLetra;
    private JScrollPane areaLetra;
    private JPanel panelFormulario;
    private JLabel vistaPortada, estado, contadorCanciones;
    private JButton bElegirImagen, bElegirAudio, bQuitarAudio, bNuevo, bBuscar, bGuardar, bModificar, bEliminar, bPdf;
    private JTable tabla;
    private DefaultTableModel modelo;

    public VentanaAdministrarCanciones(ServicioCatalogo servicio, Runnable alActualizarCatalogo) {
        if (servicio == null || !servicio.esAdministrador()) {
            throw new SecurityException("Solo el administrador puede acceder a esta ventana.");
        }
        this.servicio = servicio;
        this.alActualizarCatalogo = alActualizarCatalogo;
        setTitle("Reproductor - Administracion de canciones");
        // Panel desplazable: en Windows con escala 125 % o 150 % no se cortan
        // los controles ni la tabla. Conserva el posicionamiento con setBounds().
        panelFormulario = new JPanel(null);
        panelFormulario.setPreferredSize(new Dimension(1020, 845));
        panelFormulario.setBackground(new Color(28, 30, 37));
        JScrollPane desplazamiento = new JScrollPane(panelFormulario);
        desplazamiento.setBorder(null);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(18);
        setContentPane(desplazamiento);
        int altoDisponible = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds().height;
        setSize(1070, Math.min(855, Math.max(650, altoDisponible - 45)));
        setMinimumSize(new Dimension(800, 570));
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        componentes();
        configurarValidaciones();
        llenarTabla();
        setVisible(true);
    }

    private JLabel etiqueta(String texto, int x, int y, int ancho) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setBounds(x, y, ancho, 24);
        etiqueta.setForeground(new Color(232, 234, 242));
        panelFormulario.add(etiqueta);
        return etiqueta;
    }

    private JTextField campo(int x, int y, int ancho) {
        JTextField campo = new JTextField();
        campo.setBounds(x, y, ancho, 29);
        panelFormulario.add(campo);
        return campo;
    }

    public void componentes() {
        panelFormulario.setBackground(new Color(28, 30, 37));
        JLabel titulo = new JLabel("ADMINISTRACION DE CANCIONES");
        titulo.setBounds(25, 14, 630, 37);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 23));
        panelFormulario.add(titulo);

        etiqueta("Clave *:", 25, 70, 95);
        tClave = campo(125, 70, 175);
        etiqueta("Titulo *:", 335, 70, 90);
        tTitulo = campo(420, 70, 235);
        etiqueta("Genero *:", 25, 116, 100);
        tGenero = campo(125, 116, 175);
        etiqueta("Artista *:", 335, 116, 90);
        tArtista = campo(420, 116, 235);
        etiqueta("Año *:", 25, 162, 95);
        tAnio = campo(125, 162, 175);
        etiqueta("Album *:", 335, 162, 90);
        tAlbum = campo(420, 162, 235);
        etiqueta("Duracion *:", 25, 208, 100);
        tDuracion = campo(125, 208, 175);
        etiqueta("Formato m:ss (ej. 3:45)", 335, 209, 260);

        etiqueta("Caratula JPG/PNG *:", 25, 257, 220);
        tCaratula = campo(25, 286, 475);
        tCaratula.setEditable(false);
        bElegirImagen = new JButton("Elegir imagen");
        bElegirImagen.setBounds(510, 286, 145, 30);
        bElegirImagen.addActionListener(e -> seleccionarCaratula());
        panelFormulario.add(bElegirImagen);

        etiqueta("Archivo MP3 (opcional):", 25, 340, 310);
        // Los tres controles terminan antes del panel de caratula (x=710).
        // Antes el boton Quitar MP3 se encimaba con los avisos de la derecha.
        tAudio = campo(25, 367, 350);
        tAudio.setEditable(false);
        bElegirAudio = new JButton("Elegir MP3");
        bElegirAudio.setBounds(385, 367, 125, 29);
        bElegirAudio.addActionListener(e -> seleccionarAudio());
        panelFormulario.add(bElegirAudio);
        bQuitarAudio = new JButton("Quitar MP3");
        bQuitarAudio.setBounds(520, 367, 135, 29);
        bQuitarAudio.addActionListener(e -> {
            tAudio.setText("");
            tocados.add(tAudio);
            revisarCampo(tAudio, true);
        });
        panelFormulario.add(bQuitarAudio);

        etiqueta("Letra de la cancion * (se exporta a PDF):", 25, 413, 630);
        tLetra = new JTextArea();
        tLetra.setLineWrap(true);
        tLetra.setWrapStyleWord(true);
        areaLetra = new JScrollPane(tLetra);
        areaLetra.setBounds(25, 444, 630, 108);
        panelFormulario.add(areaLetra);

        vistaPortada = new JLabel("Sin caratula", JLabel.CENTER);
        vistaPortada.setOpaque(true);
        vistaPortada.setBackground(new Color(56, 60, 72));
        vistaPortada.setForeground(Color.WHITE);
        vistaPortada.setBounds(710, 70, 270, 270);
        panelFormulario.add(vistaPortada);
        etiqueta("* Campos obligatorios", 710, 355, 280);
        etiqueta("Año: solo 4 digitos", 710, 382, 270);
        etiqueta("Duracion: numeros y ':'", 710, 409, 280);

        bPdf = new JButton("PDF de la cancion seleccionada");
        bPdf.setBounds(710, 445, 270, 32);
        bPdf.addActionListener(e -> generarPDFSeleccionado());
        panelFormulario.add(bPdf);

        contadorCanciones = etiqueta("Canciones registradas: 0", 710, 493, 280);
        contadorCanciones.setFont(new Font("SansSerif", Font.BOLD, 13));
        etiqueta("El MP3 NO es obligatorio.", 710, 526, 270);

        bNuevo = new JButton("Nuevo");
        bNuevo.setBounds(25, 574, 125, 35);
        bNuevo.addActionListener(e -> limpiar());
        bBuscar = new JButton("Buscar");
        bBuscar.setBounds(160, 574, 125, 35);
        bBuscar.addActionListener(e -> buscar());
        bGuardar = new JButton("Guardar");
        bGuardar.setBounds(295, 574, 125, 35);
        bGuardar.addActionListener(e -> guardar());
        bModificar = new JButton("Modificar");
        bModificar.setBounds(430, 574, 125, 35);
        bModificar.addActionListener(e -> modificar());
        bEliminar = new JButton("Eliminar");
        bEliminar.setBounds(565, 574, 125, 35);
        bEliminar.addActionListener(e -> eliminar());
        panelFormulario.add(bNuevo);
        panelFormulario.add(bBuscar);
        panelFormulario.add(bGuardar);
        panelFormulario.add(bModificar);
        panelFormulario.add(bEliminar);

        estado = new JLabel("Los campos con * son obligatorios; los errores aparecen mientras escribes.");
        estado.setBounds(25, 616, 980, 24);
        estado.setForeground(COLOR_NORMAL);
        panelFormulario.add(estado);

        String[] columnas = {"Clave", "Titulo", "Artista", "Genero", "Año", "Album", "Duracion"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int col) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(25);
        tabla.setAutoCreateRowSorter(true);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0 && !actualizando) {
                int filaModelo = tabla.convertRowIndexToModel(tabla.getSelectedRow());
                String clave = modelo.getValueAt(filaModelo, 0).toString();
                Cancion cancion = servicio.buscar(clave);
                if (cancion != null) mostrarDatos(cancion);
            }
        });
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(25, 655, 980, 175);
        panelFormulario.add(scroll);

        // El borde de la letra se registra al final de configurarValidaciones().
    }

    private void registrarCampo(JTextComponent entrada, String nombre, int x, int y, int ancho, JComponent borde) {
        nombres.put(entrada, nombre);
        JLabel aviso = new JLabel(" ");
        aviso.setFont(new Font("SansSerif", Font.PLAIN, 11));
        aviso.setForeground(COLOR_ERROR);
        aviso.setBounds(x, y, ancho, 16);
        panelFormulario.add(aviso);
        avisos.put(entrada, aviso);
        bordes.put(entrada, borde);
        bordesOriginales.put(entrada, borde.getBorder());
        entrada.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { cambio(); }
            @Override public void removeUpdate(DocumentEvent e) { cambio(); }
            @Override public void changedUpdate(DocumentEvent e) { cambio(); }
            private void cambio() {
                if (actualizando) return;
                tocados.add(entrada);
                // La validacion modifica etiquetas y bordes, no el documento que se esta editando.
                SwingUtilities.invokeLater(() -> {
                    if (!actualizando) {
                        revisarCampo(entrada, false);
                        actualizarEstado();
                    }
                });
            }
        });
        entrada.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                if (!actualizando) {
                    tocados.add(entrada);
                    revisarCampo(entrada, false);
                }
            }
        });
    }

    private void configurarValidaciones() {
        // DocumentFilter detiene caracteres incorrectos incluso al pegarlos.
        ((AbstractDocument) tAnio.getDocument()).setDocumentFilter(
                new FiltroFormato(Pattern.compile("[0-9]{0,4}"), 4, "Año: solo numeros (4 digitos)."));
        ((AbstractDocument) tDuracion.getDocument()).setDocumentFilter(
                new FiltroFormato(Pattern.compile("[0-9]{0,3}(?::(?:[0-5][0-9]?)?)?"), 6,
                        "Duracion: usa m:ss, solo numeros y dos puntos."));
        registrarCampo(tClave, "Clave", 125, 99, 190, tClave);
        registrarCampo(tTitulo, "Titulo", 420, 99, 240, tTitulo);
        registrarCampo(tGenero, "Genero", 125, 145, 190, tGenero);
        registrarCampo(tArtista, "Artista", 420, 145, 240, tArtista);
        registrarCampo(tAnio, "Anio", 125, 191, 190, tAnio);
        registrarCampo(tAlbum, "Album", 420, 191, 240, tAlbum);
        registrarCampo(tDuracion, "Duracion", 125, 237, 260, tDuracion);
        registrarCampo(tCaratula, "Caratula", 25, 316, 640, tCaratula);
        registrarCampo(tAudio, "Audio", 25, 399, 640, tAudio);
        registrarCampo(tLetra, "Letra", 25, 553, 630, areaLetra);
    }

    private final class FiltroFormato extends DocumentFilter {
        private final Pattern permitido;
        private final int limite;
        private final String explicacion;
        FiltroFormato(Pattern permitido, int limite, String explicacion) {
            this.permitido = permitido;
            this.limite = limite;
            this.explicacion = explicacion;
        }
        @Override public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, texto, attr);
        }
        @Override public void replace(FilterBypass fb, int offset, int longitud,
                String texto, AttributeSet attr) throws BadLocationException {
            String anterior = fb.getDocument().getText(0, fb.getDocument().getLength());
            String nuevo = anterior.substring(0, offset) + (texto == null ? "" : texto)
                    + anterior.substring(offset + longitud);
            if (nuevo.length() <= limite && permitido.matcher(nuevo).matches()) {
                super.replace(fb, offset, longitud, texto, attr);
            } else {
                Toolkit.getDefaultToolkit().beep();
                if (estado != null) {
                    estado.setText(explicacion);
                    estado.setForeground(COLOR_ERROR);
                }
            }
        }
    }

    private String errorCampo(JTextComponent entrada) {
        String error = validador.validarCampo(nombres.get(entrada), entrada.getText());
        if (error == null && entrada == tClave && tClave.isEditable()
                && servicio.buscar(tClave.getText().trim()) != null)
            return "La clave ya existe";
        return error;
    }

    private void revisarCampo(JTextComponent entrada, boolean forzar) {
        if (!forzar && !intentoGuardar && !tocados.contains(entrada)) return;
        String error = errorCampo(entrada);
        JComponent borde = bordes.get(entrada);
        JLabel aviso = avisos.get(entrada);
        if (error == null) {
            aviso.setText(" ");
            borde.setBorder(bordesOriginales.get(entrada));
        } else {
            aviso.setText(error);
            borde.setBorder(BorderFactory.createLineBorder(COLOR_ERROR, 2));
        }
    }

    private void actualizarEstado() {
        if (intentoGuardar) {
            int pendientes = 0;
            for (JTextComponent entrada : nombres.keySet()) {
                if (errorCampo(entrada) != null) pendientes++;
            }
            if (pendientes > 0) {
                estado.setText("Faltan " + pendientes + " campo(s) por corregir. Consulta los avisos en rojo.");
                estado.setForeground(COLOR_ERROR);
            } else {
                estado.setText("Todos los campos completos y correctos. Ya puedes guardar o modificar.");
                estado.setForeground(COLOR_NORMAL);
            }
        } else if (estado.getForeground().equals(COLOR_ERROR)) {
            estado.setText("Campos con * obligatorios. Revisa los avisos debajo de cada campo.");
            estado.setForeground(COLOR_NORMAL);
        }
    }

    /** Marca todos los errores y situa el cursor en el primero. */
    private boolean formularioValido() {
        intentoGuardar = true;
        JTextComponent primero = null;
        int pendientes = 0;
        for (JTextComponent entrada : nombres.keySet()) {
            revisarCampo(entrada, true);
            if (errorCampo(entrada) != null) {
                pendientes++;
                if (primero == null) primero = entrada;
            }
        }
        if (pendientes > 0) {
            estado.setText("Hay " + pendientes + " campo(s) obligatorio(s) vacio(s) o con errores. Revisa los avisos en rojo.");
            estado.setForeground(COLOR_ERROR);
            if (primero != null) primero.requestFocusInWindow();
            JOptionPane.showMessageDialog(this,
                    "No se puede guardar. Revisa los campos marcados en rojo.\n"
                    + "Todos los campos con * son obligatorios.",
                    "Datos incompletos o invalidos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        estado.setText("Datos correctos. Puedes guardar o modificar.");
        estado.setForeground(COLOR_NORMAL);
        return true;
    }

    private void seleccionarCaratula() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar caratula (minimo 150 x 150 px)");
        selector.setFileFilter(new FileNameExtensionFilter("Imagenes JPG y PNG", "jpg", "jpeg", "png"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            tCaratula.setText(selector.getSelectedFile().getAbsolutePath());
            tocados.add(tCaratula);
            revisarCampo(tCaratula, true);
            if (errorCampo(tCaratula) == null) mostrarPortada(tCaratula.getText());
            else mostrarPortada("");
        }
    }

    private void seleccionarAudio() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar MP3 (opcional, maximo 100 MB)");
        selector.setFileFilter(new FileNameExtensionFilter("Musica MP3", "mp3"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            tAudio.setText(selector.getSelectedFile().getAbsolutePath());
            tocados.add(tAudio);
            revisarCampo(tAudio, true);
        }
    }

    private void mostrarPortada(String ruta) {
        vistaPortada.setIcon(null);
        vistaPortada.setText("Sin caratula");
        if (ruta == null || ruta.isBlank()) return;
        File archivo = new File(ruta);
        if (!archivo.isFile()) return;
        ImageIcon imagen = new ImageIcon(ruta);
        if (imagen.getIconWidth() <= 0) return;
        Image escalada = imagen.getImage().getScaledInstance(264, 264, Image.SCALE_SMOOTH);
        vistaPortada.setIcon(new ImageIcon(escalada));
        vistaPortada.setText("");
    }

    private DatosCancion leerFormulario() {
        return new DatosCancion(tClave.getText(), tTitulo.getText(), tGenero.getText(),
                tArtista.getText(), tAnio.getText(), tAlbum.getText(),
                tDuracion.getText(), tCaratula.getText(), tLetra.getText(), tAudio.getText());
    }

    private void mostrarDatos(Cancion c) {
        actualizando = true;
        try {
            tClave.setText(c.getClave());
            tClave.setEditable(false);
            tTitulo.setText(c.getTitulo());
            tGenero.setText(c.getGenero());
            tArtista.setText(c.getArtista());
            tAnio.setText(String.valueOf(c.getAnio()));
            tAlbum.setText(c.getAlbum());
            tDuracion.setText(String.format("%d:%02d", c.getDuracionSegundos() / 60,
                    c.getDuracionSegundos() % 60));
            tCaratula.setText(c.getRutaCaratula());
            tAudio.setText(c.getRutaAudio());
            tLetra.setText(c.getLetra());
        } finally { actualizando = false; }
        tocados.clear();
        intentoGuardar = false;
        limpiarAvisos();
        mostrarPortada(c.getRutaCaratula());
        estado.setText("Registro seleccionado: " + c.getClave() + " (usa Nuevo para cambiar de clave)");
        estado.setForeground(COLOR_NORMAL);
    }

    private void limpiarAvisos() {
        for (JTextComponent entrada : nombres.keySet()) {
            avisos.get(entrada).setText(" ");
            bordes.get(entrada).setBorder(bordesOriginales.get(entrada));
        }
    }

    private void limpiar() {
        actualizando = true;
        try {
            tClave.setEditable(true);
            for (JTextField campo : new JTextField[]{tClave, tTitulo, tGenero, tArtista,
                    tAnio, tAlbum, tDuracion, tCaratula, tAudio}) campo.setText("");
            tLetra.setText("");
            tabla.clearSelection();
        } finally { actualizando = false; }
        tocados.clear();
        intentoGuardar = false;
        limpiarAvisos();
        mostrarPortada("");
        estado.setText("Formulario limpio. Todos los campos con * son obligatorios.");
        estado.setForeground(COLOR_NORMAL);
        tClave.requestFocusInWindow();
    }

    private void buscar() {
        Cancion c = servicio.buscar(tClave.getText());
        if (c == null) {
            JOptionPane.showMessageDialog(this, "No se encontro esa clave.",
                    "Consultar", JOptionPane.INFORMATION_MESSAGE);
        } else mostrarDatos(c);
    }

    private void guardar() {
        if (!formularioValido()) return;
        try {
            servicio.agregar(leerFormulario());
            postCambio("Cancion registrada correctamente.");
        } catch (RuntimeException ex) { mostrarError(ex); }
    }

    private void modificar() {
        if (!formularioValido()) return;
        try {
            servicio.modificar(leerFormulario());
            postCambio("Cancion modificada correctamente.");
        } catch (RuntimeException ex) { mostrarError(ex); }
    }

    private void eliminar() {
        String clave = tClave.getText().trim();
        if (clave.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe una clave antes de eliminar.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar la cancion con clave " + clave + "?", "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) return;
        try {
            servicio.eliminar(clave);
            postCambio("Cancion eliminada correctamente.");
        } catch (RuntimeException ex) { mostrarError(ex); }
    }

    private void generarPDFSeleccionado() {
        Cancion seleccionada = servicio.buscar(tClave.getText().trim());
        if (seleccionada == null) {
            JOptionPane.showMessageDialog(this,
                    "Busca o selecciona una cancion guardada para exportar su PDF.",
                    "PDF", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Archivos.GeneradorPDF generador = new Archivos.GeneradorPDF();
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar PDF de la letra");
        chooser.setSelectedFile(generador.archivoPredeterminado(seleccionada));
        chooser.setFileFilter(new FileNameExtensionFilter("Documento PDF", "pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File archivo = chooser.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".pdf")) archivo = new File(archivo + ".pdf");
        if (archivo.exists() && JOptionPane.showConfirmDialog(this,
                "Este PDF ya existe. ¿Deseas reemplazarlo?", "Confirmar reemplazo",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            generador.generar(seleccionada, archivo);
            JOptionPane.showMessageDialog(this, "PDF guardado en:\n" + archivo.getAbsolutePath());
        } catch (java.io.IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Error de PDF", JOptionPane.ERROR_MESSAGE); }
    }

    private void postCambio(String mensaje) {
        llenarTabla();
        alActualizarCatalogo.run();
        limpiar();
        JOptionPane.showMessageDialog(this, mensaje, "Reproductor",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(RuntimeException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Revisa los datos", JOptionPane.ERROR_MESSAGE);
    }

    private void llenarTabla() {
        modelo.setRowCount(0);
        ArrayList<Cancion> canciones = servicio.listar();
        if (contadorCanciones != null) {
            contadorCanciones.setText("Canciones registradas: " + canciones.size());
        }
        for (Cancion c : canciones) {
            modelo.addRow(new Object[]{c.getClave(), c.getTitulo(), c.getArtista(),
                c.getGenero(), c.getAnio(), c.getAlbum(),
                String.format("%d:%02d", c.getDuracionSegundos()/60, c.getDuracionSegundos()%60)});
        }
    }
}
