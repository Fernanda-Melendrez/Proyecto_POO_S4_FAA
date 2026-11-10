package Archivos;

import Control.Cancion;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/** Crea documentos PDF con la biblioteca iTextPDF 5.4.1 proporcionada. */
public class GeneradorPDF {
    public File generar(Cancion cancion, File destino) throws IOException {
        if (cancion == null || destino == null) {
            throw new IllegalArgumentException("Selecciona una cancion y un archivo destino.");
        }
        Path salida = destino.toPath().toAbsolutePath().normalize();
        Path carpeta = salida.getParent();
        Files.createDirectories(carpeta);
        Path temporal = Files.createTempFile(carpeta, "letra_", ".tmp");
        Document documento = new Document(com.itextpdf.text.PageSize.A4, 47, 47, 53, 47);
        try {
            try (OutputStream flujo = Files.newOutputStream(temporal)) {
                PdfWriter.getInstance(documento, flujo);
                documento.open();
                Font encabezado = fuente(21, Font.BOLD);
                Font subtitulo = fuente(12, Font.BOLD);
                Font normal = fuente(11, Font.NORMAL);
                Font nota = fuente(9, Font.ITALIC);
                Paragraph titulo = new Paragraph(cancion.getTitulo(), encabezado);
                titulo.setAlignment(Element.ALIGN_CENTER);
                titulo.setSpacingAfter(9);
                documento.add(titulo);
                Paragraph artista = new Paragraph("Artista: " + cancion.getArtista(), subtitulo);
                artista.setAlignment(Element.ALIGN_CENTER);
                documento.add(artista);
                Paragraph album = new Paragraph("Album: " + cancion.getAlbum(), normal);
                album.setAlignment(Element.ALIGN_CENTER);
                album.setSpacingAfter(18);
                documento.add(album);
                File portada = cancion.getRutaCaratula() == null ? null : new File(cancion.getRutaCaratula());
                if (portada != null && portada.isFile()) {
                    Image imagen = Image.getInstance(portada.getAbsolutePath());
                    imagen.scaleToFit(160, 160);
                    imagen.setAlignment(Image.MIDDLE);
                    documento.add(imagen);
                } else {
                    Paragraph sinPortada = new Paragraph("Caratula no disponible", nota);
                    sinPortada.setAlignment(Element.ALIGN_CENTER);
                    documento.add(sinPortada);
                }
                Paragraph datos = new Paragraph("Clave: " + cancion.getClave()
                        + "     Genero: " + cancion.getGenero()
                        + "     Año: " + cancion.getAnio(), nota);
                datos.setSpacingBefore(12);
                datos.setSpacingAfter(16);
                documento.add(datos);
                documento.add(new Paragraph("LETRA DE LA CANCION", subtitulo));
                Paragraph letra = new Paragraph(cancion.getLetra() == null ? "" : cancion.getLetra(), normal);
                letra.setLeading(18f);
                letra.setSpacingBefore(12);
                documento.add(letra);
                documento.close();
            }
            Files.move(temporal, salida, StandardCopyOption.REPLACE_EXISTING);
            return salida.toFile();
        } catch (DocumentException ex) {
            throw new IOException("No se pudo crear el PDF: " + ex.getMessage(), ex);
        } catch (RuntimeException ex) {
            throw new IOException("Error al generar PDF: " + ex.getMessage(), ex);
        } finally {
            if (documento.isOpen()) documento.close();
            Files.deleteIfExists(temporal);
        }
    }

    private Font fuente(int tamanio, int estilo) throws DocumentException, IOException {
        BaseFont base = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        return new Font(base, tamanio, estilo);
    }

    /** Nombre sugerido seguro para Windows. */
    public File archivoPredeterminado(Cancion cancion) {
        String nombre = (cancion.getClave() + "_" + cancion.getTitulo())
                .replaceAll("[^a-zA-Z0-9_áéíóúÁÉÍÓÚñÑ-]", "_");
        return Paths.get("letras", nombre + ".pdf").toFile();
    }
}
