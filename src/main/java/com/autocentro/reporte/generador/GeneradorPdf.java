package com.autocentro.reporte.generador;

import com.autocentro.reporte.EstilosReporte;
import com.autocentro.reporte.dto.ReporteDocumento;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.util.List;

public class GeneradorPdf implements GeneradorReporte {

    @Override
    public byte[] generar(ReporteDocumento documento) {
        if (documento == null) {
            throw new IllegalArgumentException("El documento del reporte es obligatorio");
        }
        EstilosReporte estilos = EstilosReporte.INSTANCIA;
        Document pdf = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        boolean abierto = false;
        try {
            PdfWriter.getInstance(pdf, salida);
            pdf.open();
            abierto = true;

            pdf.add(new Paragraph(estilos.getNombreEmpresa(),
                    new Font(Font.HELVETICA, estilos.getTamanoTexto(), Font.BOLD, estilos.getColorPrimario())));

            Paragraph titulo = new Paragraph(texto(documento.getTitulo()),
                    new Font(Font.HELVETICA, estilos.getTamanoTitulo(), Font.BOLD, estilos.getColorPrimario()));
            titulo.setSpacingBefore(6f);
            titulo.setSpacingAfter(4f);
            pdf.add(titulo);

            if (!esVacio(documento.getSubtitulo())) {
                Paragraph subtitulo = new Paragraph(documento.getSubtitulo(),
                        new Font(Font.HELVETICA, estilos.getTamanoSubtitulo(), Font.ITALIC, estilos.getColorPrimario()));
                subtitulo.setSpacingAfter(8f);
                pdf.add(subtitulo);
            }

            Font fuenteTexto = new Font(Font.HELVETICA, estilos.getTamanoTexto());
            for (String linea : documento.getResumen()) {
                pdf.add(new Paragraph(texto(linea), fuenteTexto));
            }

            if (documento.getColumnas().isEmpty()) {
                pdf.add(new Paragraph("Sin datos para el periodo seleccionado", fuenteTexto));
            } else {
                Paragraph separacion = new Paragraph(" ", fuenteTexto);
                separacion.setSpacingAfter(4f);
                pdf.add(separacion);
                pdf.add(construirTabla(documento, estilos, fuenteTexto));
            }
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo generar el PDF", e);
        } finally {
            if (abierto) {
                pdf.close();
            }
        }
        return salida.toByteArray();
    }

    private PdfPTable construirTabla(ReporteDocumento documento, EstilosReporte estilos, Font fuenteTexto)
            throws DocumentException {
        int columnas = documento.getColumnas().size();
        PdfPTable tabla = new PdfPTable(columnas);
        tabla.setWidthPercentage(100);

        Font fuenteEncabezado = new Font(Font.HELVETICA, estilos.getTamanoTexto(), Font.BOLD, estilos.getColorPrimario());
        for (String columna : documento.getColumnas()) {
            PdfPCell celda = new PdfPCell(new Phrase(texto(columna), fuenteEncabezado));
            celda.setBackgroundColor(estilos.getColorSecundario());
            celda.setPadding(4f);
            celda.setHorizontalAlignment(Element.ALIGN_LEFT);
            tabla.addCell(celda);
        }

        for (List<String> fila : documento.getFilas()) {
            for (int i = 0; i < columnas; i++) {
                String valor = i < fila.size() ? fila.get(i) : "";
                PdfPCell celda = new PdfPCell(new Phrase(texto(valor), fuenteTexto));
                celda.setPadding(3f);
                tabla.addCell(celda);
            }
        }
        return tabla;
    }

    private static boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    @Override
    public String getContentType() {
        return "application/pdf";
    }

    @Override
    public String getExtension() {
        return "pdf";
    }
}
