package org.example.tecnopc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.tecnopc.conexion.ConexionDB;
import org.example.tecnopc.controller.MainController;
import org.example.tecnopc.dao.ComponenteSQLiteDAO;
import org.example.tecnopc.repository.ComponenteRepository;

import java.io.IOException;
import java.sql.SQLException;

public class TecnoPCApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(TecnoPCApplication.class.getResource("/view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1160, 620);

        MainController controller = fxmlLoader.getController();
        try {
            ConexionDB.inicializarBaseDatos();
            controller.setRepository(new ComponenteRepository(new ComponenteSQLiteDAO()));
        } catch (SQLException e) {
            controller.mostrarError("No se pudo conectar con la base de datos: " + e.getMessage());
        }

        stage.setTitle("TecnoPC — Gestión de Componentes de PC");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
