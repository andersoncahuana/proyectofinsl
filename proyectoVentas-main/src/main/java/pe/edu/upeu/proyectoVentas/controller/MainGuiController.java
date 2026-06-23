package pe.edu.upeu.proyectoVentas.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import pe.edu.upeu.proyectoVentas.components.StageManager;
import pe.edu.upeu.proyectoVentas.config.AppContext;
import pe.edu.upeu.proyectoVentas.dto.SessionManager;
import pe.edu.upeu.proyectoVentas.model.Usuario;

import java.io.IOException;

public class MainGuiController {

    @FXML private BorderPane mainPane;
    @FXML private Label lblUsername;
    @FXML private Label lblRole;

    @FXML
    public void initialize() {
        Usuario usr = SessionManager.getInstance().getUsuarioLogueado();
        if (usr != null) {
            lblUsername.setText(usr.getNombre().toUpperCase());
            lblRole.setText(usr.getRol());
        }
        cargarVista("dashboard.fxml");
    }

    private void cargarVista(String fxmlFile) {
        try {
            AppContext ctx = AppContext.getInstance();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/" + fxmlFile));
            loader.setControllerFactory(ctx::getBean);
            Parent view = loader.load();
            mainPane.setCenter(view);
        } catch (IOException e) {
            System.err.println("Error al cargar la vista " + fxmlFile + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void showDashboard(ActionEvent event) {
        cargarVista("dashboard.fxml");
    }

    @FXML
    public void showClientes(ActionEvent event) {
        cargarVista("cliente.fxml");
    }

    @FXML
    public void showProductos(ActionEvent event) {
        cargarVista("producto.fxml");
    }

    @FXML
    public void showVentas(ActionEvent event) {
        cargarVista("venta.fxml");
    }

    @FXML
    public void showHistorial(ActionEvent event) {
        cargarVista("historial.fxml");
    }

    @FXML
    public void logout(ActionEvent event) {
        try {
            SessionManager.getInstance().setUsuarioLogueado(null);

            AppContext ctx = AppContext.getInstance();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
            loader.setControllerFactory(ctx::getBean);
            Parent root = loader.load();

            Scene scene = new Scene(root);
            String cssPath = getClass().getResource("/css/styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);

            Stage stage = StageManager.getPrimaryStage();
            if (stage == null) {
                stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            }

            stage.setScene(scene);
            stage.setTitle("Login - Sistema de Ventas");
            stage.setMaximized(false);
            stage.setWidth(400);
            stage.setHeight(500);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
