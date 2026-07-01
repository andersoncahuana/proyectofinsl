package pe.edu.upeu.proyectoVentas.controller;

import javafx.application.Platform;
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
import java.util.stream.Collectors;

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
    private List<Cliente> todosLosClientes = new ArrayList<>();

    // Bandera para evitar bucles infinitos de eventos al seleccionar un cliente
    private boolean modificandoTextoInternamente = false;

    public VentaController(IVentaService ventaService, IClienteService clienteService, IProductoService productoService) {
        this.ventaService = ventaService;
        this.clienteService = clienteService;
        this.productoService = productoService;
    }

    @FXML
    public void initialize() {
        cargarClientes();
        cargarProductos();
        configurarBuscadorClientes();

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
        todosLosClientes = clienteService.listarTodos();
        cbCliente.setItems(FXCollections.observableArrayList(todosLosClientes));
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

    /**
     * Gestiona el buscador predictivo, las restricciones de dígitos de DNI
     * y la correcta SELECCIÓN de un cliente para la transacción de venta.
     */
    private void configurarBuscadorClientes() {
        cbCliente.setEditable(true);

        // 1. ESCUCHADOR DE ESCRITURA: Filtra la lista en tiempo real y limita el DNI a 8 dígitos
        cbCliente.getEditor().textProperty().addListener((observable, oldValue, newValue) -> {
            if (modificandoTextoInternamente) return;

            if (newValue == null || newValue.isEmpty()) {
                Platform.runLater(() -> cbCliente.setItems(FXCollections.observableArrayList(todosLosClientes)));
                return;
            }

            // Restricción: No permitir escribir más de 8 dígitos numéricos sueltos (DNI)
            if (newValue.matches("\\d+") && newValue.length() > 8) {
                cbCliente.getEditor().setText(oldValue);
                return;
            }

            String busqueda = newValue.toLowerCase().trim();
            List<Cliente> filtrados = todosLosClientes.stream()
                    .filter(c -> c.getNombre().toLowerCase().contains(busqueda) || c.getDni().contains(busqueda))
                    .collect(Collectors.toList());

            Platform.runLater(() -> {
                cbCliente.setItems(FXCollections.observableArrayList(filtrados));
                if (!filtrados.isEmpty() && cbCliente.getEditor().isFocused()) {
                    cbCliente.show();
                }
            });
        });

        // 2. ESCUCHADOR DE SELECCIÓN: Captura la opción que el usuario elige con el ratón o flechas del teclado
        cbCliente.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                modificandoTextoInternamente = true;
                // Setea el texto exacto en la caja de edición para evitar que salten alertas falsas de error
                cbCliente.getEditor().setText(newSelection.getDni() + " - " + newSelection.getNombre());
                modificandoTextoInternamente = false;
            }
        });

        // Eventos de confirmación (Enter o perder foco de la caja de texto)
        cbCliente.getEditor().setOnAction(event -> verificarClienteExistente());
        cbCliente.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                verificarClienteExistente();
            }
        });
    }

    /**
     * Valida la existencia del cliente introducido y confirma su asignación final para la venta.
     */
    private void verificarClienteExistente() {
        String textoIngresado = cbCliente.getEditor().getText().trim();

        // Si el campo quedó vacío, se deselecciona cualquier cliente anterior
        if (textoIngresado.isEmpty()) {
            cbCliente.setValue(null);
            return;
        }

        // Si ya hay un objeto Cliente seleccionado de la lista y coincide con el formato, la selección es correcta
        if (cbCliente.getValue() != null) {
            Cliente sel = cbCliente.getValue();
            String formatoEsperado = sel.getDni() + " - " + sel.getNombre();
            if (textoIngresado.equalsIgnoreCase(formatoEsperado) || textoIngresado.equals(sel.getDni())) {
                return;
            }
        }

        // CONTROL DE DNI: Si se escribieron solo números pero no se completaron los 8 dígitos indispensables
        if (textoIngresado.matches("\\d+") && textoIngresado.length() != 8) {
            mostrarAlerta("DNI Incompleto", "Un DNI debe contener exactamente 8 dígitos numéricos.");
            limpiarBuscador();
            return;
        }

        // Buscar coincidencia en la base de datos interna por Nombre, DNI o Formato combinado
        Cliente encontrado = todosLosClientes.stream()
                .filter(c -> textoIngresado.equalsIgnoreCase(c.getNombre())
                        || textoIngresado.equals(c.getDni())
                        || (c.getDni() + " - " + c.getNombre()).equalsIgnoreCase(textoIngresado))
                .findFirst()
                .orElse(null);

        if (encontrado != null) {
            cbCliente.setValue(encontrado);
        } else {
            mostrarAlerta("Cliente No Encontrado", "El cliente '" + textoIngresado + "' no se encuentra registrado en el sistema.");
            limpiarBuscador();
        }
    }

    private void limpiarBuscador() {
        Platform.runLater(() -> {
            modificandoTextoInternamente = true;
            cbCliente.setValue(null);
            cbCliente.getEditor().clear();
            cbCliente.setItems(FXCollections.observableArrayList(todosLosClientes));
            modificandoTextoInternamente = false;
        });
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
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
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de Validación");
            alert.setHeaderText(null);
            alert.setContentText("Debe seleccionar un cliente registrado para procesar la venta.");
            alert.showAndWait();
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
            Venta ventaGuardada = ventaService.realizarVenta(venta, detalles);

            final Cliente clienteFinal  = cli;
            final List<DetalleVenta> detallesFinal = new ArrayList<>(detalles);

            carritoList.clear();
            limpiarBuscador();
            cbProducto.setValue(null);
            calcularTotal();
            cargarProductos();

            abrirBoleta(ventaGuardada, clienteFinal, detallesFinal);

        } catch (Exception e) {
            Toast.showToast(null, "Error en la venta: " + e.getMessage(), 3000, 500, 500);
        }
    }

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
            dialogStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.showToast(null, "Venta registrada pero no se pudo mostrar la boleta", 3000, 500, 500);
        }
    }
}