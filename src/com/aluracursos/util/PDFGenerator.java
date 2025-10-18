package com.aluracursos.util;

import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import java.awt.*;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import com.aluracursos.model.Compra;

public class PDFGenerator {

    public static void generarFactura(String titular, double total, List<Compra> compras) {
        PDDocument documento = new PDDocument();
        PDPage pagina = new PDPage(PDRectangle.A4);
        documento.addPage(pagina);

        File archivoPDF = null;

        try {
            // Bloque de escritura del contenido
            try (PDPageContentStream contenido = new PDPageContentStream(documento, pagina)) {

                // Fondo superior azul claro
                contenido.setNonStrokingColor(new Color(173, 216, 230));
                contenido.addRect(0, 750, PDRectangle.A4.getWidth(), 50);
                contenido.fill();

                // Título principal
                contenido.beginText();
                contenido.setNonStrokingColor(Color.BLACK);
                contenido.setFont(PDType1Font.HELVETICA_BOLD, 20);
                contenido.newLineAtOffset(200, 765);
                contenido.showText("Factura de Compra");
                contenido.endText();

                // Fecha
                String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                contenido.beginText();
                contenido.setFont(PDType1Font.HELVETICA_OBLIQUE, 10);
                contenido.newLineAtOffset(450, 735);
                contenido.showText("Fecha: " + fecha);
                contenido.endText();

                // Datos del titular
                contenido.beginText();
                contenido.setFont(PDType1Font.HELVETICA_BOLD, 14);
                contenido.newLineAtOffset(70, 700);
                contenido.showText("Titular: " + titular);
                contenido.endText();

                // Encabezados
                float y = 660;
                contenido.setFont(PDType1Font.HELVETICA_BOLD, 12);
                contenido.beginText();
                contenido.newLineAtOffset(70, y);
                contenido.showText("Descripción");
                contenido.newLineAtOffset(250, 0);
                contenido.showText("Monto ($)");
                contenido.endText();

                // Línea separadora
                contenido.moveTo(70, y - 5);
                contenido.lineTo(500, y - 5);
                contenido.setLineWidth(0.8f);
                contenido.setStrokingColor(Color.DARK_GRAY);
                contenido.stroke();

                // Contenido de las compras
                y -= 25;
                contenido.setFont(PDType1Font.HELVETICA, 12);

                for (Compra compra : compras) {
                    contenido.beginText();
                    contenido.setNonStrokingColor(Color.BLACK);
                    contenido.newLineAtOffset(70, y);
                    contenido.showText(compra.getDescripcion());

                    contenido.newLineAtOffset(250, 0);
                    contenido.showText(String.format("%,.2f", compra.getMonto()));
                    contenido.endText();

                    // Línea separadora
                    contenido.moveTo(70, y - 5);
                    contenido.lineTo(500, y - 5);
                    contenido.setStrokingColor(new Color(200, 200, 200));
                    contenido.stroke();

                    y -= 20;
                }

                // Línea final
                contenido.moveTo(70, y - 5);
                contenido.lineTo(500, y - 5);
                contenido.setStrokingColor(Color.BLACK);
                contenido.stroke();

                // Total
                contenido.beginText();
                contenido.setFont(PDType1Font.HELVETICA_BOLD, 14);
                contenido.newLineAtOffset(70, y - 30);
                contenido.setNonStrokingColor(Color.BLACK);
                contenido.showText("TOTAL GENERAL: $" + String.format("%,.2f", total));
                contenido.endText();
            }

            //  Guardar PDF solo después de cerrar el stream
            File carpetaFacturas = new File("facturas");
            if (!carpetaFacturas.exists()) carpetaFacturas.mkdir();

            String nombreArchivo = "Factura_" + titular + "_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".pdf";

            archivoPDF = new File(carpetaFacturas, nombreArchivo);
            documento.save(archivoPDF);

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                documento.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Abrir el PDF
        if (archivoPDF != null && archivoPDF.exists()) {
            try {
                Desktop.getDesktop().open(archivoPDF);
                System.out.println("✅ Factura generada con éxito en: " + archivoPDF.getAbsolutePath());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
