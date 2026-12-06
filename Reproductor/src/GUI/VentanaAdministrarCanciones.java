package GUI;

import Control.Cancion;
import Control.DatosCancion;
import Control.ServicioCatalogo;
import Control.ValidadorCanciones;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

/**
 * Modulo de administracion (CRUD) de canciones. Solo para el administrador.
 * La ventana captura datos y muestra resultados; las reglas de validacion,
 * el guardado y el PDF los resuelve ServicioCatalogo (paquete Control).
 */
public class VentanaAdministrarCanciones extends JFrame {
    private static final String[] COLUMNAS = {"Clave", "Título", "Artista", "Género", "Año", "Álbum", "Duración", "MP3"};

    private final ServicioCatalogo servicio;
    private final VentanaCatalogo principal;
    private PanelFondo panel;

    private JTextField tClave, tTitulo, tGenero, tArtista, tAnio, tAlbum, tDuracion, tCaratula, tAudio;
    private JTextArea tLetra;
    private JScrollPane scrollLetra;
    private Portada vistaPortada;
    private JLabel lModo, lEstado, lContador;
    private BotonRedondeado bElegirImagen, bElegirAudio, bQuitarAudio;
    private BotonRedondeado bNuevo, bBuscar, bGuardar, bModificar, bEliminar, bPdf;
    private JTable tabla;
    private DefaultTableModel modelo;

    // Arreglos paralelos: la posicion i corresponde a ValidadorCanciones.CAMPOS[i].
    private JTextComponent[] entradas;
    private JLabel[] avisos;
    private JComponent[] marcos;
    private Border[] bordesOriginales;
    private boolean[] tocados;

    private Cancion[] filasActuales = new Cancion[0];
    private boolean actualizando = false;
    private boolean intentoGuardar = false;

    public VentanaAdministrarCanciones(ServicioCatalogo servicio, VentanaCatalogo principal) {
        if (servicio == null || !servicio.esAdministrador()) {
            throw new SecurityException("No tienes permiso: solo el administrador puede administrar canciones.");
        }
        this.servicio = servicio;
        this.principal = principal;
        setTitle("Reproductor - Administración de canciones");
        panel = new PanelFondo(PanelFondo.FONDO);
        panel.setPreferredSize(new Dimension(1020, 880));
        // Panel desplazable: en pantallas pequenas o con escala 125 % no se corta nada.
        JScrollPane desplazamiento = new JScrollPane(panel);
        desplazamiento.setBorder(null);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(20);
        setContentPane(desplazamiento);
        int altoDisponible = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height;
        setSize(1060, Math.min(925, Math.max(620, altoDisponible - 40)));
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        componentes();
        registrarCampos();
        eventos();
        llenarTabla();
        actualizarModo();
        setVisible(true);
    }

    // ================================================================ construccion de la interfaz

