package eus.sua.login.controller;

import javafx.fxml.FXML;

/** Controlador de welcome.fxml (pantalla tras el login). */
public class WelcomeController {

    @FXML
    private void onLogout() {
        Navigator.goTo(Navigator.LOGIN);
    }
}
