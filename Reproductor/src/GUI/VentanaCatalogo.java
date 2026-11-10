package GUI;

import Control.Cancion;
import Control.ServicioCatalogo;
import Control.Sesion;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Locale;
import java.util.TreeSet;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/** Catalogo con filtros por artista/album, listas y consulta detallada. */
public class VentanaCatalogo extends JFrame {
    private final Sesion sesion;
    private JLabel titulo, aviso, total;
    private JButton actualizar, administrar, cerrarSesion, listas, biblioteca;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JComboBox<String> artistas, albumes;
    private JTextField busqueda;
    private ServicioCatalogo servicio;
    private VentanaAdministrarCanciones ventanaAdministracion;
    private VentanaListas ventanaListas;
    private VentanaBiblioteca ventanaBiblioteca;
    private boolean armandoFiltros = false;

    public VentanaCatalogo(Sesion sesion) {
        if (sesion == null) throw new IllegalArgumentException("Es necesario iniciar sesion.");
        this.sesion = sesion;
        setTitle("Reproductor - Catalogo");
        setSize(1100, 690);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        componentes();
        try {
            servicio = new ServicioCatalogo(this, sesion);
            mostrarCatalogo();
        } catch (RuntimeException ex) {
            actualizar.setEnabled(false);
            administrar.setEnabled(false);
            listas.setEnabled(false);
            biblioteca.setEnabled(false);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de catalogo", JOptionPane.ERROR_MESSAGE);
        }
        setVisible(true);
    }

    private JLabel etiqueta(String texto, int x, int y, int ancho, int alto) {
        JLabel l = new JLabel(texto);
        l.setForeground(Color.WHITE);
        l.setBounds(x, y, ancho, alto);
        add(l);
        return l;
    }

