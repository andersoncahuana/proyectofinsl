package pe.edu.upeu.proyectoVentas.controller;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pe.edu.upeu.proyectoVentas.components.comprob.ComprobantePdfService;
import pe.edu.upeu.proyectoVentas.components.comprob.ComprobanteView;
import pe.edu.upeu.proyectoVentas.dto.comprobante.Comprobante;
import pe.edu.upeu.proyectoVentas.dto.comprobante.ItemComprobante;
import pe.edu.upeu.proyectoVentas.model.Cliente;
import pe.edu.upeu.proyectoVentas.model.DetalleVenta;
import pe.edu.upeu.proyectoVentas.model.Producto;
import pe.edu.upeu.proyectoVentas.model.Venta;
import pe.edu.upeu.proyectoVentas.service.IClienteService;
import pe.edu.upeu.proyectoVentas.service.IProductoService;
import pe.edu.upeu.proyectoVentas.service.IVentaService;

import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ComprobanteController {

    @FXML private ScrollPane scrollPane;
    @FXML private Button btnExportarPdf;
    @FXML private Button btnImprimir;
    @FXML private Button btnCerrar;

    private final ComprobantePdfService pdfService = new ComprobantePdfService();
    private final IVentaService ventaService;
    private final IClienteService clienteService;
    private final IProductoService productoService;

    private VBox vistaActual;
    private Comprobante boletaActual;

    public ComprobanteController(IVentaService ventaService, IClienteService clienteService, IProductoService productoService) {
        this.ventaService = ventaService;
        this.clienteService = clienteService;
        this.productoService = productoService;
    }

    @FXML
    public void initialize() {
        btnExportarPdf.setDisable(true);
        btnImprimir.setDisable(true);
    }

    public void setVenta(Venta venta) {
        try {
            Cliente cliente = clienteService.buscarPorId(venta.getClienteId())
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
            List<DetalleVenta> detalles = ventaService.listarDetallesPorVentaId(venta.getId());

            Comprobante c = new Comprobante();
            c.setRucEmisor("10436319172");
            c.setRazonSocial("NOVA S.A.C.");
            c.setDireccion("Av. La Torre - Juliaca, Puno, Juliaca, Cercado");
            c.setUbigeo("Puno - Juliaca");
            c.setTelefono("928581934");

            c.setTipoDocumento("BOLETA DE VENTA");
            String comp = venta.getComprobante();
            if (comp != null && comp.contains("-")) {
                String[] parts = comp.split("-");
                c.setSerie(parts[0]);
                c.setNumero(parts[1]);
            } else {
                c.setSerie("B001");
                c.setNumero(comp != null ? comp : String.valueOf(venta.getId()));
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            c.setFechaEmision(venta.getFecha().format(formatter));
            c.setMoneda("PEN");

            c.setTipoDocCliente("DNI");
            c.setNroDocCliente(cliente.getDni());
            c.setNombreCliente(cliente.getNombre());
            c.setDireccionCliente(cliente.getDireccion() != null ? cliente.getDireccion() : "-");

            List<ItemComprobante> items = new ArrayList<>();
            for (DetalleVenta d : detalles) {
                String name = productoService.buscarPorId(d.getProductoId())
                        .map(Producto::getNombre)
                        .orElse("Producto #" + d.getProductoId());
                items.add(new ItemComprobante(
                        name,
                        d.getCantidad().doubleValue(),
                        BigDecimal.valueOf(d.getPrecioUnitario())
                ));
            }
            c.setItems(items);

            double baseImponible = venta.getTotal() / 1.18;
            double igvVal = venta.getTotal() - baseImponible;

            BigDecimal opGravadas = BigDecimal.valueOf(baseImponible).setScale(2, RoundingMode.HALF_UP);
            BigDecimal igv = BigDecimal.valueOf(igvVal).setScale(2, RoundingMode.HALF_UP);
            BigDecimal total = BigDecimal.valueOf(venta.getTotal()).setScale(2, RoundingMode.HALF_UP);

            c.setOpGravadas(opGravadas);
            c.setIgv(igv);
            c.setTotal(total);

            // =========================================================================
            // GENERACIÓN DE CADENA PARA EL CÓDIGO QR (Estructura oficial SUNAT)
            // =========================================================================
            String textoQr = String.format("%s|%s|%s|%s|%s|%s|%s|%s|%s|",
                    c.getRucEmisor(),
                    "03", // Código 03 de SUNAT para Boletas de Venta
                    c.getSerie(),
                    c.getNumero(),
                    igv.toString(),
                    total.toString(),
                    c.getFechaEmision(),
                    "1",  // Código 1 de SUNAT para DNI
                    c.getNroDocCliente()
            );
            c.setQrTexto(textoQr);
            // =========================================================================

            pasarDatos(c);
            mostrarBoleta();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("Error", "No se pudieron cargar los datos de la venta", e.getMessage());
        }
    }

    public void pasarDatos(Comprobante boleta) {
        this.boletaActual = boleta;
    }

    public void mostrarBoleta() {
        btnExportarPdf.setDisable(true);
        btnImprimir.setDisable(true);
        Task<VBox> task = new Task<>() {
            @Override
            protected VBox call() {
                return new ComprobanteView(boletaActual).construir();
            }
        };

        task.setOnSucceeded(e -> Platform.runLater(() -> {
            vistaActual = task.getValue();

            VBox wrapper = new VBox(vistaActual);
            wrapper.setStyle("-fx-background-color: #e0e0e0; -fx-padding: 16;");
            wrapper.setAlignment(javafx.geometry.Pos.TOP_CENTER);

            scrollPane.setContent(wrapper);
            btnExportarPdf.setDisable(false);
            btnImprimir.setDisable(false);
        }));

        task.setOnFailed(e -> Platform.runLater(() -> {
            mostrarError("Error", "No se pudo generar la boleta",
                    task.getException().getMessage());
        }));

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    @FXML
    private void exportarPdf() {
        if (boletaActual == null) return;

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar Comprobante como PDF");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivo PDF (*.pdf)", "*.pdf"));
        chooser.setInitialFileName(
                "boleta_" + boletaActual.getSerie() + "_" + boletaActual.getNumero() + ".pdf");

        File archivo = chooser.showSaveDialog(btnExportarPdf.getScene().getWindow());
        if (archivo == null) return;
        btnExportarPdf.setDisable(true);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                pdfService.exportar(boletaActual, archivo.toPath());
                return null;
            }
        };

        task.setOnSucceeded(e -> Platform.runLater(() -> {
            btnExportarPdf.setDisable(false);
            try {
                if (Desktop.isDesktopSupported())
                    Desktop.getDesktop().open(archivo);
            } catch (Exception ignored) {}
        }));

        task.setOnFailed(e -> Platform.runLater(() -> {
            btnExportarPdf.setDisable(false);
            mostrarError("Error al exportar PDF", "No se pudo generar el PDF",
                    task.getException().getMessage());
        }));

        new Thread(task) {{ setDaemon(true); }}.start();
    }

    @FXML
    private void imprimir() {
        if (vistaActual == null) return;

        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            mostrarError("Sin impresora",
                    "No se encontró ninguna impresora instalada",
                    "Instala una impresora o usa 'Exportar PDF'.");
            return;
        }

        boolean imprimir = job.showPrintDialog(btnImprimir.getScene().getWindow());
        if (imprimir) {
            job.printPage(vistaActual);
            job.endJob();
        }
    }

    @FXML
    private void cerrar() {
        if (btnCerrar != null && btnCerrar.getScene() != null) {
            btnCerrar.getScene().getWindow().hide();
        }
    }

    private void mostrarError(String titulo, String header, String detalle) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(header);
        alert.setContentText(detalle);
        alert.showAndWait();
    }
}