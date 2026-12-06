package GUI;

import Control.Cancion;
import Control.ServicioCatalogo;
import Control.ServicioListas;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 * Listas de canciones (agrupaciones, sin reproduccion).
 * Todos los usuarios consultan; solo el administrador crea, renombra,
 * elimina y cambia el contenido. Los permisos tambien se revisan en Control.
 */
public class VentanaListas extends JFrame {
    private static final String[] COLUMNAS = {"Clave", "Título", "Artista", "Álbum", "Duración"};

    private final ServicioCatalogo catalogo;
    private final ServicioListas servicio;
    private PanelFondo fondo;
    private JList<String> lstNombres;
    private String[] nombres = new String[0];
    private JTable tabla;
    private DefaultTableModel modelo;
    private Cancion[] filasActuales = new Cancion[0];
    private JComboBox<Cancion> cCanciones;
    private JLabel lListaActual, lAviso;
    private BotonRedondeado bCrear, bRenombrar, bEliminar, bAgregar, bQuitar, bDetalle, bActualizar, bCerrar;
    private boolean cargando = false;

    public VentanaListas(ServicioCatalogo catalogo) {
        if (catalogo == null) {
            throw new IllegalArgumentException("Debes iniciar sesión.");
        }
        this.catalogo = catalogo;
        this.servicio = new ServicioListas(catalogo.getSesion(), catalogo);
        setTitle("Reproductor - Listas de canciones");
        setSize(1070, 700);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        fondo = new PanelFondo(PanelFondo.FONDO);
        setContentPane(fondo);
        componentes();
        eventos();
        cargarListas(null);
        setVisible(true);
    }

