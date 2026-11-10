package GUI;

import Control.Cancion;
import Control.ReproductorMp3;
import Control.ServicioCatalogo;
import Control.Sesion;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableModel;

/** Biblioteca musical minimalista. Toda la interfaz se crea por codigo Swing. */
public class VentanaBiblioteca extends JFrame {
    private static final Color NEGRO = new Color(7, 7, 8);
    private static final Color BARRA = new Color(11, 11, 12);
    private static final Color LINEA = new Color(45, 45, 47);
    private static final Color TEXTO = new Color(247, 247, 247);
    private static final Color GRIS = new Color(165, 165, 169);
    private static final Color SELECCION = new Color(42, 48, 49);

    private final Sesion sesion;
    private final ServicioCatalogo catalogo;
    private final Runnable alCerrar;
    private final ReproductorMp3 reproductor;
    private final JPanel galeria;
    private final JPanel panelDetalle;
    private final JScrollPane scrollGaleria;
    private final JScrollPane scrollTabla;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JTextField buscar;
    private final JLabel tituloVista, tituloSonando, artistaSonando, avisoAudio;
    private final JLabel textoGrupo, descripcionGrupo, avisoTabla;
    private final Portada portadaGrupo, portadaSonando;
    private final JButton botonInicio, botonCanciones, botonAlbumes, botonArtistas;
    private final JButton botonVolver, botonPlay;
    private final JSlider barraProgreso;
    private final JLabel tiempoActual, tiempoTotal;
    private final Timer relojProgreso;
    private boolean cambiandoDesdeCodigo;
    private long duracionReproducidaMs;

    private String vista = "INICIO";
    private String grupoSeleccionado;
    private boolean viendoGrupo;
    private ArrayList<Cancion> canciones = new ArrayList<>();
    private ArrayList<Cancion> filasActuales = new ArrayList<>();
    private Cancion seleccionada;
    private VentanaListas ventanaListas;

