package eus.sua.login.controller;

import eus.sua.login.model.Db;
import eus.sua.login.model.Db.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class UsersController {
    @FXML private TableView<User> table;

    @FXML
    private void initialize() {
        column("Kontua / Rol", User::rol);
        column("Izena", User::izena);
        column("Pasahitza", u -> String.valueOf(u.pasahitza()));
        TableColumn<User, Void> edit = new TableColumn<>("Editatu");
        edit.setCellFactory(c -> new TableCell<>() {
            private final Button btn = new Button("✎");
            {
                btn.getStyleClass().add("ghost-btn");
                btn.setOnAction(e -> popUp(getTableRow().getItem()));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btn);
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
        Async.run(Db::users, list -> table.getItems().setAll(list));
    }

    @FXML private void onAdd() { popUp(null); }

    /** Pop-up para crear (u = null), editar o eliminar un usuario. */
    private void popUp(User u) {
        ComboBox<String> rol = new ComboBox<>();
        rol.setEditable(true);
        rol.setMaxWidth(Double.MAX_VALUE);
        rol.getItems().addAll("biltegizain", "zerbitzaria", "sukaldaria");
        table.getItems().stream()
                .map(User::rol)
                .filter(r -> !rol.getItems().contains(r))
                .distinct()
                .forEach(rol.getItems()::add);

        TextField izena = new TextField();
        TextField pass = new TextField();

        if (u != null) {
            rol.setValue(u.rol());
            izena.setText(u.izena());
            pass.setText(String.valueOf(u.pasahitza()));
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(u == null ? "Kontua gehitu" : "Kontua editatu");
        dialog.initOwner(table.getScene().getWindow());

        ButtonType ok = new ButtonType(u == null ? "Gehitu" : "Eguneratu", ButtonBar.ButtonData.OK_DONE);
        ButtonType delete = new ButtonType("Ezabatu", ButtonBar.ButtonData.LEFT);
        dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);
        if (u != null) dialog.getDialogPane().getButtonTypes().add(delete);

        VBox form = new VBox(8, new Label("Rol"), rol, new Label("Izena"), izena,
                new Label("Pasahitza"), pass);
        form.setPrefWidth(300);
        dialog.getDialogPane().setContent(form);

        dialog.getDialogPane().lookupButton(ok).addEventFilter(ActionEvent.ACTION, e -> {
            if (rol.getEditor().getText().isBlank() || izena.getText().isBlank()
                    || !pass.getText().matches("\\d{1,9}")) {
                e.consume();
                new Alert(Alert.AlertType.WARNING,
                        "Rellena todos los campos. La contraseña debe ser numérica.").showAndWait();
            }
        });

        ButtonType result = dialog.showAndWait().orElse(ButtonType.CANCEL);

        if (result == delete) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar a " + u.izena() + "?");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                Async.run(() -> { Db.delete(u.id()); return true; }, r -> reload());
            }
            return;
        }
        if (result != ok) return;

        String newRol = rol.getEditor().getText().trim();
        String newIzena = izena.getText().trim();
        int newPass = Integer.parseInt(pass.getText());

        if (u == null) {
            User created = new User(0, newRol, newIzena, newPass);
            Async.run(() -> { Db.save(created); return true; }, r -> reload());
            return;
        }

        Map<String, Object> changes = new LinkedHashMap<>();
        if (!newRol.equals(u.rol())) changes.put("rol", newRol);
        if (!newIzena.equals(u.izena())) changes.put("izena", newIzena);
        if (newPass != u.pasahitza()) changes.put("pasahitza", newPass);

        Async.run(() -> { Db.update(u.id(), changes); return true; }, r -> reload());
    }
}