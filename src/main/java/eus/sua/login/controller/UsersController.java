package eus.sua.login.controller;

import eus.sua.login.model.ApiClient;
import eus.sua.login.model.Db.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

public class UsersController {
    @FXML private TableView<User> table;
    private final ApiClient api = new ApiClient();

    @FXML
    private void initialize() {
        column("Kontua / Rol", User::rol);
        column("Izena", User::izena);
        TableColumn<User, Void> edit = new TableColumn<>("Editatu");
        edit.setCellFactory(c -> new TableCell<>() {
            private final Button btn = new Button("✎");
            private final Button bin = new Button();
            private final HBox actions = new HBox(8, btn, bin);
            {
                ImageView icon = new ImageView(new Image(UsersController.class.getResourceAsStream("/papelera.png")));
                icon.setFitHeight(22);
                icon.setPreserveRatio(true);
                bin.setGraphic(icon);
                bin.getStyleClass().add("ghost-btn");
                bin.setOnAction(e -> confirmDelete(getTableRow().getItem()));
                actions.setStyle("-fx-alignment: center;");
                btn.getStyleClass().add("ghost-btn");
                btn.setOnAction(e -> popUp(getTableRow().getItem()));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : actions);
            }
        });
        table.getColumns().add(edit);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Ez dago erabiltzailerik. Sakatu \"Kontua gehitu\"."));
        reload();
    }

    private void column(String name, Function<User, String> value) {
        TableColumn<User, String> c = new TableColumn<>(name);
        c.setCellValueFactory(d -> new SimpleStringProperty(value.apply(d.getValue())));
        table.getColumns().add(c);
    }

    private void reload() {
        Async.run(api::users, list -> table.getItems().setAll(list));
    }

    @FXML private void onAdd() { popUp(null); }

    private void confirmDelete(User u) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar a " + u.izena() + "?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK)
            Async.run(() -> { api.delete(u.id()); return true; }, r -> reload());
    }

    static java.security.SecureRandom RNG = new java.security.SecureRandom();

    //Pasahitza sortzeko metodoa
    private static String pasahitzBerria(Object userId) {
        return userId + String.format("%04d", RNG.nextInt(10000));
    }

    /** Pop-up para crear (u = null) o editar un usuario. */
    private void popUp(User u) {
        ComboBox<String> rol = new ComboBox<>();
        rol.setEditable(false);
        rol.setMaxWidth(Double.MAX_VALUE);
        rol.getItems().addAll("biltegizain", "zerbitzaria", "sukaldaria");
        TextField izena = new TextField();
        //Pasahitzarako botoia
        String[] pendingPass = {null};
        Label passInfo = new Label(u == null
                ? "Pasahitza automatikoki sortuko da kontua sortzean."
                : "Pasahitza ez da aldatuko.");
        Button pass = new Button("Pasahitza berria sortu");
        pass.setOnAction(e -> {
            pendingPass[0] = pasahitzBerria(u.id());
            passInfo.setText("Pasahitza berria: " + pendingPass[0]);
        });
        pass.setVisible(u != null);
        pass.setManaged(u != null);


        if (u != null) {
            rol.setValue(u.rol());
            izena.setText(u.izena());
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(u == null ? "Kontua gehitu" : "Kontua editatu");
        dialog.initOwner(table.getScene().getWindow());
        ButtonType ok = new ButtonType(u == null ? "Gehitu" : "Eguneratu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);
        VBox form = new VBox(8, new Label("Rol"), rol, new Label("Izena"), izena,
                new Label("Pasahitza"), pass, passInfo);
        form.setPrefWidth(300);
        dialog.getDialogPane().setContent(form);

        dialog.getDialogPane().lookupButton(ok).addEventFilter(ActionEvent.ACTION, e -> {
            //Erabiltzailea sortzerakoan, ziurtatzen da rola eta izena aukeratu duela. Pasahitza zuzenean jartzen zaio
            if (rol.getValue().isBlank() || izena.getText().isBlank()) {
                e.consume();
                new Alert(Alert.AlertType.WARNING,
                        "Dena bete, rol eta izena.").showAndWait();
            }
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ok) return;
        String newRol = rol.getValue().trim();
        String newIzena = izena.getText().trim();


        if (u == null) {
            Async.run(() -> {
                api.create(newRol, newIzena, pasahitzBerria("0"));
                // 1) crear con una contraseña temporal aleatoria
                User created = api.users().stream()
                        .filter(x -> x.izena().equals(newIzena))
                        .findFirst()
                        .orElseThrow();
                // 2) ya tenemos el ID: poner la contraseña definitiva
                String azkenPasahitza = pasahitzBerria(created.id());
                api.update(created.id(), Map.of("Pasahitza", azkenPasahitza));
                return azkenPasahitza;
            }, azkenPasahitza -> {
                reload();
                new Alert(Alert.AlertType.INFORMATION,
                        "Kontua sortuta. Pasahitza: " + azkenPasahitza).showAndWait();
            });
            return;
        }


        Map<String, Object> changes = new LinkedHashMap<>();
        if (!newRol.equals(u.rol())) changes.put("Rol", newRol);
        if (!newIzena.equals(u.izena())) changes.put("Izena", newIzena);
        if (pendingPass[0] != null) changes.put("Pasahitza", pendingPass[0]);

        if (changes.isEmpty()) return;

        Async.run(() -> { api.update(u.id(), changes); return pendingPass[0]; }, newPass -> {
            reload();
            if (newPass != null)
                new Alert(Alert.AlertType.INFORMATION, "Pasahitza berria: " + newPass).showAndWait();
        });

        Async.run(() -> { api.update(u.id(), changes); return true; }, r -> reload());
    }
}
