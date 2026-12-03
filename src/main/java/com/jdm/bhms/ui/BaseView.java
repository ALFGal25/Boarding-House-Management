package com.jdm.bhms.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Parent of every screen: gives the same page padding, title, subtitle and action area. */
public abstract class BaseView extends VBox {
    private final HBox actions = new HBox(10);

    protected BaseView(String title, String subtitle) {
        super(18);
        setPadding(new Insets(28, 32, 28, 32));
        getStyleClass().add("page");

        Label t = new Label(title);
        t.getStyleClass().add("page-title");
        Label s = new Label(subtitle);
        s.getStyleClass().add("page-subtitle");
        actions.setAlignment(Pos.CENTER_RIGHT);
        HBox header = new HBox(new VBox(3, t, s), Ui.spacer(), actions);
        header.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(header);
    }

    protected void addActions(Node... nodes) {
        actions.getChildren().addAll(nodes);
    }

    /** Reloads the data shown on this screen. */
    public abstract void refresh();
}
