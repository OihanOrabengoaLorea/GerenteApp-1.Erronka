package eus.sua.login;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class App extends Application {

    private final ApiClient api = new ApiClient();
    private Stage stage;

    private PasswordField passField;
    private Button loginBtn;
    private Label errorLabel;
    private Label statusLabel;
    private Circle statusDot;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        Scene scene = new Scene(buildLogin(), 880, 560);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("SUA - Asador & Sukaldaritza Euskal Jatetxea");
        stage.setScene(scene);
        stage.setMinWidth(760);
        stage.setMinHeight(520);
        stage.show();
        checkConnection();
    }

    private Pane buildLogin() {
        // ----- Panel izquierdo: logo -----
        ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/logo.jpg")));
        logo.setPreserveRatio(true);
        logo.setFitWidth(400);
        StackPane left = new StackPane(logo);
        left.getStyleClass().add("left-pane");
        left.setPrefWidth(440);

        // ----- Panel derecho: formulario -----
        Label title = new Label("Iniciar sesión");
        title.getStyleClass().add("title");
        Region underline = new Region();
        underline.getStyleClass().add("underline");
        underline.setMaxWidth(56);
        underline.setPrefHeight(4);
        Label subtitle = new Label("Pasahitza sartu · Introduce tu contraseña");
        subtitle.getStyleClass().add("subtitle");

        passField = new PasswordField();
        passField.setPromptText("Contraseña");
        passField.getStyleClass().add("input");

        loginBtn = new Button("Entrar");
        loginBtn.getStyleClass().add("login-btn");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setDefaultButton(true);
        loginBtn.setOnAction(e -> doLogin());

        errorLabel = new Label();
        errorLabel.getStyleClass().add("error");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        statusDot = new Circle(5);
        statusLabel = new Label("Comprobando conexión...");
        statusLabel.getStyleClass().add("status");
        HBox status = new HBox(8, statusDot, statusLabel);
        status.setAlignment(Pos.CENTER_LEFT);
        setStatus(null);

        VBox form = new VBox(14, title, underline, subtitle, spacer(10), passField,
                spacer(4), loginBtn, errorLabel);
        form.setMaxWidth(320);

        VBox right = new VBox(30, form, status);
        right.setAlignment(Pos.CENTER);
        right.setPadding(new Insets(30));
        right.getStyleClass().add("right-pane");
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox root = new HBox(left, right);
        root.getStyleClass().add("root-box");
        return root;
    }

    private Region spacer(double h) {
        Region r = new Region();
        r.setMinHeight(h);
        return r;
    }

    private void doLogin() {
        String p = passField.getText().trim();
        if (p.isEmpty()) {
            showError("Introduce la contraseña");
            return;
        }
        hideError();
        loginBtn.setDisable(true);
        loginBtn.setText("Conectando...");

        Task<ApiClient.LoginResult> task = new Task<>() {
            @Override protected ApiClient.LoginResult call() {
                return api.login(p);
            }
        };
        task.setOnSucceeded(e -> {
            loginBtn.setDisable(false);
            loginBtn.setText("Entrar");
            ApiClient.LoginResult r = task.getValue();
            if (r.ok()) showWelcome();
            else showError(r.message());
        });
        task.setOnFailed(e -> {
            loginBtn.setDisable(false);
            loginBtn.setText("Entrar");
            showError("Error inesperado");
        });
        new Thread(task, "login-thread").start();
    }

    private void checkConnection() {
        Task<Boolean> t = new Task<>() {
            @Override protected Boolean call() { return api.ping(); }
        };
        t.setOnSucceeded(e -> setStatus(t.getValue()));
        t.setOnFailed(e -> setStatus(false));
        Thread th = new Thread(t, "ping-thread");
        th.setDaemon(true);
        th.start();
    }

    private void setStatus(Boolean ok) {
        statusDot.getStyleClass().removeAll("dot-ok", "dot-bad", "dot-wait");
        if (ok == null) {
            statusDot.getStyleClass().add("dot-wait");
        } else if (ok) {
            statusDot.getStyleClass().add("dot-ok");
            statusLabel.setText("API conectada (" + ApiClient.BASE_URL + ")");
        } else {
            statusDot.getStyleClass().add("dot-bad");
            statusLabel.setText("Sin conexión con " + ApiClient.BASE_URL);
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void showWelcome() {
        Label hello = new Label("¡Ongi etorri!");
        hello.getStyleClass().add("title");
        Label info = new Label("Login correcto. Aquí irá la pantalla principal.");
        info.getStyleClass().add("subtitle");
        Button logout = new Button("Cerrar sesión");
        logout.getStyleClass().add("logout-btn");
        logout.setOnAction(e -> {
            stage.getScene().setRoot(buildLogin());
            checkConnection();
        });
        VBox box = new VBox(16, hello, info, logout);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("right-pane");
        stage.getScene().setRoot(box);
    }

    public static void main(String[] args) {
        launch(args);
    }
}