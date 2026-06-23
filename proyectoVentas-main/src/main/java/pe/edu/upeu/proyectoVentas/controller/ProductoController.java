package pe.edu.upeu.proyectoVentas.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.proyectoVentas.components.Toast;
import pe.edu.upeu.proyectoVentas.model.Producto;
import pe.edu.upeu.proyectoVentas.service.IProductoService;

import java.util.List;
import java.util.function.UnaryOperator;

public class ProductoController {

    private final IProductoService productoService;

    @FXML private TextField txtNombre;
    @FXML private TextArea txtDescripcion;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private ComboBox<String> cbTalla;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;

    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, Long> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colCategoria;
    @FXML private TableColumn<Producto, String> colTalla;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;

    private Long idSeleccionado = null;

    public ProductoController(IProductoService productoService) {
        this.productoService = productoService;
    }

    @FXML
    public void initialize() {
        cbCategoria.setItems(FXCollections.observableArrayList("Polos", "Pantalones", "Casacas", "Vestidos", "Zapatos", "Accesorios"));
        cbTalla.setItems(FXCollections.observableArrayList("XS", "S", "M", "L", "XL", "XXL", "Única", "28", "30", "32", "34"));
        //  el filtro: Solo permite letras (incluyendo espacios)

        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();
            // Expresión regular: ^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]*$ permite letras con tildes y espacios
            if (newText.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]*$")) {
                return change;
            } else {
                // Si intenta escribir números u otros caracteres, mostramos el mensaje
                Toast.showToast(null, "Por favor, escriba solo letras", 2000, 500, 500);
                return null; // Rechaza el cambio
            }
        };

// Aplicar el filtro al TextField
        txtNombre.setTextFormatter(new TextFormatter<>(filter));

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colTalla.setCellValueFactory(new PropertyValueFactory<>("talla"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        tblProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                idSeleccionado = newSel.getId();
                txtNombre.setText(newSel.getNombre());
                txtDescripcion.setText(newSel.getDescripcion());
                cbCategoria.setValue(newSel.getCategoria());
                cbTalla.setValue(newSel.getTalla());
                txtPrecio.setText(String.valueOf(newSel.getPrecio()));
                txtStock.setText(String.valueOf(newSel.getStock()));
            }
        });

        cargarTabla();
    }

    private void cargarTabla() {
        List<Producto> list = productoService.listarTodos();
        ObservableList<Producto> obs = FXCollections.observableArrayList(list);
        tblProductos.setItems(obs);
    }


    @FXML
    public void guardarProducto(ActionEvent event) {
        // 1. Validación de campos básicos
        if (txtNombre.getText().trim().isEmpty() ||
                txtPrecio.getText().trim().isEmpty() ||
                txtStock.getText().trim().isEmpty() ||
                cbCategoria.getValue() == null) {

            Toast.showToast(null, "Debe llenar todos los campos requeridos", 2000, 500, 500);
            return;
        }

        try {
            // 2. Conversión segura de datos
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());

            // 3. Creación del objeto
            Producto producto = Producto.builder()
                    .id(idSeleccionado)
                    .nombre(txtNombre.getText().trim())
                    .descripcion(txtDescripcion.getText().trim())
                    .categoria(cbCategoria.getValue())
                    .talla(cbTalla.getValue())
                    .precio(precio)
                    .stock(stock)
                    .build();

            // 4. Acción de persistencia con control de errores
            if (idSeleccionado == null) {
                productoService.registrar(producto);
                Toast.showToast(null, "Producto registrado correctamente", 2000, 500, 500);
            } else {
                productoService.actualizar(producto);
                Toast.showToast(null, "Producto actualizado correctamente", 2000, 500, 500);
            }

            // 5. Limpieza y refresco
            limpiarCampos(null);
            cargarTabla();

        } catch (NumberFormatException e) {
            Toast.showToast(null, "Error: Precio y Stock deben ser números válidos", 2000, 500, 500);
        } catch (Exception e) {
            // ESTO ES LO QUE TE DIRÁ POR QUÉ NO GUARDA
            e.printStackTrace();
            Toast.showToast(null, "Error al guardar en base de datos", 2000, 500, 500);
        }
    }

    @FXML
    public void eliminarProducto(ActionEvent event) {
        if (idSeleccionado != null) {
            productoService.eliminarPorId(idSeleccionado);
            Toast.showToast(null, "Producto eliminado", 2000, 500, 500);
            limpiarCampos(null);
            cargarTabla();
        }
    }

    @FXML
    public void limpiarCampos(ActionEvent event) {
        idSeleccionado = null;
        txtNombre.clear();
        txtDescripcion.clear();
        cbCategoria.setValue(null);
        cbTalla.setValue(null);
        txtPrecio.clear();
        txtStock.clear();
        tblProductos.getSelectionModel().clearSelection();
    }
}