    public void componentes() {
        JLabel titulo = Estilo.titulo("Listas de canciones", new Icono("lista", 26, Estilo.ACENTO_CLARO));
        titulo.setBounds(24, 16, 600, 40);
        fondo.add(titulo);
        String descripcion = servicio.esAdministrador()
                ? "Administrador: crea listas y organiza las canciones del catálogo."
                : "Usuario: consulta las listas y sus canciones.";
        JLabel subtitulo = Estilo.etiqueta(descripcion, Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
        subtitulo.setBounds(26, 56, 700, 22);
        fondo.add(subtitulo);

        // Tarjeta izquierda: nombres de las listas
        PanelFondo tarjeta = new PanelFondo(PanelFondo.TARJETA);
        tarjeta.setBounds(24, 92, 262, 470);
        fondo.add(tarjeta);
        JLabel lListas = Estilo.etiqueta("Listas guardadas", Estilo.SUBTITULO, Estilo.TEXTO);
        lListas.setBounds(16, 12, 230, 26);
        tarjeta.add(lListas);
        lstNombres = new JList<String>();
        lstNombres.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstNombres.setBackground(Estilo.PANEL);
        lstNombres.setForeground(Estilo.TEXTO);
        lstNombres.setSelectionBackground(Estilo.SELECCION);
        lstNombres.setSelectionForeground(Estilo.TEXTO);
        lstNombres.setFont(Estilo.NORMAL);
        lstNombres.setFixedCellHeight(34);
        lstNombres.setCellRenderer(new RenderLista());
        JScrollPane scrollListas = Estilo.desplazable(lstNombres);
        scrollListas.setBounds(16, 44, 230, 266);
        tarjeta.add(scrollListas);
        bCrear = Estilo.boton("Nueva lista", "agregar", BotonRedondeado.PRIMARIO);
        bCrear.setBounds(16, 322, 230, 36);
        tarjeta.add(bCrear);
        bRenombrar = Estilo.boton("Renombrar lista", "editar", BotonRedondeado.SECUNDARIO);
        bRenombrar.setBounds(16, 368, 230, 36);
        tarjeta.add(bRenombrar);
        bEliminar = Estilo.boton("Eliminar lista", "eliminar", BotonRedondeado.PELIGRO);
        bEliminar.setBounds(16, 414, 230, 36);
        tarjeta.add(bEliminar);

        // Zona derecha: canciones de la lista elegida
        lListaActual = Estilo.etiqueta("", Estilo.SUBTITULO, Estilo.TEXTO);
        lListaActual.setIcon(new Icono("musica", 16, Estilo.ACENTO_CLARO));
        lListaActual.setBounds(304, 96, 730, 26);
        fondo.add(lListaActual);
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
        scrollTabla.setBounds(304, 128, 730, 360);
        fondo.add(scrollTabla);

        cCanciones = Estilo.combo();
        cCanciones.setBounds(304, 504, 356, 40);
        fondo.add(cCanciones);
        bAgregar = Estilo.boton("Agregar a la lista", "agregar", BotonRedondeado.PRIMARIO);
        bAgregar.setBounds(672, 504, 178, 40);
        fondo.add(bAgregar);
        bQuitar = Estilo.boton("Quitar canción", "quitar", BotonRedondeado.PELIGRO);
        bQuitar.setBounds(862, 504, 172, 40);
        fondo.add(bQuitar);

        bDetalle = Estilo.boton("Ver detalle", "ver", BotonRedondeado.SECUNDARIO);
        bDetalle.setBounds(24, 590, 150, 42);
        fondo.add(bDetalle);
        bActualizar = Estilo.boton("Actualizar", "actualizar", BotonRedondeado.SECUNDARIO);
        bActualizar.setBounds(186, 590, 150, 42);
        fondo.add(bActualizar);
        lAviso = Estilo.etiqueta("Doble clic sobre una canción para ver su información y letra.",
                Estilo.NORMAL, Estilo.TEXTO_SECUNDARIO);
        lAviso.setBounds(352, 598, 520, 26);
        fondo.add(lAviso);
        bCerrar = Estilo.boton("Cerrar", "cerrar", BotonRedondeado.SECUNDARIO);
        bCerrar.setBounds(884, 590, 150, 42);
        fondo.add(bCerrar);

        boolean administrador = servicio.esAdministrador();
        bCrear.setVisible(administrador);
        bRenombrar.setVisible(administrador);
        bEliminar.setVisible(administrador);
        cCanciones.setVisible(administrador);
        bAgregar.setVisible(administrador);
        bQuitar.setVisible(administrador);
    }

    private void eventos() {
        lstNombres.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && !cargando) {
                    cargarTabla();
                }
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
        bCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                crear();
            }
        });
        bRenombrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                renombrar();
            }
        });
        bEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminar();
            }
        });
        bAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregar();
            }
        });
        bQuitar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                quitar();
            }
        });
        bDetalle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirDetalle();
            }
        });
        bActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizar();
            }
        });
        bCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    // ================================================================ mostrar informacion

    private String seleccionada() {
        int indice = lstNombres.getSelectedIndex();
        if (indice < 0 || indice >= nombres.length) {
            return null;
        }
        return nombres[indice];
    }

    /** Llena la lista de nombres y conserva (o elige) la lista indicada. */
    private void cargarListas(String conservar) {
        String elegir = conservar == null ? seleccionada() : conservar;
        cargando = true;
        nombres = servicio.nombres();
        lstNombres.setListData(nombres);
        int indice = -1;
        for (int i = 0; i < nombres.length; i++) {
            if (elegir != null && nombres[i].equalsIgnoreCase(elegir)) {
                indice = i;
            }
        }
        if (indice < 0 && nombres.length > 0) {
            indice = 0;
        }
        if (indice >= 0) {
            lstNombres.setSelectedIndex(indice);
        }
        cargando = false;
        llenarOpcionesCanciones();
        cargarTabla();
    }

    private void llenarOpcionesCanciones() {
        cCanciones.removeAllItems();
        Cancion[] canciones = catalogo.listar();
        for (int i = 0; i < canciones.length; i++) {
            cCanciones.addItem(canciones[i]);
        }
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        String nombre = seleccionada();
        if (nombre == null) {
            filasActuales = new Cancion[0];
            lListaActual.setText(nombres.length == 0 ? "Aún no hay listas guardadas" : "Selecciona una lista");
            return;
        }
        filasActuales = servicio.cancionesDe(nombre);
        for (int i = 0; i < filasActuales.length; i++) {
            Cancion c = filasActuales[i];
            Object[] fila = {c.getClave(), c.getTitulo(), c.getArtista(), c.getAlbum(), c.getDuracionTexto()};
            modelo.addRow(fila);
        }
        String cantidad = filasActuales.length == 1 ? "1 canción" : filasActuales.length + " canciones";
        lListaActual.setText(nombre + "   ·   " + cantidad);
    }

    private void aviso(String texto, boolean esError) {
        lAviso.setText(texto);
        lAviso.setForeground(esError ? Estilo.ERROR : Estilo.EXITO);
    }

    // ================================================================ operaciones (delegadas a Control)

    private void crear() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la nueva lista:",
                "Nueva lista", JOptionPane.QUESTION_MESSAGE);
        if (nombre == null) {
            return;
        }
        try {
            servicio.crear(nombre);
            cargarListas(nombre.trim());
            aviso("Lista creada correctamente.", false);
            Estilo.informar(this, "Listas", "Lista creada correctamente.");
        } catch (RuntimeException ex) {
            aviso("No se pudo crear la lista.", true);
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    private void renombrar() {
        String actual = seleccionada();
        if (actual == null) {
            Estilo.advertir(this, "Renombrar lista", "Selecciona la lista que deseas renombrar.");
            return;
        }
        String nuevo = (String) JOptionPane.showInputDialog(this, "Nuevo nombre para \"" + actual + "\":",
                "Renombrar lista", JOptionPane.QUESTION_MESSAGE, null, null, actual);
        if (nuevo == null) {
            return;
        }
        try {
            servicio.renombrar(actual, nuevo);
            cargarListas(nuevo.trim());
            aviso("Lista renombrada correctamente.", false);
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    private void eliminar() {
        String nombre = seleccionada();
        if (nombre == null) {
            Estilo.advertir(this, "Eliminar lista", "Selecciona la lista que deseas eliminar.");
            return;
        }
        if (!Estilo.confirmar(this, "Confirmar eliminación", "¿Eliminar la lista \"" + nombre + "\"?\n"
                + "Las canciones seguirán en el catálogo.")) {
            return;
        }
        try {
            servicio.eliminar(nombre);
            cargarListas(null);
            aviso("Lista eliminada.", false);
            Estilo.informar(this, "Listas", "Lista eliminada correctamente.");
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    private void agregar() {
        String nombre = seleccionada();
        Cancion cancion = (Cancion) cCanciones.getSelectedItem();
        if (nombre == null || cancion == null) {
            Estilo.advertir(this, "Agregar canción", "Selecciona una lista y una canción.");
            return;
        }
        try {
            servicio.agregarCancion(nombre, cancion.getClave());
            cargarListas(nombre);
            aviso("\"" + cancion.getTitulo() + "\" se agregó a la lista.", false);
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    private void quitar() {
        String nombre = seleccionada();
        int fila = tabla.getSelectedRow();
        if (nombre == null || fila < 0 || fila >= filasActuales.length) {
            Estilo.advertir(this, "Quitar canción", "Selecciona en la tabla la canción que deseas quitar.");
            return;
        }
        Cancion cancion = filasActuales[fila];
        if (!Estilo.confirmar(this, "Confirmar", "¿Quitar \"" + cancion.getTitulo() + "\" de la lista \""
                + nombre + "\"?")) {
            return;
        }
        try {
            servicio.quitarCancion(nombre, cancion.getClave());
            cargarListas(nombre);
            aviso("Canción retirada de la lista.", false);
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    private void abrirDetalle() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= filasActuales.length) {
            Estilo.informar(this, "Ver detalle", "Selecciona una canción de la lista.");
            return;
        }
        Cancion cancion = catalogo.buscar(filasActuales[fila].getClave());
        if (cancion != null) {
            new VentanaDetalleCancion(this, catalogo, cancion);
        }
    }

    private void actualizar() {
        try {
            catalogo.recargar();
            servicio.recargar();
            int retiradas = 0;
            if (servicio.esAdministrador()) {
                retiradas = servicio.quitarReferenciasInexistentes();
            }
            cargarListas(null);
            if (retiradas > 0) {
                aviso("Datos actualizados. Se quitaron " + retiradas + " referencia(s) a canciones eliminadas.", false);
            } else {
                aviso("Datos actualizados.", false);
            }
        } catch (RuntimeException ex) {
            Estilo.mostrarExcepcion(this, ex);
        }
    }

    /** Dibuja cada nombre de lista con un icono y margen interno. */
    private static class RenderLista extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean seleccionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, false);
            setIcon(new Icono("lista", 14, seleccionado ? Estilo.TEXTO : Estilo.ACENTO_CLARO));
            setIconTextGap(10);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
            return this;
        }
    }
}
