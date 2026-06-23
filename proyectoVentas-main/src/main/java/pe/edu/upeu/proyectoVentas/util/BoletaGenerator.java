package pe.edu.upeu.proyectoVentas.util;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.*;
import pe.edu.upeu.proyectoVentas.model.Cliente;
import pe.edu.upeu.proyectoVentas.model.DetalleVenta;
import pe.edu.upeu.proyectoVentas.model.Producto;
import pe.edu.upeu.proyectoVentas.model.Venta;

import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class BoletaGenerator {

    // Colores corporativos (rojo oscuro como en la imagen)
    private static final DeviceRgb COLOR_ROJO     = new DeviceRgb(180, 35, 35);
    private static final DeviceRgb COLOR_ROJO_OSC = new DeviceRgb(155, 20, 20);
    private static final DeviceRgb COLOR_AZUL_OSC = new DeviceRgb(30, 50, 80);
    private static final DeviceRgb COLOR_GRIS_CLR = new DeviceRgb(245, 245, 245);
    private static final DeviceRgb COLOR_GRIS_HDR = new DeviceRgb(44, 62, 80);

    // Datos de la empresa (fijos, como en la imagen)
    private static final String EMPRESA_NOMBRE    = "SysCenterLife S.A.C.";
    private static final String EMPRESA_RUC       = "10436319172";
    private static final String EMPRESA_DIRECCION = "Av. La Torre - Juliaca, Puno, Juliaca, Cercado";
    private static final String EMPRESA_TEL        = "Tel: 951782520";
    private static final String MONEDA             = "PEN";

    /**
     * Genera un PDF de la boleta en el directorio temporal del sistema.
     *
     * @param venta      La venta
     * @param cliente    El cliente de la venta
     * @param detalles   La lista de detalles de la venta
     * @param productoMap Mapa de productoId -> Producto para resolver nombres
     * @return File apuntando al PDF generado
     */
    public static File generarPdf(Venta venta, Cliente cliente,
                                   List<DetalleVenta> detalles,
                                   Map<Long, Producto> productoMap) throws Exception {

        File tempFile = File.createTempFile("boleta_" + venta.getId(), ".pdf");
        tempFile.deleteOnExit();

        PdfWriter writer = new PdfWriter(tempFile);
        PdfDocument pdf  = new PdfDocument(writer);
        Document doc     = new Document(pdf, PageSize.A4);
        doc.setMargins(30, 40, 40, 40);

        PdfFont fontBold  = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont fontRegular = PdfFontFactory.createFont(StandardFonts.HELVETICA);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

        // ── CABECERA: Empresa (izquierda) | Título boleta (derecha) ──────────────
        Table headerTable = new Table(UnitValue.createPercentArray(new float[]{55, 45}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(15);

        // Celda empresa
        Cell celdaEmpresa = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPadding(5);
        celdaEmpresa.add(new Paragraph(EMPRESA_NOMBRE)
                .setFont(fontBold).setFontSize(13).setFontColor(COLOR_AZUL_OSC));
        celdaEmpresa.add(new Paragraph("RUC: " + EMPRESA_RUC)
                .setFont(fontBold).setFontSize(10).setFontColor(ColorConstants.BLACK));
        celdaEmpresa.add(new Paragraph(EMPRESA_DIRECCION)
                .setFont(fontRegular).setFontSize(9).setFontColor(ColorConstants.DARK_GRAY));
        celdaEmpresa.add(new Paragraph(EMPRESA_TEL)
                .setFont(fontRegular).setFontSize(9).setFontColor(ColorConstants.DARK_GRAY));
        headerTable.addCell(celdaEmpresa);

        // Celda título boleta (con borde rojo)
        Cell celdaBoleta = new Cell()
                .setBorder(new SolidBorder(COLOR_ROJO, 2))
                .setPadding(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);
        celdaBoleta.add(new Paragraph("BOLETA DE VENTA ELECTRÓNICA")
                .setFont(fontBold).setFontSize(11).setFontColor(COLOR_ROJO));
        celdaBoleta.add(new Paragraph("R.U.C. " + EMPRESA_RUC)
                .setFont(fontBold).setFontSize(10).setFontColor(COLOR_AZUL_OSC));
        // Número de comprobante en rojo
        celdaBoleta.add(new Paragraph(formatearComprobante(venta.getComprobante()))
                .setFont(fontBold).setFontSize(11).setFontColor(COLOR_ROJO));
        celdaBoleta.add(new Paragraph("Fecha: " + venta.getFecha().format(fmt) + " | Moneda: " + MONEDA)
                .setFont(fontRegular).setFontSize(8).setFontColor(ColorConstants.DARK_GRAY));
        headerTable.addCell(celdaBoleta);

        doc.add(headerTable);

        // ── SECCIÓN: DATOS DEL CLIENTE ────────────────────────────────────────────
        doc.add(new Paragraph("DATOS DEL CLIENTE")
                .setFont(fontBold).setFontSize(10)
                .setFontColor(COLOR_AZUL_OSC)
                .setMarginBottom(4));

        Table clienteTable = new Table(UnitValue.createPercentArray(new float[]{25, 75}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(15)
                .setBorder(new SolidBorder(new DeviceRgb(220, 220, 220), 1));

        agregarFilaCliente(clienteTable, "DNI", cliente.getDni(), fontBold, fontRegular);
        agregarFilaCliente(clienteTable, "Cliente", cliente.getNombre(), fontBold, fontRegular);
        agregarFilaCliente(clienteTable, "Dirección", cliente.getDireccion(), fontBold, fontRegular);

        doc.add(clienteTable);

        // ── SECCIÓN: DETALLE ──────────────────────────────────────────────────────
        doc.add(new Paragraph("DETALLE")
                .setFont(fontBold).setFontSize(10)
                .setFontColor(COLOR_AZUL_OSC)
                .setMarginBottom(4));

        Table detalleTable = new Table(UnitValue.createPercentArray(new float[]{10, 50, 20, 20}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(15);

        // Encabezado de tabla
        String[] headers = {"CANT.", "DESCRIPCIÓN", "P. UNIT", "SUBTOTAL"};
        for (String h : headers) {
            detalleTable.addHeaderCell(new Cell()
                    .setBackgroundColor(COLOR_GRIS_HDR)
                    .setPadding(7)
                    .add(new Paragraph(h)
                            .setFont(fontBold).setFontSize(9)
                            .setFontColor(ColorConstants.WHITE)));
        }

        // Filas de detalle
        boolean odd = false;
        for (DetalleVenta det : detalles) {
            Producto prod = productoMap.get(det.getProductoId());
            String nombreProd = prod != null ? prod.getNombre() : "Producto #" + det.getProductoId();
            com.itextpdf.kernel.colors.Color bg = odd ? new DeviceRgb(249, 249, 249) : ColorConstants.WHITE;
            odd = !odd;

            detalleTable.addCell(celdaDato(String.valueOf(det.getCantidad()) + ".0", fontRegular, bg, TextAlignment.CENTER));
            detalleTable.addCell(celdaDato(nombreProd, fontRegular, bg, TextAlignment.LEFT));
            detalleTable.addCell(celdaDato(String.format("S/ %.2f", det.getPrecioUnitario()), fontRegular, bg, TextAlignment.RIGHT));
            detalleTable.addCell(celdaDato(String.format("S/ %.2f", det.getSubtotal()), fontRegular, bg, TextAlignment.RIGHT));
        }

        doc.add(detalleTable);

        // ── SECCIÓN: TOTALES ─────────────────────────────────────────────────────
        double total       = venta.getTotal();
        double igv         = total / 1.18 * 0.18;        // IGV 18%
        double opGravadas  = total - igv;
        String totalTexto  = numeroALetras(total);

        Table totalesTable = new Table(UnitValue.createPercentArray(new float[]{45, 55}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(10);

        // Columna izquierda: SON / TOTAL
        Cell celdaSon = new Cell(3, 1)
                .setBorder(Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.TOP)
                .setPadding(5);
        celdaSon.add(new Paragraph("SON:").setFont(fontBold).setFontSize(9));
        celdaSon.add(new Paragraph("TOTAL: S/ " + String.format("%.2f", total))
                .setFont(fontBold).setFontSize(10).setFontColor(COLOR_AZUL_OSC));
        totalesTable.addCell(celdaSon);

        // Columna derecha: Op. Gravadas, IGV, TOTAL
        totalesTable.addCell(celdaTotal("Op. Gravadas", String.format("S/ %.2f", opGravadas),
                fontBold, fontRegular, new DeviceRgb(240, 240, 240), ColorConstants.BLACK));
        totalesTable.addCell(celdaTotal("IGV (18%)", String.format("S/ %.2f", igv),
                fontBold, fontRegular, new DeviceRgb(240, 240, 240), ColorConstants.BLACK));
        totalesTable.addCell(celdaTotal("TOTAL", String.format("S/ %.2f", total),
                fontBold, fontBold, COLOR_ROJO, ColorConstants.WHITE));

        doc.add(totalesTable);

        // ── PIE DE PÁGINA ─────────────────────────────────────────────────────────
        doc.add(new Paragraph("Representación impresa de la BOLETA DE VENTA ELECTRÓNICA")
                .setTextAlignment(TextAlignment.CENTER)
                .setFont(fontRegular).setFontSize(9)
                .setFontColor(ColorConstants.DARK_GRAY)
                .setMarginTop(10));
        doc.add(new Paragraph("Generado el " + venta.getFecha().format(fmt))
                .setTextAlignment(TextAlignment.CENTER)
                .setFont(fontRegular).setFontSize(9)
                .setFontColor(ColorConstants.DARK_GRAY));

        doc.close();
        return tempFile;
    }

    // ── helpers ──────────────────────────────────────────────────────────────────

    private static String formatearComprobante(String comprobante) {
        // Si ya tiene formato B001-XXXXXXXX lo devuelve, si no lo formatea
        if (comprobante != null && comprobante.contains("-") && comprobante.length() > 10) {
            // BOL-<timestamp> → B001 - <número formateado>
            String[] partes = comprobante.split("-", 2);
            if (partes[0].equals("BOL")) {
                try {
                    long num = Long.parseLong(partes[1]) % 100000000L;
                    return String.format("B001 - %08d", num);
                } catch (NumberFormatException ignored) {}
            }
        }
        return comprobante != null ? comprobante : "B001 - 00000001";
    }

    private static void agregarFilaCliente(Table tabla, String etiqueta, String valor,
                                            PdfFont fontBold, PdfFont fontRegular) {
        tabla.addCell(new Cell()
                .setBackgroundColor(COLOR_GRIS_CLR)
                .setPadding(6)
                .setBorderRight(new SolidBorder(new DeviceRgb(220, 220, 220), 1))
                .add(new Paragraph(etiqueta).setFont(fontBold).setFontSize(9)));
        tabla.addCell(new Cell()
                .setPadding(6)
                .add(new Paragraph(valor != null ? valor : "").setFont(fontRegular).setFontSize(9)));
    }

    private static Cell celdaDato(String texto, PdfFont font, com.itextpdf.kernel.colors.Color bg, TextAlignment align) {
        return new Cell()
                .setBackgroundColor(bg)
                .setPadding(6)
                .add(new Paragraph(texto)
                        .setFont(font).setFontSize(9)
                        .setTextAlignment(align));
    }

    private static Cell celdaTotal(String etiqueta, String valor,
                                    PdfFont fontEtiq, PdfFont fontValor,
                                    DeviceRgb bg, com.itextpdf.kernel.colors.Color fgColor) {
        Table inner = new Table(UnitValue.createPercentArray(new float[]{60, 40}))
                .setWidth(UnitValue.createPercentValue(100));
        inner.addCell(new Cell().setBorder(Border.NO_BORDER)
                .setBackgroundColor(bg).setPadding(5)
                .add(new Paragraph(etiqueta).setFont(fontEtiq).setFontSize(9).setFontColor(fgColor)));
        inner.addCell(new Cell().setBorder(Border.NO_BORDER)
                .setBackgroundColor(bg).setPadding(5)
                .add(new Paragraph(valor).setFont(fontValor).setFontSize(9)
                        .setFontColor(fgColor).setTextAlignment(TextAlignment.RIGHT)));
        return new Cell().setBorder(Border.NO_BORDER).add(inner);
    }

    /** Conversión básica de número a letras en español */
    private static String numeroALetras(double monto) {
        long entero = (long) monto;
        long centavos = Math.round((monto - entero) * 100);
        return "SON: " + entero + " CON " + String.format("%02d", centavos) + "/100 SOLES";
    }
}
