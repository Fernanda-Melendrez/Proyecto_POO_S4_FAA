package GUI;

import Control.Cancion;
import Control.ServicioCatalogo;
import Control.Sesion;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana principal despues del inicio de sesion. Muestra el catalogo con
 * filtros y da acceso a los demas modulos. Los filtros y busquedas los
 * resuelve ServicioCatalogo; esta ventana solo muestra los resultados.
 */
public class VentanaCatalogo extends JFrame {
    private static final String[] COLUMNAS = {"Clave", "Título", "Artista", "Álbum", "Género", "Año", "Duración"};

    private final Sesion sesion;
    private ServicioCatalogo servicio;
    private PanelFondo fondo;
    private JComboBox<String> cArtistas;
    private JComboBox<String> cAlbumes;
    private JTextField tBusqueda;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JLabel lTotal;
    private BotonRedondeado bLimpiarFiltros, bActualizar, bDetalle, bListas, bBiblioteca, bAdministrar, bCerrarSesion;
    private Cancion[] filasActuales = new Cancion[0];
    private boolean armandoFiltros = false;

    private VentanaAdministrarCanciones ventanaAdministracion;
    private VentanaListas ventanaListas;
    private VentanaBiblioteca ventanaBiblioteca;

    public VentanaCatalogo(Sesion sesion) {
        if (sesion == null) {
            throw new IllegalArgumentException("Es necesario iniciar sesión.");
        }
        this.sesion = sesion;
        setTitle("Reproductor - Catálogo");
        setSize(1100, 710);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fondo = new PanelFondo(PanelFondo.FONDO);
        setContentPane(fondo);
        componentes();
        eventos();
        try {
            servicio = new ServicioCatalogo(sesion);
            mostrarCatalogo();
        } catch (RuntimeException ex) {
            habilitarModulos(false);
            Estilo.error(this, "Error al leer el catálogo", ex.getMessage());
        }
        setVisible(true);
    }

