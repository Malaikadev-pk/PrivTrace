package com.privtrace.ui;

import com.privtrace.core.ExposureAlert;
import com.privtrace.core.TracingEngine;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class AlertsView extends VBox {
    private final TracingEngine engine;
    private final Label banner = new Label();
    private final ListView<ExposureAlert> alertList = new ListView<>();
    private final Label heapText = new Label();

    public AlertsView(TracingEngine engine) {
        this.engine = engine;
        getStyleClass().add("view");
        setSpacing(22);

        var check = Ui.primary("Check my exposure");
        check.setOnAction(e -> engine.checkExposure());

        banner.getStyleClass().add("banner");
        banner.setWrapText(true);
        banner.setMaxWidth(Double.MAX_VALUE);

        VBox top = Ui.card("Local exposure check",
                Ui.muted("Your device compares its own encounters against the server's Bloom filter. Matching happens locally; the server never learns who you met."),
                check, banner);

        alertList.setPrefHeight(340);
        alertList.setPlaceholder(new Label("No alerts"));
        alertList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(ExposureAlert a, boolean empty) {
                super.updateItem(a, empty);
                if (empty || a == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label rank = new Label("#" + (getIndex() + 1));
                rank.getStyleClass().add("rank");
                Label id = new Label(a.deviceId());
                id.getStyleClass().add("mono-strong");
                Label meta = new Label(a.minutes() + " min close contact   |   risk score " + String.format("%.1f", a.risk()));
                meta.getStyleClass().add("muted");
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                Label badge = new Label(a.level());
                badge.getStyleClass().addAll("badge", "badge-" + a.level().toLowerCase());
                HBox row = new HBox(14, rank, new VBox(2, id, meta), spacer, badge);
                row.setAlignment(Pos.CENTER_LEFT);
                setGraphic(row);
                setText(null);
            }
        });

        VBox listCard = Ui.card("Alerts, highest danger first (Max-Heap order)", alertList);

        heapText.getStyleClass().add("mono");
        heapText.setWrapText(true);
        VBox heapCard = Ui.card("Max-Heap internals",
                Ui.muted("Risk = contact duration x 1.5. The heap array in level order (root = highest risk):"),
                heapText);

        getChildren().addAll(Ui.header("Exposure Alerts", "Exposed contacts ranked from high danger to low danger"), top, listCard, heapCard);
        engine.addListener(this::refresh);
        refresh();
    }

    private void refresh() {
        alertList.getItems().setAll(engine.alerts());
        heapText.setText(engine.heapLevelOrder());
        banner.getStyleClass().removeAll("banner-ok", "banner-warn", "banner-idle");
        if (!engine.hasChecked()) {
            banner.setText("No check run yet. Press \"Check my exposure\".");
            banner.getStyleClass().add("banner-idle");
        } else if (engine.alertCount() == 0) {
            banner.setText("No exposure detected. None of your contacts match the filter.");
            banner.getStyleClass().add("banner-ok");
        } else {
            banner.setText(engine.alertCount() + " possible exposure(s) found. Bloom filters can rarely give a false alarm, so confirm with a test.");
            banner.getStyleClass().add("banner-warn");
        }
    }
}
