package com.privtrace.ui;

import com.privtrace.core.ContactRow;
import com.privtrace.core.PseudonymGenerator;
import com.privtrace.core.TracingEngine;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ContactView extends VBox {
    private final TracingEngine engine;
    private final TableView<ContactRow> table = new TableView<>();
    private final TextArea adjacency = new TextArea();

    public ContactView(TracingEngine engine) {
        this.engine = engine;
        getStyleClass().add("view");
        setSpacing(22);

        TextField device = new TextField();
        device.setPromptText("Nearby device code name, e.g. ID-EPH-BETA");
        HBox.setHgrow(device, Priority.ALWAYS);
        TextField minutes = new TextField();
        minutes.setPromptText("Minutes together");
        minutes.setPrefWidth(160);
        Label feedback = new Label();
        feedback.setWrapText(true);

        var record = Ui.primary("Record contact");
        var random = Ui.ghost("Random nearby device");
        random.setOnAction(e -> device.setText(PseudonymGenerator.next()));
        Runnable submit = () -> {
            try {
                String id = engine.recordContact(device.getText(), minutes.getText());
                Ui.flash(feedback, "Saved contact with " + id + " in the adjacency list.", true);
                device.clear();
                minutes.clear();
            } catch (IllegalArgumentException ex) {
                Ui.flash(feedback, ex.getMessage(), false);
            }
        };
        record.setOnAction(e -> submit.run());
        minutes.setOnAction(e -> submit.run());

        VBox form = Ui.card("Record a contact event",
                Ui.muted("Only a code name and a duration are stored. The place where you met is never asked for or saved."),
                new HBox(12, device, minutes),
                new HBox(10, record, random),
                feedback);

        TableColumn<ContactRow, String> c1 = new TableColumn<>("Device code name");
        c1.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().id()));
        c1.setPrefWidth(280);
        TableColumn<ContactRow, Number> c2 = new TableColumn<>("Total minutes together");
        c2.setCellValueFactory(d -> new ReadOnlyIntegerWrapper(d.getValue().minutes()));
        c2.setPrefWidth(220);
        table.getColumns().add(c1);
        table.getColumns().add(c2);
        table.setPlaceholder(new Label("No contacts recorded yet"));
        table.setPrefHeight(240);
        table.setMinHeight(240);

        adjacency.setEditable(false);
        adjacency.getStyleClass().add("mono");
        adjacency.setPrefRowCount(8);

        getChildren().addAll(
                Ui.header("Record Contacts", "Bidirectional proximity graph stored as an Adjacency List"),
                form,
                Ui.card("My contacts", table),
                Ui.card("Adjacency list (live data structure)", adjacency));
        engine.addListener(this::refresh);
        refresh();
    }

    private void refresh() {
        table.getItems().setAll(engine.contactRows());
        adjacency.setText(engine.adjacencyText());
    }
}
