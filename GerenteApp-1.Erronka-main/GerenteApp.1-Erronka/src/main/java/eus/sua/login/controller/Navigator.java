package eus.sua.login.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Cambia de vista (FXML) dentro de la misma ventana. */
public final class Navigator {

    private static final String VIEW_DIR = "/eus/sua/login/view/";
    public static final String LOGIN = "login.fxml";
    public static final String WELCOME = "welcome.fxml";
    public static final String USERS = "users.fxml";
    public static final String STATS = "stats.fxml";
    public static final String STOCK = "stock.fxml";

    private static Stage stage;

    private Navigator() {}

    /** Crea la escena con la primera vista y la deja puesta en el Stage. */
    public static void init(Stage primaryStage, String firstView, double width, double height) {
        stage = primaryStage;
        Scene scene = new Scene(load(firstView), width, height);
        scene.getStylesheets().add(Navigator.class.getResource("/style.css").toExternalForm());
        stage.setScene(scene);
    }

    /** Sustituye la vista actual por otra. */
    public static void goTo(String view) {
        stage.getScene().setRoot(load(view));
        stage.setMaximized(!LOGIN.equals(view));
    }

    private static Parent load(String view) {
        try {
            return FXMLLoader.load(Navigator.class.getResource(VIEW_DIR + view));
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar la vista " + view, e);
        }
    }
}
