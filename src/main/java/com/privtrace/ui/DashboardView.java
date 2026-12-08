package com.privtrace.ui;

import com.privtrace.core.Release;
import com.privtrace.core.TracingEngine;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class DashboardView extends VBox {
    private final TracingEngine engine;
    private final Label myId = new Label();
    private final Label contactsVal = new Label();
    private final Label edgesVal = new Label();
    private final Label bloomVal = new Label();
    private final Label realVal = new Label();
    private final Label noisyVal = new Label();
    private final Label alertsVal = new Label();
    private final ListView<String> logList = new ListView<>();

    public DashboardView(TracingEngine engine) {
        this.engine = engine;
        getStyleClass().add("view");
        setSpacing(22);

        FlowPane stats = new FlowPane(16, 16);
        stats.getChildren().addAll(
                Ui.stat("CONTACTS RECORDED", contactsVal, "accent-indigo"),
                Ui.stat("PROXIMITY EDGES", edgesVal, "accent-cyan"),
                Ui.stat("BLOOM FILTER FILL", bloomVal, "accent-violet"),
                Ui.stat("EXPOSURE ALERTS", alertsVal, "accent-red"),
                Ui.stat("REAL CASES (PRIVATE)", realVal, "accent-green"),
                Ui.stat("PUBLIC CASES (NOISY)", noisyVal, "accent-amber"));

        myId.getStyleClass().add("big-id");
        Label hint = Ui.muted("Your code name rotates. No real name, phone number or GPS position is ever stored or sent.");

        var rotate = Ui.primary("Rotate code name");
        rotate.setOnAction(e -> engine.rotateId());
        var demo = Ui.ghost("Load demo data");
        demo.setOnAction(e -> engine.loadDemoData());
        var reset = Ui.ghost("Reset simulator");
        reset.setOnAction(e -> engine.resetAll());

        Timeline auto = new Timeline(new KeyFrame(Duration.minutes(5), e -> engine.rotateId()));
        auto.setCycleCount(Animation.INDEFINITE);
        CheckBox autoRotate = new CheckBox("Auto-rotate every 5 minutes");
        autoRotate.selectedProperty().addListener((o, was, on) -> {
            if (on) auto.play(); else auto.stop();
        });

        VBox device = Ui.card("This device", myId, hint, new HBox(10, rotate, demo, reset), autoRotate);

        logList.setPrefHeight(240);
        VBox activity = Ui.card("Activity", logList);

        getChildren().addAll(Ui.header("Dashboard", "Privacy-preserving contact tracing simulator"), stats, device, activity);
        engine.addListener(this::refresh);
        refresh();
    }

    private void refresh() {
        myId.setText(engine.currentId());
        contactsVal.setText(String.valueOf(engine.contactRows().size()));
        edgesVal.setText(String.valueOf(engine.graph().edgeCount()));
        bloomVal.setText(String.format("%.1f%%", engine.filter().fillRatio() * 100));
        alertsVal.setText(engine.hasChecked() ? String.valueOf(engine.alertCount()) : "-");
        realVal.setText(String.valueOf(engine.trueCount()));
        Release r = engine.latestRelease();
        noisyVal.setText(r == null ? "-" : String.valueOf(r.noisy()));
        logList.getItems().setAll(engine.activity());
    }
}
