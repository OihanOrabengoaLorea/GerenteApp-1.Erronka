package eus.sua.login;

import eus.sua.login.controller.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;

/** Punto de entrada. Solo arranca la ventana; cada pantalla vive en view/ + controller/. */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        Navigator.init(stage, Navigator.LOGIN, 880, 560);
        stage.setTitle("SUA - Asador & Sukaldaritza Euskal Jatetxea");
        stage.setMinWidth(760);
        stage.setMinHeight(520);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
