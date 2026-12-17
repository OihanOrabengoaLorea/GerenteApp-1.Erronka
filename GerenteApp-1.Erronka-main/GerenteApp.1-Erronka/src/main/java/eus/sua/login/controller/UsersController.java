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
import java.util.function.Function;

public class UsersController {
    @FXML private TableView<User> table;
    private final ApiClient api = new ApiClient();

    @FXML
    private void initialize() {
        column("Kontua / Rol", User::rol);
        column("Izena", User::izena);
        column("Pasahitza", u -> String.valueOf(u.pasahitza()));
        TableColumn<User, Void> edit = new TableColumn<>("Editatu");
        edit.setCellFactory(c -> new TableCell<>() {
            private final Button btn = new Button("✎");
            private final Button bin = new Button();
            private final HBox actions = new HBox(8, btn, bin);
            {
                ImageView icon = new ImageView(new Image(
                        UsersController.class.getResourceAsStream("/papelera.png")));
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

    /** Pop-up para crear (u = null) o editar un usuario. */
    private void popUp(User u) {
        ComboBox<String> rol = new ComboBox<>();
        rol.setEditable(true);
        rol.setMaxWidth(Double.MAX_VALUE);
        rol.getItems().addAll("biltegizain", "zerbitzaria", "sukaldaria");
        TextField izena = new TextField();
        TextField pass = new TextField();

        // Se muestran solo las 4 cifras; el ID se antepone solo
        String oldDigits = "";
        if (u != null) {
            String id = String.valueOf(u.id());
            String full = String.valueOf(u.pasahitza());
            if (full.startsWith(id) && full.length() == id.length() + 4)
                oldDigits = full.substring(id.length());
            rol.setValue(u.rol());
            izena.setText(u.izena());
            pass.setText(oldDigits);
        }
        String passLabel = u == null ? "4 números (delante irá su ID)"
                : "4 números (delante va el ID " + u.id() + ")";

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(u == null ? "Kontua gehitu" : "Kontua editatu");
        dialog.initOwner(table.getScene().getWindow());
        ButtonType ok = new ButtonType(u == null ? "Gehitu" : "Eguneratu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);
        VBox form = new VBox(8, new Label("Rol"), rol, new Label("Izena"), izena,
                new Label(passLabel), pass);
        form.setPrefWidth(300);
        dialog.getDialogPane().setContent(form);

        String original = oldDigits;
        dialog.getDialogPane().lookupButton(ok).addEventFilter(ActionEvent.ACTION, e -> {
            // Al editar, dejar vacío significa no cambiar la contraseña
            boolean passOk = pass.getText().matches("\\d{4}")
                    || (u != null && original.isEmpty() && pass.getText().isEmpty());
            if (rol.getEditor().getText().isBlank() || izena.getText().isBlank() || !passOk) {
                e.consume();
                new Alert(Alert.AlertType.WARNING,
                        "Rellena rol y nombre, y escribe 4 números.").showAndWait();
            }
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ok) return;
        String newRol = rol.getEditor().getText().trim();
        String newIzena = izena.getText().trim();
        String digits = pass.getText();

        if (u == null) {
            Async.run(() -> { api.create(newRol, newIzena, digits); return true; }, r -> reload());
            return;
        }
        Map<String, Object> changes = new LinkedHashMap<>();
        if (!newRol.equals(u.rol())) changes.put("Rol", newRol);
        if (!newIzena.equals(u.izena())) changes.put("Izena", newIzena);
        if (!digits.equals(original)) changes.put("Pasahitza", u.id() + digits);
        Async.run(() -> { api.update(u.id(), changes); return true; }, r -> reload());
    }
}
