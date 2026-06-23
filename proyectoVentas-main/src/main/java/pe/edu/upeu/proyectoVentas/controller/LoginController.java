package pe.edu.upeu.proyectoVentas.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pe.edu.upeu.proyectoVentas.components.StageManager;
import pe.edu.upeu.proyectoVentas.components.Toast;
import pe.edu.upeu.proyectoVentas.config.AppContext;
import pe.edu.upeu.proyectoVentas.dto.SessionManager;
import pe.edu.upeu.proyectoVentas.model.Usuario;
import pe.edu.upeu.proyectoVentas.service.IUsuarioService;

import java.io.IOException;

public class LoginController {

    private final IUsuarioService usuarioService;

    public LoginController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @FXML TextField txtUsuario;
    @FXML PasswordField txtClave;
    @FXML Button btnIngresar;

    @FXML
    public void login(ActionEvent event) {
        try {
            usuarioService.loginUsuario(txtUsuario.getText(), txtClave.getText())
                    .ifPresentOrElse(
                            usr -> abrirMain(event, usr),
                            () -> mostrarError(event)
                    );
        } catch (Exception e) {
            System.err.println("Error en login: " + e.getMessage());
        }
    }

    private void abrirMain(ActionEvent event, Usuario usr) {
        try {
            SessionManager.getInstance().setUsuarioLogueado(usr);

            AppContext ctx = AppContext.getInstance();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/maingui.fxml"));
            loader.setControllerFactory(ctx::getBean);
            Parent mainRoot = loader.load();

            Scene mainScene = new Scene(mainRoot, 1100, 650);

            String cssPath = getClass().getResource("/css/styles.css").toExternalForm();
            mainScene.getStylesheets().add(cssPath);
            
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(mainScene);
            stage.setTitle("Sistema de Ventas - Ropa");
            stage.setResizable(true);
            stage.setMaximized(true);

            StageManager.setPrimaryStage(stage);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void mostrarError(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        double w = stage.getWidth() * 1.5;
        double h = stage.getHeight() / 2;
        Toast.showToast(stage, "Credenciales inválidas, intente nuevamente", 2000, w, h);
    }

    @FXML
    public void cerrar(ActionEvent event) {
        Platform.exit();
        System.exit(0);
    }
}
