package eus.sua.login.controller;

import eus.sua.login.model.Db;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

public class StockController {
    @FXML private TilePane tiles;

    @FXML
    private void initialize() {
        Async.run(Db::stock, list -> {
            for (Db.Stock s : list) tiles.getChildren().add(card(s));
            if (list.isEmpty()) tiles.getChildren().add(new Label("Ez dago osagairik."));
        });
    }

    private VBox card(Db.Stock s) {
        boolean low = s.kop() <= s.min();
        Label name = new Label(s.izena());
        name.getStyleClass().add("stock-name");
        Label amount = new Label(s.kop() + " " + s.unitatea());
        amount.getStyleClass().add("stock-amount");
        // La barra se llena al llegar al triple del stock mínimo
        ProgressBar bar = new ProgressBar(Math.min(1.0, s.kop() / Math.max(1.0, s.min() * 3.0)));
        bar.setMaxWidth(Double.MAX_VALUE);
        Label info = new Label((low ? "Stock baxua · " : "") + "Gutxienez: " + s.min());
        VBox box = new VBox(12, name, amount, bar, info);
        box.getStyleClass().add("stock-card");
        if (low) box.getStyleClass().add("low");
        return box;
    }
}
