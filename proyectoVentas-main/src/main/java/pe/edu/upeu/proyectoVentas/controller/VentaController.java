package pe.edu.upeu.proyectoVentas.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import pe.edu.upeu.proyectoVentas.components.Toast;
import pe.edu.upeu.proyectoVentas.config.AppContext;
import pe.edu.upeu.proyectoVentas.dto.SessionManager;
import pe.edu.upeu.proyectoVentas.model.Cliente;
import pe.edu.upeu.proyectoVentas.model.DetalleVenta;
import pe.edu.upeu.proyectoVentas.model.Producto;
import pe.edu.upeu.proyectoVentas.model.Venta;
import pe.edu.upeu.proyectoVentas.service.IClienteService;
import pe.edu.upeu.proyectoVentas.service.IProductoService;
import pe.edu.upeu.proyectoVentas.service.IVentaService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VentaController {

    private final IVentaService ventaService;
    private final IClienteService clienteService;
    private final IProductoService productoService;

    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<Producto> cbProducto;
    @FXML private TextField txtCantidad;
    @FXML private Label lblTotal;

    @FXML private TableView<DetalleVenta> tblCarrito;
    @FXML private TableColumn<DetalleVenta, String> colPrenda;
    @FXML private TableColumn<DetalleVenta, Double> colPrecio;
    @FXML private TableColumn<DetalleVenta, Integer> colCantidad;
    @FXML private TableColumn<DetalleVenta, Double> colSubtotal;

    private ObservableList<DetalleVenta> carritoList = FXCollections.observableArrayList();

    public VentaController(IVentaService ventaService, IClienteService clienteService, IProductoService productoService) {
        this.ventaService = ventaService;
        this.clienteService = clienteService;
        this.productoService = productoService;
    }

    @FXML
    public void initialize() {
        cargarClientes();
        cargarProductos();

        colPrenda.setCellValueFactory(cellData -> {
            Producto p = productoService.buscarPorId(cellData.getValue().getProductoId()).orElse(null);
            return new SimpleStringProperty(p != null ? p.getNombre() : "Desconocido");
        });
        colPrecio.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getPrecioUnitario()).asObject());
        colCantidad.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getCantidad()).asObject());
        colSubtotal.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getSubtotal()).asObject());

        tblCarrito.setItems(carritoList);
    }

    private void cargarClientes() {
        ObservableList<Cliente> clientes = FXCollections.observableArrayList(clienteService.listarTodos());
        cbCliente.setItems(clientes);
        cbCliente.setConverter(new StringConverter<Cliente>() {
            @Override
            public String toString(Cliente c) {
                return c == null ? "" : c.getDni() + " - " + c.getNombre();
            }

            @Override
            public Cliente fromString(String string) {
                return null;
            }
        });
    }

    private void cargarProductos() {
        ObservableList<Producto> productos = FXCollections.observableArrayList(productoService.listarTodos());
        cbProducto.setItems(productos);
        cbProducto.setConverter(new StringConverter<Producto>() {
            @Override
            public String toString(Producto p) {
                return p == null ? "" : p.getNombre() + " (" + p.getTalla() + ") - Stock: " + p.getStock() + " - S/ " + p.getPrecio();
            }

            @Override
            public Producto fromString(String string) {
                return null;
            }
        });
    }

    @FXML
    public void agregarAlCarrito(ActionEvent event) {
        Producto prod = cbProducto.getValue();
        if (prod == null || txtCantidad.getText().isEmpty()) {
            Toast.showToast(null, "Seleccione un producto y digite la cantidad", 2000, 500, 500);
            return;
        }

        try {
            int cantidad = Integer.parseInt(txtCantidad.getText());
            if (cantidad <= 0) {
                Toast.showToast(null, "Cantidad inválida", 2000, 500, 500);
                return;
            }
            if (cantidad > prod.getStock()) {
                Toast.showToast(null, "Stock insuficiente", 2000, 500, 500);
                return;
            }

            double subtotal = prod.getPrecio() * cantidad;

            DetalleVenta det = DetalleVenta.builder()
                    .productoId(prod.getId())
                    .cantidad(cantidad)
                    .precioUnitario(prod.getPrecio())
                    .subtotal(subtotal)
                    .build();

            carritoList.add(det);
            calcularTotal();
            txtCantidad.clear();

        } catch (NumberFormatException e) {
            Toast.showToast(null, "La cantidad debe ser un número", 2000, 500, 500);
        }
    }

    @FXML
    public void quitarDelCarrito(ActionEvent event) {
        DetalleVenta seleccionado = tblCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            carritoList.remove(seleccionado);
            calcularTotal();
        }
    }

    private void calcularTotal() {
        double total = carritoList.stream().mapToDouble(DetalleVenta::getSubtotal).sum();
        lblTotal.setText(String.format("S/ %.2f", total));
    }

    @FXML
    public void procesarVenta(ActionEvent event) {
        Cliente cli = cbCliente.getValue();
        if (cli == null) {
            Toast.showToast(null, "Debe seleccionar un cliente", 2000, 500, 500);
            return;
        }
        if (carritoList.isEmpty()) {
            Toast.showToast(null, "El carrito está vacío", 2000, 500, 500);
            return;
        }

        try {
            double total = carritoList.stream().mapToDouble(DetalleVenta::getSubtotal).sum();

            Venta venta = Venta.builder()
                    .fecha(LocalDateTime.now())
                    .comprobante("BOL-" + System.currentTimeMillis())
                    .total(total)
                    .clienteId(cli.getId())
                    .usuarioId(SessionManager.getInstance().getUsuarioLogueado().getId())
                    .build();

            List<DetalleVenta> detalles = new ArrayList<>(carritoList);
            // realizarVenta devuelve la venta ya guardada con su ID generado
            Venta ventaGuardada = ventaService.realizarVenta(venta, detalles);

            // Guardar referencias antes de limpiar el carrito
            final Cliente clienteFinal  = cli;
            final List<DetalleVenta> detallesFinal = new ArrayList<>(detalles);

            // Limpiar formulario
            carritoList.clear();
            cbCliente.setValue(null);
            cbProducto.setValue(null);
            calcularTotal();
            cargarProductos(); // Actualizar el stock visual

            // Abrir automáticamente la boleta de la venta recién registrada
            abrirBoleta(ventaGuardada, clienteFinal, detallesFinal);

        } catch (Exception e) {
            Toast.showToast(null, "Error en la venta: " + e.getMessage(), 3000, 500, 500);
        }
    }

    /** Abre el diálogo de comprobante con los datos de la venta recién procesada */
    private void abrirBoleta(Venta venta, Cliente cliente, List<DetalleVenta> detalles) {
        try {
            AppContext ctx = AppContext.getInstance();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/comprobante.fxml"));
            loader.setControllerFactory(ctx::getBean);
            Parent root = loader.load();

            ComprobanteController controller = loader.getController();
            controller.setVenta(venta);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Comprobante de Venta");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setResizable(true);

            Scene scene = new Scene(root, 820, 650);
            String cssPath = getClass().getResource("/css/styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);

            dialogStage.setScene(scene);
            dialogStage.centerOnScreen();
            dialogStage.show(); // show() en lugar de showAndWait() para no bloquear

        } catch (IOException e) {
            e.printStackTrace();
            Toast.showToast(null, "Venta registrada pero no se pudo mostrar la boleta", 3000, 500, 500);
        }
    }

    private void Ventacontroller(Venta venta, Cliente cliente, List<DetalleVenta> detalles) {

    }
}
