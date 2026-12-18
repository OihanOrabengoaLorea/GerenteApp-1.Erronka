package eus.sua.login.controller;

import javafx.fxml.FXML;

/** Menú principal. */
public class WelcomeController {
    @FXML private void onUsers() { Navigator.goTo(Navigator.USERS); }
    @FXML private void onStats() { Navigator.goTo(Navigator.STATS); }
    @FXML private void onStock() { Navigator.goTo(Navigator.STOCK); }
}
