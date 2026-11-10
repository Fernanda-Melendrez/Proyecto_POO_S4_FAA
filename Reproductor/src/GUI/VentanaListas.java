package GUI;

import Control.Cancion;
import Control.ReproductorMp3;
import Control.ListaReproduccion;
import Control.ServicioCatalogo;
import Control.ServicioListas;
import Control.Sesion;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Lista de reproduccion: vista para todos, edicion solo administrador. */
public class VentanaListas extends JFrame {
    private final Sesion sesion;
    private final ServicioCatalogo catalogo;
    private final ServicioListas servicio;
    private JList<String> listaNombres;
    private DefaultListModel<String> modeloListas;
    private JTable tabla;
    private DefaultTableModel modeloCanciones;
    private JComboBox<Cancion> elegirCancion;
    private JLabel aviso, detalle;
    private JButton crear, eliminar, agregar, quitar, actualizar, cerrar;
    private final ReproductorMp3 reproductor = new ReproductorMp3(this::actualizarAudio);
    private JLabel avisoAudio;

    public VentanaListas(Sesion sesion, ServicioCatalogo catalogo) {
        if (sesion == null || catalogo == null) throw new IllegalArgumentException("Debes iniciar sesion.");
        this.sesion = sesion;
        this.catalogo = catalogo;
        servicio = new ServicioListas(this, sesion, catalogo);
        setTitle("Reproductor - Listas de reproduccion");
        setSize(1060, 745);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        componentes();
        cargarListas(null);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { reproductor.detener(); }
        });
        setVisible(true);
    }

    private JLabel etiqueta(String texto, int x, int y, int ancho, int alto, int tam) {
        JLabel l = new JLabel(texto);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.PLAIN, tam));
        l.setBounds(x, y, ancho, alto);
        add(l);
        return l;
    }

    public void componentes() {
        getContentPane().setBackground(new Color(28, 30, 37));
        JLabel titulo = etiqueta("LISTAS DE REPRODUCCION", 24, 15, 700, 43, 23);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 23));
        etiqueta(sesion.esAdministrador() ? "Administrador: organiza las canciones en listas" :
                "Usuario: consulta las listas y sus canciones", 24, 65, 875, 24, 13);
        etiqueta("Listas guardadas", 24, 100, 230, 28, 15);
        etiqueta("Canciones de la lista seleccionada", 303, 100, 470, 28, 15);

        modeloListas = new DefaultListModel<>();
        listaNombres = new JList<>(modeloListas);
        listaNombres.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane areaListas = new JScrollPane(listaNombres);
        areaListas.setBounds(24, 133, 250, 354);
        listaNombres.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) cargarTabla(); });
        add(areaListas);

        String[] columnas = {"Clave", "Titulo", "Artista", "Album", "Duracion"};
        modeloCanciones = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int f, int c) { return false; }
        };
        tabla = new JTable(modeloCanciones);
        tabla.setRowHeight(29);
        tabla.setAutoCreateRowSorter(true);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) abrirDetalle();
            }
        });
        JScrollPane areaCanciones = new JScrollPane(tabla);
        areaCanciones.setBounds(303, 133, 718, 354);
        add(areaCanciones);
        detalle = etiqueta("Doble clic sobre una cancion para ver su informacion y letra.",
                303, 494, 718, 25, 12);

        crear = new JButton("Nueva lista");
        crear.setBounds(24, 527, 133, 35);
        crear.addActionListener(e -> crear());
        eliminar = new JButton("Eliminar lista");
        eliminar.setBounds(165, 527, 133, 35);
        eliminar.addActionListener(e -> eliminar());
        add(crear);
        add(eliminar);

        elegirCancion = new JComboBox<>();
        elegirCancion.setBounds(310, 527, 355, 35);
        add(elegirCancion);
        agregar = new JButton("Agregar a lista");
        agregar.setBounds(676, 527, 160, 35);
        agregar.addActionListener(e -> agregar());
        add(agregar);
        quitar = new JButton("Quitar seleccionada");
        quitar.setBounds(845, 527, 176, 35);
        quitar.addActionListener(e -> quitar());
        add(quitar);

        actualizar = new JButton("Actualizar");
        actualizar.setBounds(24, 576, 144, 35);
        actualizar.addActionListener(e -> actualizar());
        add(actualizar);
        cerrar = new JButton("Cerrar");
        cerrar.setBounds(875, 576, 146, 35);
        cerrar.addActionListener(e -> dispose());
        add(cerrar);

        aviso = etiqueta("", 185, 579, 685, 30, 12);
        aviso.setForeground(new Color(204, 216, 228));

        JButton bPlay = new JButton("Reproducir seleccionada");
        bPlay.setBounds(303, 621, 190, 33);
        bPlay.addActionListener(e -> reproducirSeleccionada());
        add(bPlay);
        JButton bPausa = new JButton("Pausar / seguir");
        bPausa.setBounds(507, 621, 153, 33);
        bPausa.addActionListener(e -> reproductor.alternarPausa());
        add(bPausa);
        JButton bStop = new JButton("Detener");
        bStop.setBounds(673, 621, 110, 33);
        bStop.addActionListener(e -> { reproductor.detener(); actualizarAudio("Reproduccion detenida."); });
        add(bStop);
        avisoAudio = etiqueta("Selecciona una cancion. Si no tiene MP3, no habra audio.",
                24, 663, 960, 22, 12);

        crear.setVisible(sesion.esAdministrador());
        eliminar.setVisible(sesion.esAdministrador());
        elegirCancion.setVisible(sesion.esAdministrador());
        agregar.setVisible(sesion.esAdministrador());
        quitar.setVisible(sesion.esAdministrador());
    }

    private String seleccionada() { return listaNombres.getSelectedValue(); }

    private void cargarListas(String conservar) {
        String nombre = conservar == null ? seleccionada() : conservar;
        modeloListas.clear();
        for (ListaReproduccion l : servicio.listar()) modeloListas.addElement(l.getNombre());
        if (nombre != null) listaNombres.setSelectedValue(nombre, true);
        if (listaNombres.getSelectedIndex() < 0 && !modeloListas.isEmpty()) listaNombres.setSelectedIndex(0);
        actualizarOpcionesCanciones();
        cargarTabla();
    }

    private void actualizarOpcionesCanciones() {
        DefaultComboBoxModel<Cancion> opciones = new DefaultComboBoxModel<>();
        for (Cancion c : catalogo.listar()) opciones.addElement(c);
        elegirCancion.setModel(opciones);
    }

    private void cargarTabla() {
        modeloCanciones.setRowCount(0);
        String nombre = seleccionada();
        if (nombre == null) {
            detalle.setText("Selecciona una lista de reproduccion.");
            return;
        }
        ArrayList<Cancion> canciones = servicio.cancionesDe(nombre);
        for (Cancion c : canciones) {
            modeloCanciones.addRow(new Object[]{c.getClave(), c.getTitulo(), c.getArtista(),
                c.getAlbum(), String.format("%d:%02d", c.getDuracionSegundos()/60, c.getDuracionSegundos()%60)});
        }
        detalle.setText(nombre + ": " + canciones.size() + " canciones. Doble clic para ver informacion y letra.");
    }

    private void actualizar() {
        try {
            catalogo.recargar();
            servicio.recargar();
            if (sesion.esAdministrador()) servicio.quitarReferenciasInexistentes();
            cargarListas(null);
            aviso.setText("Datos actualizados.");
        } catch (RuntimeException ex) { error(ex); }
    }

    private void crear() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la nueva lista:", "Nueva lista", JOptionPane.QUESTION_MESSAGE);
        if (nombre == null) return;
        try {
            servicio.crear(nombre);
            cargarListas(nombre.trim());
            aviso.setText("Lista creada correctamente.");
        } catch (RuntimeException ex) { error(ex); }
    }

    private void eliminar() {
        String nombre = seleccionada();
        if (nombre == null) { aviso.setText("Selecciona una lista."); return; }
        int aceptar = JOptionPane.showConfirmDialog(this, "¿Eliminar la lista '" + nombre + "'?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (aceptar != JOptionPane.YES_OPTION) return;
        try {
            servicio.eliminar(nombre);
            cargarListas(null);
            aviso.setText("Lista eliminada.");
        } catch (RuntimeException ex) { error(ex); }
    }

    private void agregar() {
        String nombre = seleccionada();
        Cancion cancion = (Cancion) elegirCancion.getSelectedItem();
        if (nombre == null || cancion == null) { aviso.setText("Selecciona lista y cancion."); return; }
        try {
            servicio.agregarCancion(nombre, cancion.getClave());
            cargarListas(nombre);
            aviso.setText("Cancion agregada a la lista.");
        } catch (RuntimeException ex) { error(ex); }
    }

    private void quitar() {
        String nombre = seleccionada();
        int fila = tabla.getSelectedRow();
        if (nombre == null || fila < 0) { aviso.setText("Selecciona lista y fila."); return; }
        String clave = String.valueOf(modeloCanciones.getValueAt(tabla.convertRowIndexToModel(fila), 0));
        try {
            servicio.quitarCancion(nombre, clave);
            cargarListas(nombre);
            aviso.setText("Cancion retirada de la lista.");
        } catch (RuntimeException ex) { error(ex); }
    }

    private void abrirDetalle() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        String clave = String.valueOf(modeloCanciones.getValueAt(tabla.convertRowIndexToModel(fila), 0));
        Cancion cancion = catalogo.buscar(clave);
        if (cancion != null) { reproductor.detener(); new VentanaDetalleCancion(this, cancion); }
    }

    private void reproducirSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { actualizarAudio("Selecciona una cancion dentro de la lista."); return; }
        String clave = String.valueOf(modeloCanciones.getValueAt(tabla.convertRowIndexToModel(fila), 0));
        Cancion pista = catalogo.buscar(clave);
        if (pista != null) reproductor.reproducir(pista);
    }

    private void actualizarAudio(String mensaje) {
        if (avisoAudio != null) avisoAudio.setText(mensaje);
    }

    @Override public void dispose() {
        reproductor.detener();
        super.dispose();
    }

    private void error(RuntimeException ex) {
        aviso.setText("Revisa la operacion.");
        JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo completar", JOptionPane.WARNING_MESSAGE);
    }
}
