package GUI;

import Control.Cancion;
import Control.GrupoCanciones;
import Control.ServicioCatalogo;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 * Biblioteca visual: explora el catalogo por albumes, artistas o como lista
 * completa de canciones, con caratulas. Es un modulo de CONSULTA (no reproduce
 * audio). Las agrupaciones y busquedas las calcula ServicioCatalogo.
 */
public class VentanaBiblioteca extends JFrame {
    private static final String INICIO = "INICIO";
    private static final String CANCIONES = "CANCIONES";
    private static final String ALBUMES = "ALBUMES";
    private static final String ARTISTAS = "ARTISTAS";
    private static final String[] COLUMNAS = {"Título", "Artista", "Álbum", "Género", "Duración"};

    private final ServicioCatalogo servicio;
    private PanelFondo fondo;
    private BotonRedondeado bInicio, bCanciones, bAlbumes, bArtistas, bListas, bCatalogo;
    private BotonRedondeado bVolver, bDetalle;
    private JLabel lTituloVista, lAvisoTabla;
    private JTextField tBuscar;
    private JPanel galeria;
    private JScrollPane scrollGaleria;
    private JPanel panelTabla;
    private Portada portadaGrupo;
    private JLabel lNombreGrupo, lCantidadGrupo;
    private JScrollPane scrollTabla;
    private JTable tabla;
    private DefaultTableModel modelo;
    private Portada portadaSeleccion;
    private JLabel lTituloSeleccion, lDatosSeleccion;

    private String vista = INICIO;
    private String grupoSeleccionado = null;
    private Cancion[] filasActuales = new Cancion[0];
    private Cancion seleccionada = null;
    private boolean llenando = false;
    private VentanaListas ventanaListas;

    public VentanaBiblioteca(ServicioCatalogo servicio) {
        if (servicio == null) {
            throw new IllegalArgumentException("Debes iniciar sesión primero.");
        }
        this.servicio = servicio;
        setTitle("Reproductor - Biblioteca visual");
        setSize(1110, 780);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        fondo = new PanelFondo(PanelFondo.FONDO);
        setContentPane(fondo);
        componentes();
        eventos();
        actualizarVista();
        setVisible(true);
    }

    // ================================================================ interfaz

