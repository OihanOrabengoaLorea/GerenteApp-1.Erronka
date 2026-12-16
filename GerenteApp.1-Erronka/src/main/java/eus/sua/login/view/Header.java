package eus.sua.login.view;

import eus.sua.login.controller.Navigator;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/** Cabecera común: volver, logo, título y "Saioa itxi". */
public class Header extends HBox {
    private final Label title = new Label();
    private final Button back = new Button("← Atzera");

    public Header() {
        getStyleClass().add("header");
        ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/logo.jpg")));
        logo.setFitHeight(72);
        logo.setPreserveRatio(true);
        title.getStyleClass().add("title");
        back.getStyleClass().add("back-btn");
        back.setOnAction(e -> Navigator.goTo(Navigator.WELCOME));
        back.managedProperty().bind(back.visibleProperty());
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        Button logout = new Button("Saioa itxi");
        logout.getStyleClass().add("logout-btn");
        logout.setOnAction(e -> Navigator.goTo(Navigator.LOGIN));
        getChildren().addAll(back, logo, title, space, logout);
    }

    public String getTitle() { return title.getText(); }
    public void setTitle(String t) { title.setText(t); }
    public boolean isBack() { return back.isVisible(); }
    public void setBack(boolean b) { back.setVisible(b); }
}
