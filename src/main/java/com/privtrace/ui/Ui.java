package com.privtrace.ui;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Small helpers for building the modern card-based UI. */
final class Ui {
    private Ui() {}

    static Label h1(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("h1");
        return l;
    }

    static Label muted(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("muted");
        l.setWrapText(true);
        return l;
    }

    static VBox header(String title, String subtitle) {
        return new VBox(4, h1(title), muted(subtitle));
    }

    static VBox card(String heading, Node... content) {
        Label h = new Label(heading);
        h.getStyleClass().add("card-title");
        VBox box = new VBox(14);
        box.getStyleClass().add("card");
        box.getChildren().add(h);
        box.getChildren().addAll(content);
        return box;
    }

    static VBox stat(String caption, Label value, String accentClass) {
        Label c = new Label(caption);
        c.getStyleClass().add("stat-caption");
        value.getStyleClass().addAll("stat-value", accentClass);
        VBox b = new VBox(6, c, value);
        b.getStyleClass().add("card");
        b.setPrefWidth(210);
        b.setMinWidth(170);
        return b;
    }

    static Button primary(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("primary");
        return b;
    }

    static Button ghost(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("ghost");
        return b;
    }

    static void flash(Label label, String message, boolean ok) {
        label.setText(message);
        label.getStyleClass().removeAll("ok", "err");
        label.getStyleClass().add(ok ? "ok" : "err");
    }
}
