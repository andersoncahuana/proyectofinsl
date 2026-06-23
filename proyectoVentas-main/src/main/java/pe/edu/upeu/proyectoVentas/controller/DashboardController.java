package pe.edu.upeu.proyectoVentas.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.proyectoVentas.model.Producto;
import pe.edu.upeu.proyectoVentas.service.IClienteService;
import pe.edu.upeu.proyectoVentas.service.IProductoService;
import pe.edu.upeu.proyectoVentas.service.IVentaService;

import java.util.List;

public class DashboardController {

    private final IVentaService ventaService;
    private final IClienteService clienteService;
    private final IProductoService productoService;

    @FXML private Label lblTotalVentas;
    @FXML private Label lblTotalClientes;
    @FXML private Label lblAlertasStock;
    @FXML private TableView<Producto> tblStockBajo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, String> colTalla;

    public DashboardController(IVentaService ventaService, IClienteService clienteService, IProductoService productoService) {
        this.ventaService = ventaService;
        this.clienteService = clienteService;
        this.productoService = productoService;
    }

    @FXML
    public void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colTalla.setCellValueFactory(new PropertyValueFactory<>("talla"));

        cargarDatos();
    }

    private void cargarDatos() {
        // Cargar totales
        double total = ventaService.calcularVentasTotales();
        lblTotalVentas.setText(String.format("S/ %.2f", total));

        int totalClientes = clienteService.listarTodos().size();
        lblTotalClientes.setText(String.valueOf(totalClientes));

        // Cargar alertas de stock bajo (< 10 unidades)
        List<Producto> stockBajo = productoService.listarStockBajo(10);
        lblAlertasStock.setText(String.valueOf(stockBajo.size()));

        ObservableList<Producto> obsList = FXCollections.observableArrayList(stockBajo);
        tblStockBajo.setItems(obsList);
    }
}
