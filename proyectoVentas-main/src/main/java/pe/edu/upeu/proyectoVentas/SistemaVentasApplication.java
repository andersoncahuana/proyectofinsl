package pe.edu.upeu.proyectoVentas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pe.edu.upeu.proyectoVentas.config.AppContext;
import pe.edu.upeu.proyectoVentas.config.DatabaseConnection;

public class SistemaVentasApplication extends Application {

    private Parent root;

    @Override
    public void init() throws Exception {
        // Inicializar base de datos H2
        DatabaseConnection.getInstance();
        
        // Inicializar contenedor de inyección de dependencias
        AppContext context = AppContext.getInstance();
        
        // Cargar vista de Login inicial
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
        loader.setControllerFactory(context::getBean);
        root = loader.load();
    }

    @Override
    public void start(Stage primaryStage) {
        Scene scene = new Scene(root);
        String cssPath = getClass().getResource("/css/styles.css").toExternalForm();
        scene.getStylesheets().add(cssPath);
        
        primaryStage.setScene(scene);
        primaryStage.setTitle("Login - Sistema de Ventas de Ropa");
        primaryStage.setResizable(false);
        primaryStage.setWidth(400);
        primaryStage.setHeight(500);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }
}