    public void componentes() {
        JLabel logo = Estilo.titulo("Biblioteca", new Icono("biblioteca", 26, Estilo.ACENTO_CLARO));
        logo.setBounds(28, 22, 400, 40);
        fondo.add(logo);

        // Menu lateral
        PanelFondo menu = new PanelFondo(PanelFondo.TARJETA);
        menu.setBounds(24, 86, 202, 526);
        fondo.add(menu);
        bInicio = Estilo.boton("Inicio", "inicio", BotonRedondeado.MENU);
        bCanciones = Estilo.boton("Canciones", "musica", BotonRedondeado.MENU);
        bAlbumes = Estilo.boton("Álbumes", "disco", BotonRedondeado.MENU);
        bArtistas = Estilo.boton("Artistas", "artista", BotonRedondeado.MENU);
        bListas = Estilo.boton("Listas", "lista", BotonRedondeado.MENU);
        BotonRedondeado[] opciones = {bInicio, bCanciones, bAlbumes, bArtistas, bListas};
        for (int i = 0; i < opciones.length; i++) {
            opciones[i].setBounds(12, 16 + i * 48, 178, 40);
            menu.add(opciones[i]);
        }
        bCatalogo = Estilo.boton("Volver al catálogo", "volver", BotonRedondeado.SECUNDARIO);
        bCatalogo.setBounds(12, 470, 178, 40);
        menu.add(bCatalogo);

        // Encabezado de la vista
        lTituloVista = Estilo.etiqueta("", Estilo.TITULO, Estilo.TEXTO);
        lTituloVista.setBounds(250, 86, 360, 40);
        fondo.add(lTituloVista);
        bVolver = Estilo.boton("Volver", "volver", BotonRedondeado.SECUNDARIO);
        bVolver.setBounds(618, 90, 120, 34);
        fondo.add(bVolver);
        JLabel lupa = new JLabel(new Icono("buscar", 16, Estilo.TEXTO_SECUNDARIO));
        lupa.setBounds(752, 90, 26, 34);
        fondo.add(lupa);
        tBuscar = Estilo.campo();
        tBuscar.setToolTipText("Busca por título, artista, álbum o clave");
        tBuscar.setBounds(780, 90, 300, 34);
        fondo.add(tBuscar);

        // Galeria de tarjetas (dos columnas)
        galeria = new JPanel(new GridLayout(0, 2, 26, 24));
        galeria.setOpaque(false);
        galeria.setBorder(BorderFactory.createEmptyBorder(4, 4, 10, 4));
        scrollGaleria = new JScrollPane(galeria);
        scrollGaleria.setOpaque(false);
        scrollGaleria.getViewport().setOpaque(false);
        scrollGaleria.setBorder(BorderFactory.createEmptyBorder());
        scrollGaleria.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        Estilo.barrasOscuras(scrollGaleria);
        scrollGaleria.getVerticalScrollBar().setUnitIncrement(28);
        scrollGaleria.setBounds(250, 138, 830, 474);
        fondo.add(scrollGaleria);

        // Vista de tabla (canciones de un grupo o todas)
        panelTabla = new JPanel(null);
        panelTabla.setOpaque(false);
        panelTabla.setBounds(250, 138, 830, 474);
        fondo.add(panelTabla);
        portadaGrupo = new Portada(220);
        portadaGrupo.setBounds(0, 0, 220, 220);
        panelTabla.add(portadaGrupo);
        lNombreGrupo = Estilo.etiqueta("", Estilo.SUBTITULO, Estilo.TEXTO);
        lNombreGrupo.setBounds(0, 232, 220, 48);
        lNombreGrupo.setVerticalAlignment(SwingConstants.TOP);
        panelTabla.add(lNombreGrupo);
        lCantidadGrupo = Estilo.etiqueta("", Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
        lCantidadGrupo.setBounds(0, 282, 220, 22);
        panelTabla.add(lCantidadGrupo);
        modelo = new DefaultTableModel(COLUMNAS, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Estilo.tabla(tabla);
        scrollTabla = Estilo.desplazable(tabla);
        panelTabla.add(scrollTabla);
        lAvisoTabla = Estilo.etiqueta("", Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
        panelTabla.add(lAvisoTabla);

        // Barra inferior: cancion seleccionada
        PanelFondo barra = new PanelFondo(PanelFondo.TARJETA);
        barra.setBounds(24, 628, 1056, 94);
        fondo.add(barra);
        portadaSeleccion = new Portada(64);
        portadaSeleccion.setBounds(16, 15, 64, 64);
        barra.add(portadaSeleccion);
        lTituloSeleccion = Estilo.etiqueta("", Estilo.SUBTITULO, Estilo.TEXTO);
        lTituloSeleccion.setBounds(96, 20, 700, 26);
        barra.add(lTituloSeleccion);
        lDatosSeleccion = Estilo.etiqueta("", Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
        lDatosSeleccion.setBounds(96, 48, 700, 22);
        barra.add(lDatosSeleccion);
        bDetalle = Estilo.boton("Ver detalle y PDF", "ver", BotonRedondeado.PRIMARIO);
        bDetalle.setBounds(846, 25, 190, 44);
        barra.add(bDetalle);
        mostrarSeleccion();
    }

    private void eventos() {
        bInicio.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarVista(INICIO);
            }
        });
        bCanciones.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarVista(CANCIONES);
            }
        });
        bAlbumes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarVista(ALBUMES);
            }
        });
        bArtistas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarVista(ARTISTAS);
            }
        });
        bListas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirListas();
            }
        });
        bCatalogo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        bVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                grupoSeleccionado = null;
                actualizarVista();
            }
        });
        bDetalle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                verDetalle();
            }
        });
        tBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarVista();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarVista();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarVista();
            }
        });
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && !llenando) {
                    int fila = tabla.getSelectedRow();
                    if (fila >= 0 && fila < filasActuales.length) {
                        seleccionada = filasActuales[fila];
                        mostrarSeleccion();
                    }
                }
            }
        });
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    verDetalle();
                }
            }
        });
    }

    // ================================================================ vistas

    /** La llama el catalogo cuando cambian los datos. */
    public void refrescarDatos() {
        if (seleccionada != null) {
            seleccionada = servicio.buscar(seleccionada.getClave());
        }
        actualizarVista();
        mostrarSeleccion();
    }

    private void cambiarVista(String destino) {
        vista = destino;
        grupoSeleccionado = null;
        tBuscar.setText("");
        actualizarVista();
    }

    private String criterio() {
        if (ARTISTAS.equals(vista)) {
            return ServicioCatalogo.POR_ARTISTA;
        }
        return ServicioCatalogo.POR_ALBUM;
    }

    private void actualizarVista() {
        bInicio.setActivo(INICIO.equals(vista));
        bCanciones.setActivo(CANCIONES.equals(vista));
        bAlbumes.setActivo(ALBUMES.equals(vista));
        bArtistas.setActivo(ARTISTAS.equals(vista));
        String texto = tBuscar.getText();

        if (CANCIONES.equals(vista)) {
            lTituloVista.setText("Todas las canciones");
            mostrarTabla(null, servicio.filtrar(null, null, texto));
            return;
        }
        if (grupoSeleccionado != null) {
            GrupoCanciones grupo = servicio.buscarGrupo(criterio(), grupoSeleccionado);
            if (grupo != null) {
                lTituloVista.setText(ARTISTAS.equals(vista) ? "Artista" : "Álbum");
                mostrarTabla(grupo, servicio.buscarTexto(grupo.getCanciones(), texto));
                return;
            }
            grupoSeleccionado = null;
        }
        if (INICIO.equals(vista)) {
            lTituloVista.setText("Tu biblioteca");
        } else if (ARTISTAS.equals(vista)) {
            lTituloVista.setText("Artistas");
        } else {
            lTituloVista.setText("Álbumes");
        }
        mostrarGaleria(servicio.filtrarGrupos(servicio.agrupar(criterio()), texto));
    }

    private void mostrarGaleria(GrupoCanciones[] grupos) {
        bVolver.setVisible(false);
        panelTabla.setVisible(false);
        scrollGaleria.setVisible(true);
        galeria.removeAll();
        for (int i = 0; i < grupos.length; i++) {
            galeria.add(tarjeta(grupos[i]));
        }
        if (grupos.length == 0) {
            JLabel vacio = Estilo.etiqueta("No hay álbumes o artistas que coincidan con la búsqueda.",
                    Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
            galeria.add(vacio);
        }
        int filas = Math.max(1, (grupos.length + 1) / 2);
        galeria.setPreferredSize(new Dimension(800, filas * 366 + (filas - 1) * 24));
        galeria.revalidate();
        galeria.repaint();
        scrollGaleria.getVerticalScrollBar().setValue(0);
    }

    /** Tarjeta de un album o artista: caratula, nombre y cantidad de canciones. */
    private JPanel tarjeta(GrupoCanciones grupo) {
        final String nombre = grupo.getNombre();
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setOpaque(false);
        tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Portada portada = new Portada(300);
        portada.mostrar(servicio.rutaCaratula(grupo.getPrimera()));
        portada.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(portada);
        tarjeta.add(Box.createVerticalStrut(10));
        String visible = nombre.length() > 34 ? nombre.substring(0, 32) + "…" : nombre;
        final JLabel lNombre = Estilo.etiqueta(visible, Estilo.SUBTITULO, Estilo.TEXTO);
        lNombre.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(lNombre);
        int cantidad = grupo.getCantidad();
        JLabel lCantidad = Estilo.etiqueta(cantidad == 1 ? "1 canción" : cantidad + " canciones",
                Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
        lCantidad.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(lCantidad);
        tarjeta.setToolTipText("Ver canciones de " + nombre);

        MouseAdapter clic = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                grupoSeleccionado = nombre;
                actualizarVista();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                lNombre.setForeground(Estilo.ACENTO_CLARO);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                lNombre.setForeground(Estilo.TEXTO);
            }
        };
        tarjeta.addMouseListener(clic);
        portada.addMouseListener(clic);
        return tarjeta;
    }

    /** grupo == null muestra la tabla a lo ancho (vista Canciones). */
    private void mostrarTabla(GrupoCanciones grupo, Cancion[] canciones) {
        scrollGaleria.setVisible(false);
        panelTabla.setVisible(true);
        boolean conGrupo = grupo != null;
        bVolver.setVisible(conGrupo);
        portadaGrupo.setVisible(conGrupo);
        lNombreGrupo.setVisible(conGrupo);
        lCantidadGrupo.setVisible(conGrupo);
        if (conGrupo) {
            portadaGrupo.mostrar(servicio.rutaCaratula(grupo.getPrimera()));
            lNombreGrupo.setText("<html>" + grupo.getNombre().replace("&", "&amp;").replace("<", "&lt;") + "</html>");
            lCantidadGrupo.setText(grupo.getCantidad() == 1 ? "1 canción" : grupo.getCantidad() + " canciones");
            scrollTabla.setBounds(240, 0, 590, 440);
            lAvisoTabla.setBounds(240, 446, 590, 24);
        } else {
            scrollTabla.setBounds(0, 0, 830, 440);
            lAvisoTabla.setBounds(0, 446, 830, 24);
        }
        llenarTabla(canciones);
    }

    private void llenarTabla(Cancion[] canciones) {
        llenando = true;
        filasActuales = canciones;
        modelo.setRowCount(0);
        int filaSeleccionada = -1;
        for (int i = 0; i < canciones.length; i++) {
            Cancion c = canciones[i];
            Object[] fila = {c.getTitulo(), c.getArtista(), c.getAlbum(), c.getGenero(), c.getDuracionTexto()};
            modelo.addRow(fila);
            if (seleccionada != null && c.getClave().equals(seleccionada.getClave())) {
                filaSeleccionada = i;
            }
        }
        if (filaSeleccionada >= 0) {
            tabla.setRowSelectionInterval(filaSeleccionada, filaSeleccionada);
        }
        llenando = false;
        if (canciones.length == 0) {
            lAvisoTabla.setText("No hay canciones que coincidan con la búsqueda.");
            lAvisoTabla.setForeground(Estilo.ERROR);
        } else {
            lAvisoTabla.setText(canciones.length + (canciones.length == 1 ? " canción" : " canciones")
                    + "  ·  Selecciona una para ver sus datos; doble clic abre el detalle y el PDF.");
            lAvisoTabla.setForeground(Estilo.TEXTO_SECUNDARIO);
        }
    }

    private void mostrarSeleccion() {
        if (seleccionada == null) {
            portadaSeleccion.mostrar(null);
            lTituloSeleccion.setText("Ninguna canción seleccionada");
            lDatosSeleccion.setText("Elige un álbum, un artista o la vista Canciones y selecciona una pista.");
            bDetalle.setEnabled(false);
            return;
        }
        portadaSeleccion.mostrar(servicio.rutaCaratula(seleccionada));
        lTituloSeleccion.setText(seleccionada.getTitulo());
        lDatosSeleccion.setText(seleccionada.getArtista() + "  ·  " + seleccionada.getAlbum() + "  ·  "
                + seleccionada.getAnio() + "  ·  " + seleccionada.getDuracionTexto());
        bDetalle.setEnabled(true);
    }

    // ================================================================ navegacion

    private void verDetalle() {
        if (seleccionada == null) {
            Estilo.informar(this, "Ver detalle", "Selecciona una canción.");
            return;
        }
        Cancion actual = servicio.buscar(seleccionada.getClave());
        if (actual == null) {
            Estilo.advertir(this, "Ver detalle", "La canción ya no existe en el catálogo.");
            return;
        }
        new VentanaDetalleCancion(this, servicio, actual);
    }

    private void abrirListas() {
        if (ventanaListas != null && ventanaListas.isDisplayable()) {
            ventanaListas.toFront();
            return;
        }
        try {
            ventanaListas = new VentanaListas(servicio);
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    @Override
    public void dispose() {
        if (ventanaListas != null && ventanaListas.isDisplayable()) {
            ventanaListas.dispose();
        }
        super.dispose();
    }
}