    public void componentes() {
        getContentPane().setBackground(new Color(28, 30, 37));
        titulo = etiqueta("REPRODUCTOR  |  Catalogo", 30, 18, 750, 41);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        String rol = sesion.esAdministrador() ? "Administrador" : "Usuario normal";
        aviso = etiqueta("Sesion: " + sesion.getNombreUsuario() + "  |  " + rol
                + "  |  Explora canciones por artista, album o lista", 30, 66, 1000, 26);
        aviso.setForeground(new Color(196, 202, 213));

        etiqueta("Artista", 30, 104, 60, 28);
        artistas = new JComboBox<>();
        artistas.setBounds(90, 105, 205, 31);
        artistas.addActionListener(e -> { if (!armandoFiltros) aplicarFiltros(); });
        add(artistas);

        etiqueta("Album", 315, 104, 58, 28);
        albumes = new JComboBox<>();
        albumes.setBounds(371, 105, 226, 31);
        albumes.addActionListener(e -> { if (!armandoFiltros) aplicarFiltros(); });
        add(albumes);

        etiqueta("Buscar", 617, 104, 58, 28);
        busqueda = new JTextField();
        busqueda.setBounds(674, 105, 379, 31);
        busqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltros(); }
        });
        add(busqueda);

        String[] columnas = {"Clave", "Titulo", "Artista", "Album", "Duracion"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setAutoCreateRowSorter(true);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) abrirDetalle();
            }
        });
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(30, 155, 1023, 397);
        add(scroll);

        total = etiqueta("", 30, 560, 1023, 24);
        total.setForeground(new Color(193, 205, 225));

        actualizar = new JButton("Actualizar catalogo");
        actualizar.setBounds(30, 593, 194, 38);
        actualizar.addActionListener(e -> actualizarDesdeDisco());

        listas = new JButton("Listas de reproduccion");
        listas.setBounds(238, 593, 207, 38);
        listas.addActionListener(e -> abrirListas());

        cerrarSesion = new JButton("Cerrar sesion");
        cerrarSesion.setBounds(458, 593, 161, 38);
        cerrarSesion.addActionListener(e -> cerrarSesion());

        biblioteca = new JButton("Biblioteca visual");
        biblioteca.setBounds(632, 593, 194, 38);
        biblioteca.addActionListener(e -> abrirBiblioteca());

        administrar = new JButton("Administrar canciones");
        administrar.setBounds(841, 593, 212, 38);
        administrar.setVisible(sesion.esAdministrador());
        administrar.addActionListener(e -> abrirAdministracion());

        add(actualizar);
        add(listas);
        add(cerrarSesion);
        add(biblioteca);
        add(administrar);
    }

    public void mostrarCatalogo() {
        if (servicio == null) return;
        String artistaAnterior = (String) artistas.getSelectedItem();
        String albumAnterior = (String) albumes.getSelectedItem();
        armandoFiltros = true;
        try {
            artistas.removeAllItems();
            albumes.removeAllItems();
            artistas.addItem("Todos los artistas");
            albumes.addItem("Todos los albumes");
            TreeSet<String> todosArtistas = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            TreeSet<String> todosAlbumes = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for (Cancion c : servicio.listar()) {
                if (c.getArtista() != null) todosArtistas.add(c.getArtista());
                if (c.getAlbum() != null) todosAlbumes.add(c.getAlbum());
            }
            for (String artista : todosArtistas) artistas.addItem(artista);
            for (String album : todosAlbumes) albumes.addItem(album);
            restaurarOpcion(artistas, artistaAnterior);
            restaurarOpcion(albumes, albumAnterior);
        } finally { armandoFiltros = false; }
        aplicarFiltros();
    }

    private void restaurarOpcion(JComboBox<String> selector, String anterior) {
        if (anterior == null) return;
        for (int i = 0; i < selector.getItemCount(); i++) {
            if (selector.getItemAt(i).equalsIgnoreCase(anterior)) {
                selector.setSelectedIndex(i);
                break;
            }
        }
    }

    private void aplicarFiltros() {
        if (armandoFiltros || servicio == null || modelo == null) return;
        String artista = (String) artistas.getSelectedItem();
        String album = (String) albumes.getSelectedItem();
        String texto = busqueda.getText().trim().toLowerCase(Locale.ROOT);
        modelo.setRowCount(0);
        ArrayList<Cancion> canciones = servicio.listar();
        for (Cancion c : canciones) {
            if (artista != null && !artista.equals("Todos los artistas") && !c.getArtista().equalsIgnoreCase(artista)) continue;
            if (album != null && !album.equals("Todos los albumes") && !c.getAlbum().equalsIgnoreCase(album)) continue;
            String contenido = (c.getClave() + " " + c.getTitulo() + " " + c.getArtista() + " " + c.getAlbum())
                    .toLowerCase(Locale.ROOT);
            if (!contenido.contains(texto)) continue;
            modelo.addRow(new Object[]{c.getClave(), c.getTitulo(), c.getArtista(), c.getAlbum(),
                String.format("%d:%02d", c.getDuracionSegundos() / 60, c.getDuracionSegundos() % 60)});
        }
        total.setText("Mostrando " + modelo.getRowCount() + " de " + canciones.size()
                + " canciones. Doble clic sobre una fila para ver caratula, datos y letra.");
    }

    private void abrirDetalle() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || servicio == null) return;
        String clave = String.valueOf(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0));
        Cancion c = servicio.buscar(clave);
        if (c != null) new VentanaDetalleCancion(this, c);
    }

    private void actualizarDesdeDisco() {
        try {
            servicio.recargar();
            mostrarCatalogo();
        } catch (RuntimeException ex) { error(ex); }
    }

    private void abrirListas() {
        if (servicio == null) return;
        if (ventanaListas != null && ventanaListas.isDisplayable()) {
            ventanaListas.toFront();
            ventanaListas.requestFocus();
            return;
        }
        try {
            ventanaListas = new VentanaListas(sesion, servicio);
        } catch (RuntimeException ex) { error(ex); }
    }

    private void abrirAdministracion() {
        if (!sesion.esAdministrador()) {
            JOptionPane.showMessageDialog(this, "No tienes permiso para administrar canciones.");
            return;
        }
        if (ventanaAdministracion != null && ventanaAdministracion.isDisplayable()) {
            ventanaAdministracion.toFront();
            ventanaAdministracion.requestFocus();
            return;
        }
        if (servicio != null) {
            ventanaAdministracion = new VentanaAdministrarCanciones(servicio, this::mostrarCatalogo);
        }
    }

    private void abrirBiblioteca() {
        if (servicio == null) return;
        if (ventanaBiblioteca != null && ventanaBiblioteca.isDisplayable()) {
            ventanaBiblioteca.refrescarDatos();
            ventanaBiblioteca.toFront();
            ventanaBiblioteca.requestFocus();
            return;
        }
        ventanaBiblioteca = new VentanaBiblioteca(sesion, servicio, () -> ventanaBiblioteca = null);
    }

    private void cerrarSesion() {
        if (ventanaAdministracion != null) ventanaAdministracion.dispose();
        if (ventanaListas != null) ventanaListas.dispose();
        if (ventanaBiblioteca != null) ventanaBiblioteca.dispose();
        dispose();
        new VentanaLogin();
    }

    private void error(RuntimeException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Operacion no disponible", JOptionPane.ERROR_MESSAGE);
    }
}