    public VentanaBiblioteca(Sesion sesion, ServicioCatalogo catalogo, Runnable alCerrar) {
        if (sesion == null || catalogo == null) {
            throw new IllegalArgumentException("Debes iniciar sesion primero.");
        }
        this.sesion = sesion;
        this.catalogo = catalogo;
        this.alCerrar = alCerrar;
        this.reproductor = new ReproductorMp3(this::actualizarAvisoAudio, this::recibirProgreso);

        setTitle("Reproductor - Tu biblioteca musical");
        setSize(1110, 780);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(NEGRO);

        JLabel logo = etiqueta("◎  REPRODUCTOR", 34, 17, 480, 52, 25, true, TEXTO);
        logo.setFont(new Font("SansSerif", Font.BOLD, 25));
        separador(30, 82, 1048);

        // Menú sin grandes rectángulos: igual al prototipo elegido.
        botonInicio = menu("⌂  Inicio", 118, () -> cambiarVista("INICIO"));
        botonCanciones = menu("♫  Canciones", 167, () -> cambiarVista("CANCIONES"));
        botonAlbumes = menu("◎  Albumes", 216, () -> cambiarVista("ALBUMES"));
        botonArtistas = menu("♙  Artistas", 265, () -> cambiarVista("ARTISTAS"));
        menu("☷  Listas", 314, this::abrirListas);
        JButton volverCatalogo = enlace("←  Volver al catalogo", 34, 588, 184, 32,
                this::dispose, GRIS);
        volverCatalogo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        separadorVertical(220, 110, 505);

        tituloVista = etiqueta("Tu biblioteca", 254, 109, 580, 38, 22, true, TEXTO);
        botonVolver = enlace("← Volver a la biblioteca", 568, 112, 235, 31,
                this::volverAGaleria, GRIS);
        botonVolver.setVisible(false);
        buscar = new JTextField();
        buscar.setBounds(838, 110, 227, 33);
        buscar.setBackground(new Color(20, 20, 22));
        buscar.setForeground(TEXTO);
        buscar.setCaretColor(TEXTO);
        buscar.setFont(new Font("SansSerif", Font.PLAIN, 14));
        buscar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINEA),
                BorderFactory.createEmptyBorder(3, 9, 3, 7)));
        add(buscar);

        galeria = new JPanel(new java.awt.GridLayout(0, 2, 22, 24));
        galeria.setOpaque(true);
        galeria.setBackground(NEGRO);
        galeria.setBorder(BorderFactory.createEmptyBorder(0, 2, 10, 7));
        scrollGaleria = new JScrollPane(galeria);
        scrollGaleria.setBounds(251, 158, 816, 475);
        scrollGaleria.setBorder(BorderFactory.createEmptyBorder());
        scrollGaleria.getViewport().setBackground(NEGRO);
        scrollGaleria.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollGaleria.getVerticalScrollBar().setUnitIncrement(26);
        personalizarBarra(scrollGaleria);
        add(scrollGaleria);

        // Se oculta en Inicio. Se abre al tocar una carátula o elegir Canciones.
        panelDetalle = new JPanel(null);
        panelDetalle.setBackground(NEGRO);
        panelDetalle.setBounds(251, 160, 816, 470);
        add(panelDetalle);
        portadaGrupo = new Portada(222, 222);
        portadaGrupo.setBounds(8, 18, 222, 222);
        panelDetalle.add(portadaGrupo);
        textoGrupo = etiquetaEnPanel(panelDetalle, "", 8, 255, 275, 32, 19, true, TEXTO);
        descripcionGrupo = etiquetaEnPanel(panelDetalle, "", 8, 290, 280, 45, 13, false, GRIS);
        String[] cabeceras = {"Titulo", "Artista", "Album", "Duracion", "MP3"};
        modelo = new DefaultTableModel(cabeceras, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(35);
        tabla.setBackground(new Color(16, 16, 18));
        tabla.setForeground(TEXTO);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.setSelectionBackground(SELECCION);
        tabla.setSelectionForeground(TEXTO);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.getTableHeader().setBackground(new Color(28, 28, 30));
        tabla.getTableHeader().setForeground(TEXTO);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setAutoCreateRowSorter(true);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarSeleccion();
        });
        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) verDetalle();
            }
        });
        scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBounds(290, 18, 518, 370);
        scrollTabla.setBorder(BorderFactory.createLineBorder(LINEA));
        scrollTabla.getViewport().setBackground(NEGRO);
        personalizarBarra(scrollTabla);
        panelDetalle.add(scrollTabla);
        avisoTabla = etiquetaEnPanel(panelDetalle, "Selecciona una cancion para escucharla.",
                289, 391, 520, 25, 12, false, GRIS);
        enlaceEnPanel(panelDetalle, "Ver detalle / PDF  ↗", 630, 423, 178, 34,
                this::verDetalle, TEXTO);
        panelDetalle.setVisible(false);

        // Barra fija de reproducción: solo aparece visualmente, audio MP3 opcional.
        separador(0, 646, 1096);
        JPanel controles = new JPanel(null);
        controles.setBounds(0, 647, 1096, 96);
        controles.setBackground(BARRA);
        add(controles);
        portadaSonando = new Portada(55, 55);
        portadaSonando.setBounds(28, 13, 55, 55);
        controles.add(portadaSonando);
        tituloSonando = etiquetaEnPanel(controles, "Cancion seleccionada", 98, 16,
                310, 26, 14, true, TEXTO);
        artistaSonando = etiquetaEnPanel(controles, "Artista · Album", 98, 42,
                310, 22, 12, false, GRIS);
        enlaceEnPanel(controles, "◀◀", 737, 20, 50, 35, () -> moverSeleccion(-1), TEXTO);
        botonPlay = enlaceEnPanel(controles, "▶", 789, 18, 55, 38,
                this::reproducirPausar, TEXTO);
        botonPlay.setFont(new Font("SansSerif", Font.BOLD, 23));
        enlaceEnPanel(controles, "▶▶", 842, 20, 50, 35, () -> moverSeleccion(1), TEXTO);
        enlaceEnPanel(controles, "■", 900, 20, 42, 35,
                () -> { reproductor.detener(); actualizarBarra();
                    actualizarAvisoAudio("Reproduccion detenida."); }, GRIS);
        avisoAudio = etiquetaEnPanel(controles, "Audio no disponible", 962, 12, 122,
                54, 10, false, GRIS);
        avisoAudio.setVerticalAlignment(SwingConstants.CENTER);

        // Barra de avance del audio, con duracion real informada por Windows.
        tiempoActual = etiquetaEnPanel(controles, "0:00", 382, 69, 50, 18,
                11, false, GRIS);
        barraProgreso = new JSlider(0, 1000, 0);
        barraProgreso.setBounds(432, 64, 401, 27);
        barraProgreso.setOpaque(false);
        barraProgreso.setForeground(TEXTO);
        barraProgreso.setEnabled(false);
        barraProgreso.setToolTipText("Arrastra para adelantar o retroceder el MP3");
        barraProgreso.setUI(new BasicSliderUI(barraProgreso) {
            @Override public void paintTrack(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    int x = trackRect.x, y = trackRect.y + trackRect.height / 2 - 2;
                    int w = trackRect.width;
                    g2.setColor(new Color(67, 67, 70));
                    g2.fillRoundRect(x, y, w, 4, 4, 4);
                    g2.setColor(new Color(235, 235, 235));
                    g2.fillRoundRect(x, y,
                            (int) (w * (slider.getValue() / 1000.0)), 4, 4, 4);
                } finally { g2.dispose(); }
            }
            @Override public void paintThumb(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Color.WHITE);
                    g2.fillOval(thumbRect.x + 2, thumbRect.y + 2,
                            Math.max(8, thumbRect.width - 4), Math.max(8, thumbRect.height - 4));
                } finally { g2.dispose(); }
            }
        });
        controles.add(barraProgreso);
        tiempoTotal = etiquetaEnPanel(controles, "0:00", 837, 69, 50, 18,
                11, false, GRIS);
        barraProgreso.addChangeListener(e -> {
            if (cambiandoDesdeCodigo || duracionReproducidaMs <= 0L) return;
            long nuevoMs = Math.round(barraProgreso.getValue() * duracionReproducidaMs / 1000.0);
            if (barraProgreso.getValueIsAdjusting()) {
                tiempoActual.setText(formatearTiempo(nuevoMs));
            } else if (reproductor.getActual() != null) {
                reproductor.irA(nuevoMs);
            }
        });
        relojProgreso = new Timer(500, e -> reproductor.solicitarProgreso());
        relojProgreso.start();

        buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarVista(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarVista(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarVista(); }
        });
        refrescarDatos();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) {
                if (alCerrar != null) alCerrar.run();
            }
        });
        setVisible(true);
    }

    private JLabel etiqueta(String texto, int x, int y, int ancho, int alto, int tam,
            boolean negrita, Color color) {
        JLabel l = new JLabel(texto);
        l.setBounds(x, y, ancho, alto);
        l.setForeground(color);
        l.setFont(new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, tam));
        add(l);
        return l;
    }

    private JLabel etiquetaEnPanel(JPanel panel, String texto, int x, int y, int ancho,
            int alto, int tam, boolean negrita, Color color) {
        JLabel l = new JLabel(texto);
        l.setBounds(x, y, ancho, alto);
        l.setForeground(color);
        l.setFont(new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, tam));
        panel.add(l);
        return l;
    }

    private JButton enlace(String texto, int x, int y, int ancho, int alto,
            Runnable accion, Color color) {
        JButton b = new JButton(texto);
        b.setBounds(x, y, ancho, alto);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(new Font("SansSerif", Font.PLAIN, 15));
        b.setForeground(color);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        b.addActionListener(e -> accion.run());
        add(b);
        return b;
    }

    private JButton enlaceEnPanel(JPanel panel, String texto, int x, int y, int ancho,
            int alto, Runnable accion, Color color) {
        JButton b = new JButton(texto);
        b.setBounds(x, y, ancho, alto);
        b.setForeground(color);
        b.setFont(new Font("SansSerif", Font.BOLD, 16));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.addActionListener(e -> accion.run());
        panel.add(b);
        return b;
    }

    private JButton menu(String texto, int y, Runnable accion) {
        return enlace(texto, 39, y, 176, 34, accion, GRIS);
    }

    private void separador(int x, int y, int ancho) {
        JPanel p = new JPanel();
        p.setBackground(LINEA);
        p.setBounds(x, y, ancho, 1);
        add(p);
    }

    private void separadorVertical(int x, int y, int alto) {
        JPanel p = new JPanel();
        p.setBackground(LINEA);
        p.setBounds(x, y, 1, alto);
        add(p);
    }

    private void personalizarBarra(JScrollPane scroll) {
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(7, 0));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(65, 65, 67);
                trackColor = NEGRO;
            }
            @Override protected JButton createDecreaseButton(int orientacion) {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b;
            }
            @Override protected JButton createIncreaseButton(int orientacion) {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b;
            }
        });
    }

    public void refrescarDatos() {
        canciones = catalogo.listar();
        actualizarVista();
    }

    private void cambiarVista(String destino) {
        vista = destino;
        viendoGrupo = false;
        grupoSeleccionado = null;
        buscar.setText("");
        actualizarVista();
    }

    private void volverAGaleria() {
        viendoGrupo = false;
        grupoSeleccionado = null;
        actualizarVista();
    }

    private Map<String, ArrayList<Cancion>> agrupar() {
        Map<String, ArrayList<Cancion>> grupos = new LinkedHashMap<>();
        ArrayList<Cancion> ordenadas = new ArrayList<>(canciones);
        // Canciones personales primero, y después los álbumes de demostración.
        ordenadas.sort(Comparator.comparing((Cancion c) -> c.getClave().startsWith("DEMO"))
                .thenComparing(c -> vista.equals("ARTISTAS") ? c.getArtista() : c.getAlbum(),
                        String.CASE_INSENSITIVE_ORDER));
        for (Cancion c : ordenadas) {
            String nombre = vista.equals("ARTISTAS") ? c.getArtista() : c.getAlbum();
            if (nombre == null || nombre.isBlank()) nombre = "Sin especificar";
            grupos.computeIfAbsent(nombre, k -> new ArrayList<>()).add(c);
        }
        return grupos;
    }

    private void actualizarVista() {
        if (galeria == null || buscar == null || tabla == null) return;
        for (JButton b : new JButton[]{botonInicio, botonCanciones, botonAlbumes, botonArtistas}) {
            b.setForeground(GRIS);
            b.setFont(new Font("SansSerif", Font.PLAIN, 15));
        }
        JButton activo = switch (vista) {
            case "CANCIONES" -> botonCanciones;
            case "ALBUMES" -> botonAlbumes;
            case "ARTISTAS" -> botonArtistas;
            default -> botonInicio;
        };
        activo.setForeground(TEXTO);
        activo.setFont(new Font("SansSerif", Font.BOLD, 15));

        String q = buscar.getText().trim().toLowerCase(Locale.ROOT);
        if (vista.equals("CANCIONES")) {
            tituloVista.setText("Todas las canciones");
            mostrarTablaCompleta(filtrar(canciones, q));
            return;
        }
        Map<String, ArrayList<Cancion>> grupos = agrupar();
        if (viendoGrupo && grupoSeleccionado != null && grupos.containsKey(grupoSeleccionado)) {
            mostrarTablaGrupo(grupoSeleccionado, grupos.get(grupoSeleccionado), q);
            return;
        }
        viendoGrupo = false;
        tituloVista.setText(switch (vista) {
            case "ALBUMES" -> "Álbumes";
            case "ARTISTAS" -> "Artistas";
            default -> "Tu biblioteca";
        });
        botonVolver.setVisible(false);
        panelDetalle.setVisible(false);
        scrollGaleria.setVisible(true);
        galeria.removeAll();
        int visibles = 0;
        for (Map.Entry<String, ArrayList<Cancion>> entry : grupos.entrySet()) {
            boolean coincide = entry.getKey().toLowerCase(Locale.ROOT).contains(q);
            if (!coincide) {
                for (Cancion c : entry.getValue()) {
                    if (coincideBusqueda(c, q)) { coincide = true; break; }
                }
            }
            if (coincide) {
                galeria.add(tarjeta(entry.getKey(), entry.getValue()));
                visibles++;
            }
        }
        if (visibles == 0) {
            JLabel vacio = new JLabel("No hay albumes o artistas que coincidan.", SwingConstants.CENTER);
            vacio.setForeground(GRIS);
            galeria.add(vacio);
        }
        // GridLayout conserva dos columnas reales y permite desplazarse verticalmente.
        int filas = Math.max(1, (visibles + 1) / 2);
        galeria.setPreferredSize(new Dimension(790, filas * 371 + Math.max(0, filas - 1) * 23));
        galeria.revalidate();
        galeria.repaint();
        scrollGaleria.getVerticalScrollBar().setValue(0);
    }

    private boolean coincideBusqueda(Cancion c, String q) {
        return (c.getClave() + " " + c.getTitulo() + " " + c.getArtista() + " " + c.getAlbum())
                .toLowerCase(Locale.ROOT).contains(q);
    }

    private ArrayList<Cancion> filtrar(ArrayList<Cancion> origen, String q) {
        ArrayList<Cancion> resultado = new ArrayList<>();
        for (Cancion c : origen) if (coincideBusqueda(c, q)) resultado.add(c);
        return resultado;
    }

    private JPanel tarjeta(String nombre, ArrayList<Cancion> pistas) {
        JPanel contenedor = new JPanel();
        contenedor.setLayout(new BoxLayout(contenedor, BoxLayout.Y_AXIS));
        contenedor.setBackground(NEGRO);
        contenedor.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        Portada portada = new Portada(305, 305);
        portada.mostrar(pistas.get(0).getRutaCaratula());
        portada.setAlignmentX(CENTER_ALIGNMENT);
        contenedor.add(portada);
        contenedor.add(Box.createVerticalStrut(10));
        String nombreCorto = nombre.length() > 32 ? nombre.substring(0, 30) + "…" : nombre;
        JLabel nombreAlbum = new JLabel(nombreCorto, SwingConstants.CENTER);
        nombreAlbum.setAlignmentX(CENTER_ALIGNMENT);
        nombreAlbum.setForeground(TEXTO);
        nombreAlbum.setFont(new Font("SansSerif", Font.BOLD, 14));
        contenedor.add(nombreAlbum);
        JLabel cantidad = new JLabel(pistas.size() + (pistas.size() == 1 ? " canción" : " canciones"),
                SwingConstants.CENTER);
        cantidad.setAlignmentX(CENTER_ALIGNMENT);
        cantidad.setForeground(GRIS);
        cantidad.setFont(new Font("SansSerif", Font.PLAIN, 12));
        contenedor.add(cantidad);

        MouseAdapter evento = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                grupoSeleccionado = nombre;
                viendoGrupo = true;
                actualizarVista();
            }
            @Override public void mouseEntered(MouseEvent e) { nombreAlbum.setForeground(Color.WHITE); }
            @Override public void mouseExited(MouseEvent e) { nombreAlbum.setForeground(TEXTO); }
        };
        contenedor.addMouseListener(evento);
        portada.addMouseListener(evento);
        nombreAlbum.addMouseListener(evento);
        cantidad.addMouseListener(evento);
        contenedor.setToolTipText("Ver canciones de " + nombre);
        portada.setToolTipText("Ver canciones de " + nombre);
        return contenedor;
    }

    private void mostrarTablaGrupo(String nombre, ArrayList<Cancion> grupo, String q) {
        tituloVista.setText(nombre);
        botonVolver.setVisible(true);
        scrollGaleria.setVisible(false);
        panelDetalle.setVisible(true);
        portadaGrupo.setVisible(true);
        textoGrupo.setVisible(true);
        descripcionGrupo.setVisible(true);
        portadaGrupo.mostrar(grupo.get(0).getRutaCaratula());
        textoGrupo.setText(nombre);
        descripcionGrupo.setText(grupo.size() + (grupo.size() == 1 ? " canción" : " canciones"));
        scrollTabla.setBounds(293, 20, 515, 374);
        avisoTabla.setBounds(291, 398, 515, 22);
        llenarTabla(filtrar(grupo, q));
    }

    private void mostrarTablaCompleta(ArrayList<Cancion> pistas) {
        botonVolver.setVisible(false);
        scrollGaleria.setVisible(false);
        panelDetalle.setVisible(true);
        portadaGrupo.setVisible(false);
        textoGrupo.setVisible(false);
        descripcionGrupo.setVisible(false);
        scrollTabla.setBounds(0, 5, 810, 410);
        avisoTabla.setBounds(0, 421, 600, 23);
        llenarTabla(pistas);
    }

    private void llenarTabla(ArrayList<Cancion> pistas) {
        String claveAnterior = seleccionada == null ? null : seleccionada.getClave();
        filasActuales = new ArrayList<>(pistas);
        modelo.setRowCount(0);
        for (Cancion c : pistas) {
            int s = c.getDuracionSegundos();
            modelo.addRow(new Object[]{c.getTitulo(), c.getArtista(), c.getAlbum(),
                    String.format("%d:%02d", s / 60, s % 60),
                    c.getRutaAudio().isBlank() ? "No disponible" : "MP3 disponible"});
        }
        int indice = -1;
        if (claveAnterior != null) {
            for (int i = 0; i < pistas.size(); i++) {
                if (claveAnterior.equals(pistas.get(i).getClave())) { indice = i; break; }
            }
        }
        if (indice >= 0) {
            int vistaFila = tabla.convertRowIndexToView(indice);
            if (vistaFila >= 0) tabla.setRowSelectionInterval(vistaFila, vistaFila);
        } else {
            seleccionada = null;
            actualizarBarra();
        }
        avisoTabla.setText(pistas.size() + (pistas.size() == 1 ? " canción. " : " canciones. ")
                + "Selecciona una pista para reproducirla o abrir su PDF.");
    }

    private void actualizarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        int indice = tabla.convertRowIndexToModel(fila);
        if (indice >= 0 && indice < filasActuales.size()) {
            seleccionada = filasActuales.get(indice);
            actualizarBarra();
        }
    }

    private static String formatearTiempo(long milisegundos) {
        long segundos = Math.max(0L, milisegundos) / 1000L;
        return (segundos / 60L) + ":" + String.format("%02d", segundos % 60L);
    }

    private void recibirProgreso(ReproductorMp3.Progreso estado) {
        // Evita sobrescribir la posicion mientras el usuario mueve la barra.
        if (barraProgreso.getValueIsAdjusting()) return;
        Cancion actual = reproductor.getActual();
        long duracion = actual == null ? 0L : estado.getDuracionMs();
        long posicion = actual == null ? 0L : estado.getPosicionMs();
        ajustarProgreso(posicion, duracion, actual != null);
    }

    private void ajustarProgreso(long posicion, long duracion, boolean habilitar) {
        cambiandoDesdeCodigo = true;
        try {
            duracionReproducidaMs = Math.max(0L, duracion);
            tiempoActual.setText(formatearTiempo(posicion));
            tiempoTotal.setText(formatearTiempo(duracionReproducidaMs));
            barraProgreso.setEnabled(habilitar && duracionReproducidaMs > 0L);
            barraProgreso.setValue(duracionReproducidaMs <= 0L ? 0 :
                    (int) Math.min(1000L, Math.round(posicion * 1000.0 / duracionReproducidaMs)));
        } finally {
            cambiandoDesdeCodigo = false;
        }
    }

    private void actualizarBarra() {
        Cancion actual = reproductor.getActual();
        Cancion visible = actual == null ? seleccionada : actual;
        tituloSonando.setText(visible == null ? "Canción seleccionada" : visible.getTitulo());
        artistaSonando.setText(visible == null ? "Artista · Álbum" : visible.getArtista() + " · " + visible.getAlbum());
        portadaSonando.mostrar(visible == null ? "" : visible.getRutaCaratula());
        if (actual == null) {
            ajustarProgreso(0L, visible != null && !visible.getRutaAudio().isBlank()
                    ? 1000L * visible.getDuracionSegundos() : 0L, false);
            if (seleccionada == null || seleccionada.getRutaAudio().isBlank())
                actualizarAvisoAudio("Audio no disponible");
            else actualizarAvisoAudio("MP3 disponible");
        }
    }

    private String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void actualizarAvisoAudio(String texto) {
        // HTML para permitir un aviso breve que ocupe dos líneas como máximo.
        avisoAudio.setText("<html>" + escapar(texto) + "</html>");
        botonPlay.setText(reproductor.estaSonando() ? "❚❚" : "▶");
    }

    private void reproducirPausar() {
        if (seleccionada == null) {
            actualizarAvisoAudio("Selecciona una canción");
            return;
        }
        Cancion actual = reproductor.getActual();
        if (actual != null && actual.getClave().equals(seleccionada.getClave())) {
            reproductor.alternarPausa();
        } else {
            reproductor.reproducir(seleccionada);
        }
        actualizarBarra();
    }

    private void moverSeleccion(int desplazamiento) {
        int n = tabla.getRowCount();
        if (n == 0) {
            actualizarAvisoAudio("Selecciona una canción");
            return;
        }
        int fila = tabla.getSelectedRow();
        int nueva = fila < 0 ? 0 : (fila + desplazamiento + n) % n;
        tabla.setRowSelectionInterval(nueva, nueva);
        if (reproductor.getActual() != null) reproductor.reproducir(seleccionada);
    }

    private void abrirListas() {
        if (ventanaListas != null && ventanaListas.isDisplayable()) {
            ventanaListas.toFront();
            ventanaListas.requestFocus();
            return;
        }
        reproductor.detener();
        actualizarBarra();
        ventanaListas = new VentanaListas(sesion, catalogo);
    }

    private void verDetalle() {
        if (seleccionada == null) {
            actualizarAvisoAudio("Selecciona una canción");
            return;
        }
        reproductor.detener();
        actualizarBarra();
        new VentanaDetalleCancion(this, seleccionada);
    }

    @Override public void dispose() {
        relojProgreso.stop();
        reproductor.detener();
        if (ventanaListas != null && ventanaListas.isDisplayable()) ventanaListas.dispose();
        super.dispose();
    }

    /** Portada cuadrada con esquinas redondeadas y recorte centrado, sin franjas grises. */
    private static class Portada extends JPanel {
        private Image imagen;
        private final int lado;
        Portada(int ancho, int alto) {
            this.lado = ancho;
            setPreferredSize(new Dimension(ancho, alto));
            setMinimumSize(new Dimension(ancho, alto));
            setMaximumSize(new Dimension(ancho, alto));
            setOpaque(false);
        }
        void mostrar(String ruta) {
            imagen = null;
            if (ruta != null && !ruta.isBlank()) {
                File f = new File(ruta);
                if (f.isFile()) {
                    javax.swing.ImageIcon icono = new javax.swing.ImageIcon(f.getAbsolutePath());
                    if (icono.getIconWidth() > 0 && icono.getIconHeight() > 0) imagen = icono.getImage();
                }
            }
            repaint();
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                int w = getWidth(), h = getHeight();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.clip(new RoundRectangle2D.Double(0, 0, w, h, 18, 18));
                if (imagen == null) {
                    g2.setColor(new Color(28, 28, 31));
                    g2.fillRect(0, 0, w, h);
                    g2.setColor(GRIS);
                    g2.setFont(new Font("SansSerif", Font.PLAIN, Math.max(16, Math.min(w / 3, 48))));
                    String s = "♫";
                    int anchoTexto = g2.getFontMetrics().stringWidth(s);
                    g2.drawString(s, (w - anchoTexto) / 2, h / 2 + 14);
                } else {
                    int iw = imagen.getWidth(null), ih = imagen.getHeight(null);
                    double escala = Math.max((double) w / iw, (double) h / ih);
                    int dw = (int) Math.ceil(iw * escala), dh = (int) Math.ceil(ih * escala);
                    g2.drawImage(imagen, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
