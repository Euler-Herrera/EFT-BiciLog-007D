package cl.duoc.bicilog;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Carga la vista principal FXML y aplica los estilos CSS (I1, I2, I3)
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/bicilog/vista_principal.fxml"));
        Scene scene = new Scene(loader.load(), 1150, 720);
        stage.setTitle("BiciLog - Sistema de Gestión de Envíos Urbanos (007D)");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}