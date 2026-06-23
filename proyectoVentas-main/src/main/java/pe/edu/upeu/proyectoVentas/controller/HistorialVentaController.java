package pe.edu.upeu.proyectoVentas.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pe.edu.upeu.proyectoVentas.config.AppContext;
import pe.edu.upeu.proyectoVentas.model.Venta;
import pe.edu.upeu.proyectoVentas.service.IVentaService;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistorialVentaController {

    private final IVentaService ventaService;

    @FXML private TableView<Venta>       tblVentas;
    @FXML private TableColumn<Venta, String> colComprobante;
    @FXML private TableColumn<Venta, String> colFecha;
    @FXML private TableColumn<Venta, Double> colTotal;
    @FXML private Button                 btnVerBoleta;

    public HistorialVentaController(IVentaService ventaService) {
        this.ventaService = ventaService;
    }

    @FXML
    public void initialize() {
        colComprobante.setCellValueFactory(new PropertyValueFactory<>("comprobante"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        colFecha.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getFecha().format(formatter))
        );

        cargarVentas();

        // Habilitar botón "Ver Boleta" sólo cuando hay una fila seleccionada
        if (btnVerBoleta != null) {
            btnVerBoleta.setDisable(true);
            tblVentas.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> btnVerBoleta.setDisable(newVal == null)
            );

            // Doble-clic también abre la boleta
            tblVentas.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && tblVentas.getSelectionModel().getSelectedItem() != null) {
                    abrirComprobante();
                }
            });
        }
    }

    private void cargarVentas() {
        List<Venta> lista = ventaService.listarVentas();
        ObservableList<Venta> obs = FXCollections.observableArrayList(lista);
        tblVentas.setItems(obs);
    }

    @FXML
    public void verBoleta() {
        abrirComprobante();
    }

    private void abrirComprobante() {
        Venta seleccionada = tblVentas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) return;

        try {
            AppContext ctx = AppContext.getInstance();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/comprobante.fxml"));
            loader.setControllerFactory(ctx::getBean);
            Parent root = loader.load();

            // Inyectar la venta seleccionada al controlador
            ComprobanteController controller = loader.getController();
            controller.setVenta(seleccionada);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Visualizar Comprobante");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setResizable(true);

            Scene scene = new Scene(root, 820, 650);
            String cssPath = getClass().getResource("/css/styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);

            dialogStage.setScene(scene);
            dialogStage.centerOnScreen();
            dialogStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "No se pudo abrir el comprobante: " + e.getMessage(),
                    ButtonType.OK);
            alert.showAndWait();
        }
    }
}
