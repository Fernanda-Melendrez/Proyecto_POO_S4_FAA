package Archivos;

import Control.Cancion;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfShading;
import com.itextpdf.text.pdf.PdfShadingPattern;
import com.itextpdf.text.pdf.PdfWriter;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Crea el PDF de una cancion con iTextPDF 5.4.1.
 *
 * Diseno de la hoja (A4):
 * - Fondo claro en toda la pagina, franja de color a la izquierda y pie de pagina.
 * - Primera pagina: encabezado con degradado, titulo, artista y album.
 * - Ficha: caratula a la izquierda y tabla de datos a la derecha.
 * - Letra: titulo de seccion y estrofas; las etiquetas [Coro], [Verse 1]... resaltadas.
 * - Si la letra ocupa varias paginas, continua debajo de un encabezado pequeno.
 */
public class GeneradorPDF {
    // Paleta del documento (la misma familia de colores que la aplicacion).
    private static final BaseColor FONDO = new BaseColor(248, 247, 252);
    private static final BaseColor OSCURO = new BaseColor(24, 22, 43);
    private static final BaseColor ACENTO = new BaseColor(108, 92, 231);
    private static final BaseColor ACENTO_CLARO = new BaseColor(196, 188, 255);
    private static final BaseColor TEXTO = new BaseColor(40, 40, 52);
    private static final BaseColor GRIS = new BaseColor(118, 118, 134);
    private static final BaseColor LINEA = new BaseColor(222, 219, 236);
    private static final BaseColor FILA = new BaseColor(239, 236, 251);

    private static final float MARGEN_IZQ = 62;
    private static final float MARGEN_DER = 50;
    private static final float MARGEN_SUP_PRIMERA = 182;
    private static final float MARGEN_SUP_SIGUIENTES = 78;
    private static final float MARGEN_INF = 62;
    private static final float ALTO_ENCABEZADO = 150;

    private Font fTitulo, fSubtitulo, fAlbum, fEtiqueta, fValor, fSeccion, fLetra, fMarca, fNota, fPie;

    public File generar(Cancion cancion, File destino) throws IOException {
        if (cancion == null || destino == null) {
            throw new IllegalArgumentException("Selecciona una canción y un archivo destino.");
        }
        Path salida = destino.toPath().toAbsolutePath().normalize();
        Path carpeta = salida.getParent();
        Files.createDirectories(carpeta);
        Path temporal = Files.createTempFile(carpeta, "letra_", ".tmp");
        Document documento = new Document(PageSize.A4, MARGEN_IZQ, MARGEN_DER,
                MARGEN_SUP_PRIMERA, MARGEN_INF);
        try {
            try (OutputStream flujo = Files.newOutputStream(temporal)) {
                crearFuentes();
                PdfWriter escritor = PdfWriter.getInstance(documento, flujo);
                escritor.setPageEvent(new DisenoPagina(cancion));
                documento.addTitle(cancion.getTitulo());
                documento.addAuthor(cancion.getArtista());
                documento.addCreator("Reproductor - Catálogo musical");
                documento.open();
                // A partir de la segunda pagina el contenido empieza mas arriba.
                documento.setMargins(MARGEN_IZQ, MARGEN_DER, MARGEN_SUP_SIGUIENTES, MARGEN_INF);

                documento.add(crearFicha(cancion));
                agregarLetra(documento, cancion);
                documento.close();
            }
            Files.move(temporal, salida, StandardCopyOption.REPLACE_EXISTING);
            return salida.toFile();
        } catch (DocumentException ex) {
            throw new IOException("No se pudo crear el PDF: " + ex.getMessage(), ex);
        } catch (RuntimeException ex) {
            throw new IOException("Error al generar el PDF: " + ex.getMessage(), ex);
        } finally {
            if (documento.isOpen()) {
                documento.close();
            }
            Files.deleteIfExists(temporal);
        }
    }

