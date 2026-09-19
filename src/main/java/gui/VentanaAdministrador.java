package gui;

import control.AdministradorCanciones;
import modelo.Cancion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaAdministrador extends JFrame {
    private AdministradorCanciones admin;
    private JTextField txtClave, txtTitulo, txtGenero, txtArtista, txtAnio, txtAlbum, txtDuracion, txtCaratula, txtPdf;
    private JTable tablaCanciones;
    private DefaultTableModel modeloTabla;

    public VentanaAdministrador(AdministradorCanciones admin) {
        this.admin = admin;
        setTitle("Administrador de Canciones - Reproductor");
        setSize(860, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JLabel lblClave = new JLabel("Clave:");
        lblClave.setBounds(20, 20, 80, 25);
        add(lblClave);
        txtClave = new JTextField();
        txtClave.setBounds(100, 20, 150, 25);
        add(txtClave);

        JLabel lblTitulo = new JLabel("Título:");
        lblTitulo.setBounds(20, 60, 80, 25);
        add(lblTitulo);
        txtTitulo = new JTextField();
        txtTitulo.setBounds(100, 60, 150, 25);
        add(txtTitulo);

        JLabel lblGenero = new JLabel("Género:");
        lblGenero.setBounds(20, 100, 80, 25);
        add(lblGenero);
        txtGenero = new JTextField();
        txtGenero.setBounds(100, 100, 150, 25);
        add(txtGenero);

        JLabel lblArtista = new JLabel("Artista:");
        lblArtista.setBounds(20, 140, 80, 25);
        add(lblArtista);
        txtArtista = new JTextField();
        txtArtista.setBounds(100, 140, 150, 25);
        add(txtArtista);

        JLabel lblAnio = new JLabel("Año:");
        lblAnio.setBounds(20, 180, 80, 25);
        add(lblAnio);
        txtAnio = new JTextField();
        txtAnio.setBounds(100, 180, 150, 25);
        add(txtAnio);

        JLabel lblAlbum = new JLabel("Álbum:");
        lblAlbum.setBounds(20, 220, 80, 25);
        add(lblAlbum);
        txtAlbum = new JTextField();
        txtAlbum.setBounds(100, 220, 150, 25);
        add(txtAlbum);

        JLabel lblDuracion = new JLabel("Duración:");
        lblDuracion.setBounds(20, 260, 80, 25);
        add(lblDuracion);
        txtDuracion = new JTextField();
        txtDuracion.setBounds(100, 260, 150, 25);
        add(txtDuracion);

        // Carátula e Imagen
        JLabel lblCaratula = new JLabel("Carátula (Img):");
        lblCaratula.setBounds(20, 300, 90, 25);
        add(lblCaratula);
        txtCaratula = new JTextField();
        txtCaratula.setBounds(115, 300, 115, 25);
        add(txtCaratula);

        JButton btnExaminarImg = new JButton("...");
        btnExaminarImg.setBounds(235, 300, 30, 25);
        add(btnExaminarImg);

        JLabel lblPdf = new JLabel("Letra (PDF):");
        lblPdf.setBounds(20, 340, 80, 25);
        add(lblPdf);
        txtPdf = new JTextField();
        txtPdf.setBounds(100, 340, 150, 25);
        add(txtPdf);

        JButton btnAgregar = new JButton("Agregar");
        btnAgregar.setBounds(20, 390, 100, 30);
        add(btnAgregar);

        JButton btnModificar = new JButton("Modificar");
        btnModificar.setBounds(130, 390, 100, 30);
        add(btnModificar);

        JButton btnConsultar = new JButton("Consultar");
        btnConsultar.setBounds(20, 430, 100, 30);
        add(btnConsultar);

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBounds(130, 430, 100, 30);
        add(btnEliminar);

        modeloTabla = new DefaultTableModel(new String[]{"Clave", "Título", "Artista", "Álbum", "Año", "Duración"}, 0);
        tablaCanciones = new JTable(modeloTabla);
        JScrollPane scrollPane = new JScrollPane(tablaCanciones);
        scrollPane.setBounds(280, 20, 550, 440);
        add(scrollPane);

        // Evento Botón Examinar Imagen
        btnExaminarImg.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser selector = new JFileChooser();
                selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos de Imagen (JPG, PNG)", "jpg", "png", "jpeg"));
                
                int resultado = selector.showOpenDialog(null);
                if (resultado == JFileChooser.APPROVE_OPTION) {
                    String rutaImagen = selector.getSelectedFile().getAbsolutePath();
                    txtCaratula.setText(rutaImagen);
                }
            }
        });

        // Evento Botón Agregar
        btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String clave = txtClave.getText();
                    String titulo = txtTitulo.getText();
                    String genero = txtGenero.getText();
                    String artista = txtArtista.getText();
                    int anio = Integer.parseInt(txtAnio.getText());
                    String album = txtAlbum.getText();
                    String duracion = txtDuracion.getText();
                    String caratula = txtCaratula.getText();
                    String pdf = txtPdf.getText();

                    if(clave.isEmpty() || titulo.isEmpty() || artista.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Hay campos obligatorios vacíos.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    Cancion nueva = new Cancion(clave, titulo, genero, artista, anio, album, duracion, caratula, pdf);
                    boolean agregado = admin.agregarCancion(nueva);

                    if (agregado) {
                        actualizarTabla();
                        JOptionPane.showMessageDialog(null, "Canción agregada y ordenada con éxito.");
                        limpiarCampos();
                    } else {
                        JOptionPane.showMessageDialog(null, "La clave de la canción ya existe.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "El año debe ser un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Evento Botón Consultar
        btnConsultar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String clave = txtClave.getText();
                Cancion c = admin.consultarCancion(clave);
                if (c != null) {
                    txtTitulo.setText(c.getTitulo());
                    txtGenero.setText(c.getGenero());
                    txtArtista.setText(c.getArtista());
                    txtAnio.setText(String.valueOf(c.getAnio()));
                    txtAlbum.setText(c.getAlbum());
                    txtDuracion.setText(c.getDuracion());
                    txtCaratula.setText(c.getRutaImagenCaratula());
                    txtPdf.setText(c.getRutaPdfLetra());
                } else {
                    JOptionPane.showMessageDialog(null, "Canción no encontrada.", "Aviso", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Evento Botón Modificar
        btnModificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String clave = txtClave.getText();
                    boolean modificado = admin.modificarCancion(
                        clave,
                        txtTitulo.getText(),
                        txtGenero.getText(),
                        txtArtista.getText(),
                        Integer.parseInt(txtAnio.getText()),
                        txtAlbum.getText(),
                        txtDuracion.getText(),
                        txtCaratula.getText(),
                        txtPdf.getText()
                    );

                    if (modificado) {
                        actualizarTabla();
                        JOptionPane.showMessageDialog(null, "Canción modificada correctamente.");
                    } else {
                        JOptionPane.showMessageDialog(null, "No se encontró una canción con esa clave.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Verifique que el año sea numérico.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String clave = txtClave.getText();
                boolean eliminado = admin.eliminarCancion(clave);
                if (eliminado) {
                    actualizarTabla();
                    limpiarCampos();
                    JOptionPane.showMessageDialog(null, "Canción eliminada exitosamente.");
                } else {
                    JOptionPane.showMessageDialog(null, "No se pudo eliminar, clave no encontrada.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        for (Cancion c : admin.getListaCanciones()) {
            modeloTabla.addRow(new Object[]{
                c.getClave(),
                c.getTitulo(),
                c.getArtista(),
                c.getAlbum(),
                c.getAnio(),
                c.getDuracion()
            });
        }
    }

    private void limpiarCampos() {
        txtClave.setText("");
        txtTitulo.setText("");
        txtGenero.setText("");
        txtArtista.setText("");
        txtAnio.setText("");
        txtAlbum.setText("");
        txtDuracion.setText("");
        txtCaratula.setText("");
        txtPdf.setText("");
    }
}