    public void componentes() {
        JLabel titulo = Estilo.titulo("Administración de canciones", new Icono("admin", 26, Estilo.ACENTO_CLARO));
        titulo.setBounds(25, 16, 600, 40);
        panel.add(titulo);
        lModo = Estilo.insignia("", new Icono("nuevo", 14, Estilo.TEXTO), Estilo.PANEL_CLARO);
        lModo.setBounds(705, 22, 290, 30);
        panel.add(lModo);

        PanelFondo datos = new PanelFondo(PanelFondo.TARJETA);
        datos.setBounds(25, 72, 652, 462);
        panel.add(datos);
        tClave = campo(datos, "Clave *", 20, 14, 290);
        tTitulo = campo(datos, "Título *", 330, 14, 302);
        tGenero = campo(datos, "Género *", 20, 86, 290);
        tArtista = campo(datos, "Artista *", 330, 86, 302);
        tAnio = campo(datos, "Año * (4 dígitos)", 20, 158, 290);
        tAlbum = campo(datos, "Álbum *", 330, 158, 302);
        tDuracion = campo(datos, "Duración * (m:ss, ej. 3:45)", 20, 230, 290);
        JLabel nota = Estilo.etiqueta("<html>Los campos con * son obligatorios.<br>El archivo MP3 es opcional.</html>",
                Estilo.PEQUENA, Estilo.TEXTO_SECUNDARIO);
        nota.setBounds(330, 250, 302, 36);
        datos.add(nota);

        tCaratula = campo(datos, "Carátula * (JPG o PNG, mínimo 150 x 150 px)", 20, 302, 450);
        tCaratula.setEditable(false);
        bElegirImagen = Estilo.boton("Elegir imagen", "imagen", BotonRedondeado.SECUNDARIO);
        bElegirImagen.setBounds(482, 324, 150, 32);
        datos.add(bElegirImagen);

        tAudio = campo(datos, "Archivo MP3 (opcional)", 20, 374, 310);
        tAudio.setEditable(false);
        bElegirAudio = Estilo.boton("Elegir MP3", "musica", BotonRedondeado.SECUNDARIO);
        bElegirAudio.setBounds(342, 396, 140, 32);
        datos.add(bElegirAudio);
        bQuitarAudio = Estilo.boton("Quitar MP3", "quitar", BotonRedondeado.SECUNDARIO);
        bQuitarAudio.setBounds(492, 396, 140, 32);
        datos.add(bQuitarAudio);

        PanelFondo lateral = new PanelFondo(PanelFondo.TARJETA);
        lateral.setBounds(695, 72, 300, 462);
        panel.add(lateral);
        JLabel lPortada = Estilo.etiquetaCampo("Vista previa de la carátula");
        lPortada.setBounds(16, 12, 268, 20);
        lateral.add(lPortada);
        vistaPortada = new Portada(140);
        vistaPortada.setBounds(80, 36, 140, 140);
        lateral.add(vistaPortada);
        JLabel lLetra = Estilo.etiquetaCampo("Letra * (se exporta al PDF)");
        lLetra.setBounds(16, 186, 268, 20);
        lateral.add(lLetra);
        tLetra = Estilo.areaTexto();
        scrollLetra = Estilo.desplazable(tLetra);
        scrollLetra.setBounds(16, 210, 268, 214);
        lateral.add(scrollLetra);

        // Botones CRUD
        bNuevo = Estilo.boton("Nuevo", "nuevo", BotonRedondeado.SECUNDARIO);
        bBuscar = Estilo.boton("Buscar", "buscar", BotonRedondeado.SECUNDARIO);
        bGuardar = Estilo.boton("Guardar", "guardar", BotonRedondeado.PRIMARIO);
        bModificar = Estilo.boton("Modificar", "editar", BotonRedondeado.PRIMARIO);
        bEliminar = Estilo.boton("Eliminar", "eliminar", BotonRedondeado.PELIGRO);
        bPdf = Estilo.boton("Generar PDF", "pdf", BotonRedondeado.SECUNDARIO);
        BotonRedondeado[] botones = {bNuevo, bBuscar, bGuardar, bModificar, bEliminar, bPdf};
        int x = 25;
        for (int i = 0; i < botones.length; i++) {
            botones[i].setBounds(x, 548, 152, 42);
            panel.add(botones[i]);
            x = x + 164;
        }

        lEstado = Estilo.etiqueta("", Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
        lEstado.setBounds(27, 598, 968, 24);
        panel.add(lEstado);

        lContador = Estilo.etiqueta("", Estilo.SUBTITULO, Estilo.TEXTO);
        lContador.setIcon(new Icono("lista", 16, Estilo.ACENTO_CLARO));
        lContador.setBounds(25, 630, 600, 26);
        panel.add(lContador);
        modelo = new DefaultTableModel(COLUMNAS, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Estilo.tabla(tabla);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(220);
        JScrollPane scrollTabla = Estilo.desplazable(tabla);
        scrollTabla.setBounds(25, 662, 970, 200);
        panel.add(scrollTabla);
    }

    /** Crea etiqueta + campo + aviso de error dentro de una tarjeta. */
    private JTextField campo(PanelFondo contenedor, String texto, int x, int y, int ancho) {
        JLabel etiqueta = Estilo.etiquetaCampo(texto);
        etiqueta.setBounds(x, y, ancho, 20);
        contenedor.add(etiqueta);
        JTextField campo = Estilo.campo();
        campo.setBounds(x, y + 22, ancho, 32);
        contenedor.add(campo);
        return campo;
    }

    /** Relaciona cada campo con su aviso, en el orden de ValidadorCanciones.CAMPOS. */
    private void registrarCampos() {
        JTextComponent[] orden = {tClave, tTitulo, tGenero, tArtista, tAnio, tAlbum, tDuracion,
            tCaratula, tLetra, tAudio};
        entradas = orden;
        int total = entradas.length;
        avisos = new JLabel[total];
        marcos = new JComponent[total];
        bordesOriginales = new Border[total];
        tocados = new boolean[total];
        for (int i = 0; i < total; i++) {
            JLabel aviso = Estilo.etiqueta(" ", Estilo.PEQUENA, Estilo.ERROR);
            if (entradas[i] == tLetra) {
                // La letra esta dentro de un JScrollPane: el borde rojo se pone al scroll.
                marcos[i] = scrollLetra;
                aviso.setBounds(16, 426, 268, 16);
                scrollLetra.getParent().add(aviso);
            } else {
                marcos[i] = entradas[i];
                aviso.setBounds(entradas[i].getX(), entradas[i].getY() + 33, entradas[i].getWidth(), 16);
                entradas[i].getParent().add(aviso);
            }
            avisos[i] = aviso;
            bordesOriginales[i] = marcos[i].getBorder();
        }
        // Bloquea caracteres incorrectos (tambien al pegar). La regla esta en Control.
        aplicarFiltro(tClave, "Clave");
        aplicarFiltro(tAnio, "Anio");
        aplicarFiltro(tDuracion, "Duracion");
    }

    private void aplicarFiltro(JTextField campo, String nombre) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new FiltroEscritura(nombre));
    }