    /** Nombre sugerido para el archivo, seguro para Windows: letras/CLAVE_Titulo.pdf */
    public File archivoPredeterminado(Cancion cancion) {
        String nombre = (cancion.getClave() + "_" + cancion.getTitulo())
                .replaceAll("[^a-zA-Z0-9_áéíóúÁÉÍÓÚñÑ-]", "_");
        return Paths.get("letras", nombre + ".pdf").toFile();
    }

    /** Abre (o manda a imprimir) un PDF ya creado con la aplicacion del sistema. */
    public void abrirConSistema(File pdf, boolean imprimir) throws IOException {
        if (!Desktop.isDesktopSupported()) {
            throw new IOException("Este equipo no permite abrir PDF automáticamente. Usa Guardar PDF.");
        }
        Desktop escritorio = Desktop.getDesktop();
        Desktop.Action accion = imprimir ? Desktop.Action.PRINT : Desktop.Action.OPEN;
        if (!escritorio.isSupported(accion)) {
            throw new IOException("No hay una aplicación compatible para esta acción. Usa Guardar PDF.");
        }
        if (imprimir) {
            escritorio.print(pdf);
        } else {
            escritorio.open(pdf);
        }
    }

    // ------------------------------------------------------------------ contenido

    private void crearFuentes() throws DocumentException, IOException {
        BaseFont normal = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        BaseFont negrita = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        BaseFont cursiva = BaseFont.createFont(BaseFont.HELVETICA_OBLIQUE, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        fTitulo = new Font(negrita, 26, Font.NORMAL, BaseColor.WHITE);
        fSubtitulo = new Font(negrita, 13, Font.NORMAL, ACENTO_CLARO);
        fAlbum = new Font(normal, 11, Font.NORMAL, new BaseColor(225, 222, 245));
        fEtiqueta = new Font(negrita, 9, Font.NORMAL, GRIS);
        fValor = new Font(normal, 11.5f, Font.NORMAL, TEXTO);
        fSeccion = new Font(negrita, 13, Font.NORMAL, OSCURO);
        fLetra = new Font(normal, 11, Font.NORMAL, TEXTO);
        fMarca = new Font(negrita, 10, Font.NORMAL, ACENTO);
        fNota = new Font(cursiva, 9.5f, Font.NORMAL, GRIS);
        fPie = new Font(normal, 8.5f, Font.NORMAL, GRIS);
    }

    /** Tabla de dos columnas: caratula | datos de la cancion. */
    private PdfPTable crearFicha(Cancion c) throws DocumentException {
        PdfPTable ficha = new PdfPTable(2);
        ficha.setWidthPercentage(100);
        ficha.setWidths(new float[]{36f, 64f});
        ficha.setSpacingAfter(22);

        PdfPCell celdaImagen = new PdfPCell();
        celdaImagen.setBorder(Rectangle.NO_BORDER);
        celdaImagen.setPadding(0);
        celdaImagen.setVerticalAlignment(Element.ALIGN_TOP);
        Image portada = cargarPortada(c.getRutaCaratula());
        if (portada != null) {
            portada.scaleToFit(168, 168);
            portada.setBorder(Rectangle.BOX);
            portada.setBorderWidth(3f);
            portada.setBorderColor(BaseColor.WHITE);
            celdaImagen.addElement(portada);
        } else {
            Paragraph sinPortada = new Paragraph("Carátula no disponible", fNota);
            celdaImagen.addElement(sinPortada);
        }
        ficha.addCell(celdaImagen);

        // Matriz etiqueta/valor: cada fila de la matriz es un renglon de la tabla.
        String[][] datos = {
            {"CLAVE", c.getClave()},
            {"ÁLBUM", c.getAlbum()},
            {"ARTISTA", c.getArtista()},
            {"GÉNERO", c.getGenero()},
            {"AÑO", String.valueOf(c.getAnio())},
            {"DURACIÓN", c.getDuracionTexto()}
        };
        PdfPTable tablaDatos = new PdfPTable(2);
        tablaDatos.setWidthPercentage(100);
        tablaDatos.setWidths(new float[]{32f, 68f});
        for (int i = 0; i < datos.length; i++) {
            BaseColor fondoFila = (i % 2 == 0) ? FILA : BaseColor.WHITE;
            tablaDatos.addCell(celdaDato(datos[i][0], fEtiqueta, fondoFila));
            tablaDatos.addCell(celdaDato(datos[i][1], fValor, fondoFila));
        }
        PdfPCell celdaDatos = new PdfPCell(tablaDatos);
        celdaDatos.setBorder(Rectangle.NO_BORDER);
        celdaDatos.setPaddingLeft(14);
        celdaDatos.setPaddingTop(4);
        ficha.addCell(celdaDatos);
        return ficha;
    }

    private PdfPCell celdaDato(String texto, Font fuente, BaseColor fondo) {
        PdfPCell celda = new PdfPCell(new Phrase(texto == null ? "" : texto, fuente));
        celda.setBackgroundColor(fondo);
        celda.setBorder(Rectangle.BOTTOM);
        celda.setBorderColor(LINEA);
        celda.setPaddingTop(8);
        celda.setPaddingBottom(9);
        celda.setPaddingLeft(10);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return celda;
    }

    private Image cargarPortada(String ruta) {
        File archivo = GestorCaratulas.resolver(ruta);
        if (archivo == null || !archivo.isFile()) {
            return null;
        }
        try {
            return Image.getInstance(archivo.getAbsolutePath());
        } catch (IOException | DocumentException | RuntimeException ex) {
            return null;
        }
    }

    /** Titulo de seccion y la letra renglon por renglon, para que fluya entre paginas. */
    private void agregarLetra(Document documento, Cancion c) throws DocumentException {
        Paragraph seccion = new Paragraph("LETRA DE LA CANCIÓN", fSeccion);
        seccion.setSpacingAfter(4);
        documento.add(seccion);
        PdfPTable subrayado = new PdfPTable(1);
        subrayado.setHorizontalAlignment(Element.ALIGN_LEFT);
        subrayado.setTotalWidth(70);
        subrayado.setLockedWidth(true);
        PdfPCell linea = new PdfPCell();
        linea.setFixedHeight(3);
        linea.setBorder(Rectangle.NO_BORDER);
        linea.setBackgroundColor(ACENTO);
        subrayado.addCell(linea);
        subrayado.setSpacingAfter(14);
        documento.add(subrayado);

        String letra = c.getLetra() == null ? "" : c.getLetra().replace("\r", "");
        String[] renglones = letra.split("\n");
        for (int i = 0; i < renglones.length; i++) {
            String renglon = renglones[i].trim();
            Paragraph parrafo;
            if (renglon.isEmpty()) {
                parrafo = new Paragraph(" ", fLetra);
                parrafo.setLeading(8);
            } else if (renglon.startsWith("[") && renglon.endsWith("]")) {
                parrafo = new Paragraph(renglon.toUpperCase(), fMarca);
                parrafo.setSpacingBefore(4);
                parrafo.setLeading(16);
            } else {
                parrafo = new Paragraph(renglon, fLetra);
                parrafo.setLeading(16.5f);
            }
            parrafo.setIndentationLeft(4);
            documento.add(parrafo);
        }
    }

    // ------------------------------------------------------------------ fondo y encabezados

    /** Dibuja fondo, encabezado y pie en cada pagina (debajo del texto). */
    private class DisenoPagina extends PdfPageEventHelper {
        private final Cancion cancion;
        private final String fecha;

        DisenoPagina(Cancion cancion) {
            this.cancion = cancion;
            this.fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }

        @Override
        public void onEndPage(PdfWriter escritor, Document documento) {
            Rectangle hoja = documento.getPageSize();
            float ancho = hoja.getWidth();
            float alto = hoja.getHeight();
            PdfContentByte fondo = escritor.getDirectContentUnder();

            // Fondo solido de la hoja.
            fondo.saveState();
            fondo.setColorFill(FONDO);
            fondo.rectangle(0, 0, ancho, alto);
            fondo.fill();
            // Franja vertical de acento a la izquierda.
            fondo.setColorFill(ACENTO);
            fondo.rectangle(0, 0, 14, alto);
            fondo.fill();
            fondo.restoreState();

            PdfContentByte frente = escritor.getDirectContent();
            if (escritor.getPageNumber() == 1) {
                dibujarEncabezadoPrincipal(escritor, fondo, frente, ancho, alto);
            } else {
                dibujarEncabezadoContinuacion(frente, ancho, alto);
            }
            dibujarPie(frente, ancho, escritor.getPageNumber());
        }

        private void dibujarEncabezadoPrincipal(PdfWriter escritor, PdfContentByte fondo,
                PdfContentByte frente, float ancho, float alto) {
            float base = alto - ALTO_ENCABEZADO;
            // Degradado horizontal de oscuro a acento.
            PdfShading degradado = PdfShading.simpleAxial(escritor, 14, base, ancho, base,
                    OSCURO, ACENTO);
            PdfShadingPattern patron = new PdfShadingPattern(degradado);
            fondo.saveState();
            fondo.setShadingFill(patron);
            fondo.rectangle(14, base, ancho - 14, ALTO_ENCABEZADO);
            fondo.fill();
            fondo.restoreState();

            float izquierda = MARGEN_IZQ;
            float derecha = ancho - MARGEN_DER;
            try {
                ColumnText columna = new ColumnText(frente);
                columna.setSimpleColumn(izquierda, base + 18, derecha, alto - 30);
                Paragraph etiqueta = new Paragraph("FICHA DE CANCIÓN", new Font(fPie.getBaseFont(),
                        8.5f, Font.NORMAL, ACENTO_CLARO));
                etiqueta.setSpacingAfter(4);
                columna.addElement(etiqueta);
                Paragraph titulo = new Paragraph(cancion.getTitulo(), fTitulo);
                titulo.setLeading(29);
                columna.addElement(titulo);
                Paragraph artista = new Paragraph(cancion.getArtista(), fSubtitulo);
                artista.setSpacingBefore(4);
                columna.addElement(artista);
                columna.addElement(new Paragraph(cancion.getAlbum() + "  ·  " + cancion.getAnio(), fAlbum));
                columna.go();
            } catch (DocumentException ex) {
                // Si el encabezado no cabe, el resto del documento sigue siendo valido.
            }
        }

        private void dibujarEncabezadoContinuacion(PdfContentByte frente, float ancho, float alto) {
            Phrase texto = new Phrase();
            texto.add(new Chunk(cancion.getTitulo(), fMarca));
            texto.add(new Chunk("   ·   " + cancion.getArtista() + "  (continuación)", fPie));
            ColumnText.showTextAligned(frente, Element.ALIGN_LEFT, texto, MARGEN_IZQ, alto - 44, 0);
            frente.saveState();
            frente.setColorStroke(LINEA);
            frente.setLineWidth(0.8f);
            frente.moveTo(MARGEN_IZQ, alto - 54);
            frente.lineTo(ancho - MARGEN_DER, alto - 54);
            frente.stroke();
            frente.restoreState();
        }

        private void dibujarPie(PdfContentByte frente, float ancho, int pagina) {
            frente.saveState();
            frente.setColorStroke(LINEA);
            frente.setLineWidth(0.8f);
            frente.moveTo(MARGEN_IZQ, 44);
            frente.lineTo(ancho - MARGEN_DER, 44);
            frente.stroke();
            frente.restoreState();
            ColumnText.showTextAligned(frente, Element.ALIGN_LEFT,
                    new Phrase("Reproductor · Catálogo musical   |   Clave " + cancion.getClave()
                            + "   |   " + fecha, fPie), MARGEN_IZQ, 30, 0);
            ColumnText.showTextAligned(frente, Element.ALIGN_RIGHT,
                    new Phrase("Página " + pagina, fPie), ancho - MARGEN_DER, 30, 0);
        }
    }
}
