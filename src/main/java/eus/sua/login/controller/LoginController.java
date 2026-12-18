package eus.sua.login.controller;

import eus.sua.login.model.ApiClient;
import eus.sua.login.model.LoginResult;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.shape.Circle;

/** Controlador de login.fxml. */
public class LoginController {

    @FXML private PasswordField passField;
    @FXML private Button loginBtn;
    @FXML private Label errorLabel;
    @FXML private Label statusLabel;
    @FXML private Circle statusDot;

    private final ApiClient api = new ApiClient();

    @FXML
    private void initialize() {
        setStatus(null);
        checkConnection();
    }

    @FXML
    private void onLogin() {
        String p = passField.getText().trim();
        if (p.isEmpty()) {
            showError("Introduce la contraseña");
            return;
        }
        hideError();
        loginBtn.setDisable(true);
        loginBtn.setText("Conectando...");

        Task<LoginResult> task = new Task<>() {
            @Override protected LoginResult call() {
                return api.login(p);
            }
        };
        task.setOnSucceeded(e -> {
            resetButton();
            LoginResult r = task.getValue();
            if (r.ok()) Navigator.goTo(Navigator.WELCOME);
            else showError(r.message());
        });
        task.setOnFailed(e -> {
            resetButton();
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

    private void resetButton() {
        loginBtn.setDisable(false);
        loginBtn.setText("Entrar");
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
}