    // ================================================================ eventos

    private void eventos() {
        for (int i = 0; i < entradas.length; i++) {
            final int indice = i;
            entradas[i].getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    campoCambiado(indice);
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    campoCambiado(indice);
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    campoCambiado(indice);
                }
            });
            entradas[i].addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    if (!actualizando) {
                        tocados[indice] = true;
                        revisarCampo(indice, false);
                    }
                }
            });
        }
        bElegirImagen.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                seleccionarCaratula();
            }
        });
        bElegirAudio.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                seleccionarAudio();
            }
        });
        bQuitarAudio.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tAudio.setText("");
            }
        });
        bNuevo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiar();
            }
        });
        bBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscar();
            }
        });
        bGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardar();
            }
        });
        bModificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificar();
            }
        });
        bEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminar();
            }
        });
        bPdf.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generarPDF();
            }
        });
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && !actualizando) {
                    seleccionarFila();
                }
            }
        });
    }

    private void campoCambiado(int indice) {
        if (actualizando) {
            return;
        }
        tocados[indice] = true;
        revisarCampo(indice, false);
        actualizarEstado();
    }

    // ================================================================ validacion visual

    /** Modo del formulario: registro nuevo (clave editable) o modificacion. */
    private boolean esRegistroNuevo() {
        return tClave.isEditable();
    }

    private String errorDe(int indice) {
        return servicio.validarCampo(ValidadorCanciones.CAMPOS[indice], entradas[indice].getText(),
                esRegistroNuevo());
    }

    private void revisarCampo(int indice, boolean forzar) {
        if (!forzar && !intentoGuardar && !tocados[indice]) {
            return;
        }
        String error = errorDe(indice);
        if (error == null) {
            avisos[indice].setText(" ");
            marcos[indice].setBorder(bordesOriginales[indice]);
        } else {
            avisos[indice].setText(error);
            marcos[indice].setBorder(Estilo.bordeError());
        }
    }

    private void actualizarEstado() {
        if (!intentoGuardar) {
            return;
        }
        int pendientes = 0;
        for (int i = 0; i < entradas.length; i++) {
            if (errorDe(i) != null) {
                pendientes++;
            }
        }
        if (pendientes > 0) {
            estado("Faltan " + pendientes + " campo(s) por corregir. Revisa los avisos en rojo.", true);
        } else {
            estado("Todos los campos son correctos.", false);
        }
    }

    /** Muestra todos los errores que informa Control. Devuelve true si no hay errores. */
    private boolean formularioValido() {
        intentoGuardar = true;
        String[] errores = servicio.validarFormulario(leerFormulario(), esRegistroNuevo());
        int pendientes = 0;
        int primero = -1;
        for (int i = 0; i < errores.length; i++) {
            revisarCampo(i, true);
            if (errores[i] != null) {
                pendientes++;
                if (primero < 0) {
                    primero = i;
                }
            }
        }
        if (pendientes == 0) {
            return true;
        }
        estado("Hay " + pendientes + " campo(s) vacío(s) o con errores.", true);
        entradas[primero].requestFocusInWindow();
        String mensaje = "No se puede guardar. Revisa estos campos:\n";
        for (int i = 0; i < errores.length; i++) {
            if (errores[i] != null) {
                mensaje = mensaje + "\n• " + ValidadorCanciones.ETIQUETAS[i] + ": " + errores[i];
            }
        }
        Estilo.advertir(this, "Datos incompletos o incorrectos", mensaje);
        return false;
    }

    private void limpiarAvisos() {
        for (int i = 0; i < entradas.length; i++) {
            avisos[i].setText(" ");
            marcos[i].setBorder(bordesOriginales[i]);
            tocados[i] = false;
        }
        intentoGuardar = false;
    }

    private void estado(String texto, boolean esError) {
        lEstado.setText(texto);
        lEstado.setForeground(esError ? Estilo.ERROR : Estilo.EXITO);
    }

    private void actualizarModo() {
        if (esRegistroNuevo()) {
            lModo.setText("Modo: registro nuevo");
            lModo.setIcon(new Icono("nuevo", 14, Estilo.TEXTO));
        } else {
            lModo.setText("Modo: modificando " + tClave.getText());
            lModo.setIcon(new Icono("editar", 14, Estilo.TEXTO));
        }
    }

    // ================================================================ formulario

    private DatosCancion leerFormulario() {
        return new DatosCancion(tClave.getText(), tTitulo.getText(), tGenero.getText(),
                tArtista.getText(), tAnio.getText(), tAlbum.getText(), tDuracion.getText(),
                tCaratula.getText(), tLetra.getText(), tAudio.getText());
    }

    private void mostrarDatos(Cancion c) {
        actualizando = true;
        tClave.setText(c.getClave());
        tClave.setEditable(false);
        tClave.setBackground(Estilo.PANEL);
        tTitulo.setText(c.getTitulo());
        tGenero.setText(c.getGenero());
        tArtista.setText(c.getArtista());
        tAnio.setText(String.valueOf(c.getAnio()));
        tAlbum.setText(c.getAlbum());
        tDuracion.setText(c.getDuracionTexto());
        tCaratula.setText(c.getRutaCaratula());
        tAudio.setText(c.getRutaAudio());
        tLetra.setText(c.getLetra());
        tLetra.setCaretPosition(0);
        actualizando = false;
        limpiarAvisos();
        vistaPortada.mostrar(servicio.rutaCaratula(c));
        actualizarModo();
        estado("Canción " + c.getClave() + " cargada. Edita los datos y pulsa Modificar, o pulsa Nuevo.", false);
    }

    private void limpiar() {
        actualizando = true;
        tClave.setEditable(true);
        tClave.setBackground(Estilo.PANEL_CLARO);
        JTextComponent[] todos = {tClave, tTitulo, tGenero, tArtista, tAnio, tAlbum, tDuracion,
            tCaratula, tAudio, tLetra};
        for (int i = 0; i < todos.length; i++) {
            todos[i].setText("");
        }
        tabla.clearSelection();
        actualizando = false;
        limpiarAvisos();
        vistaPortada.mostrar(null);
        actualizarModo();
        estado("Formulario listo para registrar una canción nueva.", false);
        tClave.requestFocusInWindow();
    }

    private void seleccionarFila() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= filasActuales.length) {
            return;
        }
        Cancion cancion = servicio.buscar(filasActuales[fila].getClave());
        if (cancion != null) {
            mostrarDatos(cancion);
        }
    }

    private void seleccionarCaratula() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar carátula (JPG o PNG, mínimo 150 x 150 px)");
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes JPG y PNG", "jpg", "jpeg", "png"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            tCaratula.setText(selector.getSelectedFile().getAbsolutePath());
            revisarCampo(ValidadorCanciones.posicionCampo("Caratula"), true);
            vistaPortada.mostrar(servicio.rutaImagenValida(tCaratula.getText()));
        }
    }

    private void seleccionarAudio() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar MP3 (opcional, máximo 100 MB)");
        selector.setFileFilter(new FileNameExtensionFilter("Audio MP3", "mp3"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            tAudio.setText(selector.getSelectedFile().getAbsolutePath());
            revisarCampo(ValidadorCanciones.posicionCampo("Audio"), true);
        }
    }

    // ================================================================ CRUD (delegado a Control)

    private void buscar() {
        String clave = tClave.getText().trim();
        if (clave.isEmpty()) {
            Estilo.advertir(this, "Buscar canción", "Escribe la clave de la canción que deseas buscar.");
            tClave.requestFocusInWindow();
            return;
        }
        Cancion cancion = servicio.buscar(clave);
        if (cancion == null) {
            Estilo.informar(this, "Buscar canción", "No se encontró ninguna canción con la clave \"" + clave + "\".");
            return;
        }
        seleccionarEnTabla(cancion.getClave());
        mostrarDatos(cancion);
    }

    private void guardar() {
        if (!esRegistroNuevo()) {
            Estilo.advertir(this, "Guardar", "Estás viendo una canción ya registrada.\n"
                    + "Usa Modificar para cambiarla o pulsa Nuevo para registrar otra.");
            return;
        }
        if (!formularioValido()) {
            return;
        }
        try {
            servicio.agregar(leerFormulario());
            despuesDeCambio("Canción registrada correctamente.");
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    private void modificar() {
        if (esRegistroNuevo()) {
            Estilo.advertir(this, "Modificar", "Primero busca o selecciona en la tabla la canción que deseas modificar.");
            return;
        }
        if (!formularioValido()) {
            return;
        }
        try {
            servicio.modificar(leerFormulario());
            despuesDeCambio("Canción modificada correctamente.");
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    private void eliminar() {
        String clave = tClave.getText().trim();
        if (clave.isEmpty()) {
            Estilo.advertir(this, "Eliminar", "Busca o selecciona la canción que deseas eliminar.");
            return;
        }
        Cancion cancion = servicio.buscar(clave);
        if (cancion == null) {
            Estilo.informar(this, "Eliminar", "No existe una canción con la clave \"" + clave + "\".");
            return;
        }
        if (!Estilo.confirmar(this, "Confirmar eliminación", "¿Eliminar la canción \"" + cancion.getTitulo()
                + "\" (" + cancion.getClave() + ")?\nTambién se quitará de las listas donde aparezca.")) {
            return;
        }
        try {
            int listas = servicio.eliminar(clave);
            String detalle = "";
            if (listas > 0) {
                detalle = "\nSe quitó de " + listas + " lista(s).";
            } else if (listas < 0) {
                detalle = "\nNo se pudieron actualizar las listas; pulsa Actualizar en Listas.";
            }
            despuesDeCambio("Canción eliminada correctamente." + detalle);
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    private void generarPDF() {
        Cancion cancion = servicio.buscar(tClave.getText().trim());
        if (cancion == null || esRegistroNuevo()) {
            Estilo.informar(this, "Generar PDF", "Busca o selecciona una canción guardada para generar su PDF.");
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar PDF de la canción");
        selector.setSelectedFile(servicio.archivoPDFSugerido(cancion));
        selector.setFileFilter(new FileNameExtensionFilter("Documento PDF", "pdf"));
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

    private void despuesDeCambio(String mensaje) {
        llenarTabla();
        if (principal != null) {
            principal.mostrarCatalogo();
        }
        limpiar();
        estado(mensaje.replace("\n", " "), false);
        Estilo.informar(this, "Operación exitosa", mensaje);
    }

    // ================================================================ tabla

    private void llenarTabla() {
        actualizando = true;
        filasActuales = servicio.listar();
        modelo.setRowCount(0);
        for (int i = 0; i < filasActuales.length; i++) {
            Cancion c = filasActuales[i];
            Object[] fila = {c.getClave(), c.getTitulo(), c.getArtista(), c.getGenero(), c.getAnio(),
                c.getAlbum(), c.getDuracionTexto(), c.tieneAudio() ? "Sí" : "No"};
            modelo.addRow(fila);
        }
        actualizando = false;
        lContador.setText("Canciones registradas: " + filasActuales.length);
    }

    private void seleccionarEnTabla(String clave) {
        for (int i = 0; i < filasActuales.length; i++) {
            if (filasActuales[i].getClave().equalsIgnoreCase(clave)) {
                actualizando = true;
                tabla.setRowSelectionInterval(i, i);
                tabla.scrollRectToVisible(tabla.getCellRect(i, 0, true));
                actualizando = false;
                return;
            }
        }
    }

    // ================================================================ filtro de escritura

    /**
     * Impide escribir caracteres que nunca serian validos (por ejemplo letras en
     * el Año). Pregunta a Control si el texto resultante esta permitido.
     */
    private class FiltroEscritura extends DocumentFilter {
        private final String campo;

        FiltroEscritura(String campo) {
            this.campo = campo;
        }

        @Override
        public void insertString(FilterBypass fb, int posicion, String texto, AttributeSet atributos)
                throws BadLocationException {
            replace(fb, posicion, 0, texto, atributos);
        }

        @Override
        public void replace(FilterBypass fb, int posicion, int longitud, String texto, AttributeSet atributos)
                throws BadLocationException {
            String anterior = fb.getDocument().getText(0, fb.getDocument().getLength());
            String agregado = texto == null ? "" : texto;
            String nuevo = anterior.substring(0, posicion) + agregado + anterior.substring(posicion + longitud);
            if (servicio.esEscrituraPermitida(campo, nuevo)) {
                super.replace(fb, posicion, longitud, texto, atributos);
            } else {
                Toolkit.getDefaultToolkit().beep();
                int indice = ValidadorCanciones.posicionCampo(campo);
                estado("Carácter no permitido en " + ValidadorCanciones.ETIQUETAS[indice] + ".", true);
            }
        }

        @Override
        public void remove(FilterBypass fb, int posicion, int longitud) throws BadLocationException {
            replace(fb, posicion, longitud, "", null);
        }
    }
}