    public void componentes() {
        JLabel titulo = Estilo.titulo("Catálogo de canciones", new Icono("musica", 28, Estilo.ACENTO_CLARO));
        titulo.setBounds(30, 18, 600, 40);
        fondo.add(titulo);
        JLabel subtitulo = Estilo.etiqueta("Consulta el catálogo, filtra por artista o álbum y abre los demás módulos.",
                Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
        subtitulo.setBounds(32, 58, 700, 22);
        fondo.add(subtitulo);

        String rol = sesion.esAdministrador() ? "Administrador" : "Usuario";
        JLabel insignia = Estilo.insignia(sesion.getNombreUsuario() + "  ·  " + rol,
                new Icono(sesion.esAdministrador() ? "admin" : "usuario", 14, Estilo.TEXTO),
                sesion.esAdministrador() ? Estilo.ACENTO : Estilo.PANEL_CLARO);
        insignia.setBounds(824, 24, 230, 30);
        fondo.add(insignia);

        // Tarjeta de filtros
        PanelFondo filtros = new PanelFondo(PanelFondo.TARJETA);
        filtros.setBounds(30, 94, 1024, 62);
        fondo.add(filtros);
        JLabel lArtista = Estilo.etiquetaCampo("Artista");
        lArtista.setIcon(new Icono("artista", 14, Estilo.ACENTO_CLARO));
        lArtista.setBounds(18, 18, 80, 26);
        filtros.add(lArtista);
        cArtistas = Estilo.combo();
        cArtistas.setBounds(96, 16, 220, 30);
        filtros.add(cArtistas);
        JLabel lAlbum = Estilo.etiquetaCampo("Álbum");
        lAlbum.setIcon(new Icono("disco", 14, Estilo.ACENTO_CLARO));
        lAlbum.setBounds(334, 18, 76, 26);
        filtros.add(lAlbum);
        cAlbumes = Estilo.combo();
        cAlbumes.setBounds(408, 16, 220, 30);
        filtros.add(cAlbumes);
        JLabel lBuscar = Estilo.etiquetaCampo("Buscar");
        lBuscar.setIcon(new Icono("buscar", 14, Estilo.ACENTO_CLARO));
        lBuscar.setBounds(646, 18, 80, 26);
        filtros.add(lBuscar);
        tBusqueda = Estilo.campo();
        tBusqueda.setToolTipText("Busca por clave, título, artista o álbum");
        tBusqueda.setBounds(726, 16, 160, 30);
        filtros.add(tBusqueda);
        bLimpiarFiltros = Estilo.boton("Limpiar", "filtro", BotonRedondeado.SECUNDARIO);
        bLimpiarFiltros.setBounds(896, 16, 112, 30);
        filtros.add(bLimpiarFiltros);

        // Tabla del catalogo
        modelo = new DefaultTableModel(COLUMNAS, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Estilo.tabla(tabla);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(250);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(55);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(70);
        JScrollPane scroll = Estilo.desplazable(tabla);
        scroll.setBounds(30, 170, 1024, 380);
        fondo.add(scroll);

        lTotal = Estilo.etiqueta("", Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
        lTotal.setBounds(32, 556, 1020, 24);
        fondo.add(lTotal);

        // Navegacion entre modulos
        bActualizar = Estilo.boton("Actualizar", "actualizar", BotonRedondeado.SECUNDARIO);
        bDetalle = Estilo.boton("Ver detalle", "ver", BotonRedondeado.SECUNDARIO);
        bListas = Estilo.boton("Listas", "lista", BotonRedondeado.SECUNDARIO);
        bBiblioteca = Estilo.boton("Biblioteca", "biblioteca", BotonRedondeado.SECUNDARIO);
        bAdministrar = Estilo.boton("Administrar", "admin", BotonRedondeado.PRIMARIO);
        bCerrarSesion = Estilo.boton("Cerrar sesión", "salir", BotonRedondeado.PELIGRO);
        BotonRedondeado[] navegacion = {bActualizar, bDetalle, bListas, bBiblioteca, bAdministrar, bCerrarSesion};
        int x = 30;
        for (int i = 0; i < navegacion.length; i++) {
            navegacion[i].setBounds(x, 592, 160, 44);
            fondo.add(navegacion[i]);
            x = x + 172;
        }
        // El boton solo se muestra al administrador; Control tambien verifica el permiso.
        bAdministrar.setVisible(sesion.esAdministrador());
    }

    private void eventos() {
        ActionListener filtroCombo = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!armandoFiltros) {
                    aplicarFiltros();
                }
            }
        };
        cArtistas.addActionListener(filtroCombo);
        cAlbumes.addActionListener(filtroCombo);
        tBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aplicarFiltros();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aplicarFiltros();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aplicarFiltros();
            }
        });
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirDetalle();
                }
            }
        });
        bLimpiarFiltros.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarFiltros();
            }
        });
        bActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarDesdeDisco();
            }
        });
        bDetalle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirDetalle();
            }
        });
        bListas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirListas();
            }
        });
        bBiblioteca.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirBiblioteca();
            }
        });
        bAdministrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirAdministracion();
            }
        });
        bCerrarSesion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cerrarSesion();
            }
        });
    }

    private void habilitarModulos(boolean habilitar) {
        bActualizar.setEnabled(habilitar);
        bDetalle.setEnabled(habilitar);
        bListas.setEnabled(habilitar);
        bBiblioteca.setEnabled(habilitar);
        bAdministrar.setEnabled(habilitar);
    }

    /** Vuelve a llenar filtros y tabla con lo que entrega Control. */
    public void mostrarCatalogo() {
        if (servicio == null) {
            return;
        }
        String artistaAnterior = (String) cArtistas.getSelectedItem();
        String albumAnterior = (String) cAlbumes.getSelectedItem();
        armandoFiltros = true;
        cArtistas.removeAllItems();
        cAlbumes.removeAllItems();
        cArtistas.addItem("Todos los artistas");
        cAlbumes.addItem("Todos los álbumes");
        String[] artistas = servicio.artistas();
        for (int i = 0; i < artistas.length; i++) {
            cArtistas.addItem(artistas[i]);
        }
        String[] albumes = servicio.albumes();
        for (int i = 0; i < albumes.length; i++) {
            cAlbumes.addItem(albumes[i]);
        }
        seleccionarOpcion(cArtistas, artistaAnterior);
        seleccionarOpcion(cAlbumes, albumAnterior);
        armandoFiltros = false;
        aplicarFiltros();
        if (ventanaBiblioteca != null && ventanaBiblioteca.isDisplayable()) {
            ventanaBiblioteca.refrescarDatos();
        }
    }

    private void seleccionarOpcion(JComboBox<String> selector, String anterior) {
        if (anterior == null) {
            return;
        }
        for (int i = 0; i < selector.getItemCount(); i++) {
            if (selector.getItemAt(i).equalsIgnoreCase(anterior)) {
                selector.setSelectedIndex(i);
                return;
            }
        }
    }

    /** La posicion 0 de cada combo significa "todos": se envia null a Control. */
    private String opcionElegida(JComboBox<String> selector) {
        if (selector.getSelectedIndex() <= 0) {
            return null;
        }
        return (String) selector.getSelectedItem();
    }

    private void aplicarFiltros() {
        if (armandoFiltros || servicio == null) {
            return;
        }
        filasActuales = servicio.filtrar(opcionElegida(cArtistas), opcionElegida(cAlbumes), tBusqueda.getText());
        modelo.setRowCount(0);
        for (int i = 0; i < filasActuales.length; i++) {
            Cancion c = filasActuales[i];
            Object[] fila = {c.getClave(), c.getTitulo(), c.getArtista(), c.getAlbum(),
                c.getGenero(), c.getAnio(), c.getDuracionTexto()};
            modelo.addRow(fila);
        }
        if (filasActuales.length == 0) {
            lTotal.setText("Ninguna canción coincide con los filtros. Usa \"Limpiar\" para ver todo el catálogo.");
            lTotal.setForeground(Estilo.ERROR);
        } else {
            lTotal.setText("Mostrando " + filasActuales.length + " de " + servicio.getCantidad()
                    + " canciones  ·  Doble clic en una fila para ver carátula, datos, letra y PDF.");
            lTotal.setForeground(Estilo.TEXTO_SECUNDARIO);
        }
    }

    private void limpiarFiltros() {
        armandoFiltros = true;
        if (cArtistas.getItemCount() > 0) {
            cArtistas.setSelectedIndex(0);
        }
        if (cAlbumes.getItemCount() > 0) {
            cAlbumes.setSelectedIndex(0);
        }
        armandoFiltros = false;
        tBusqueda.setText("");
        aplicarFiltros();
    }

    private void abrirDetalle() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= filasActuales.length) {
            Estilo.informar(this, "Ver detalle", "Selecciona una canción de la tabla.");
            return;
        }
        Cancion cancion = servicio.buscar(filasActuales[fila].getClave());
        if (cancion == null) {
            Estilo.advertir(this, "Ver detalle", "La canción ya no existe. Pulsa Actualizar.");
            return;
        }
        new VentanaDetalleCancion(this, servicio, cancion);
    }

    private void actualizarDesdeDisco() {
        try {
            servicio.recargar();
            mostrarCatalogo();
            Estilo.informar(this, "Catálogo", "Catálogo actualizado desde el archivo.");
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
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

    private void abrirAdministracion() {
        if (ventanaAdministracion != null && ventanaAdministracion.isDisplayable()) {
            ventanaAdministracion.toFront();
            return;
        }
        try {
            ventanaAdministracion = new VentanaAdministrarCanciones(servicio, this);
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    private void abrirBiblioteca() {
        if (ventanaBiblioteca != null && ventanaBiblioteca.isDisplayable()) {
            ventanaBiblioteca.refrescarDatos();
            ventanaBiblioteca.toFront();
            return;
        }
        ventanaBiblioteca = new VentanaBiblioteca(servicio);
    }

    private void cerrarSesion() {
        if (!Estilo.confirmar(this, "Cerrar sesión", "¿Deseas cerrar la sesión?")) {
            return;
        }
        if (ventanaAdministracion != null) {
            ventanaAdministracion.dispose();
        }
        if (ventanaListas != null) {
            ventanaListas.dispose();
        }
        if (ventanaBiblioteca != null) {
            ventanaBiblioteca.dispose();
        }
        dispose();
        new VentanaLogin();
    }
}
