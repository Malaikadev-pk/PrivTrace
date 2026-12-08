package com.privtrace.ui;

import com.privtrace.core.TracingEngine;
import com.privtrace.ds.BloomFilter;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class ReportsView extends VBox {
    private static final int COLS = 64, ROWS = 8, CELL = 11;

    private final TracingEngine engine;
    private final Canvas bitCanvas = new Canvas(COLS * CELL, ROWS * CELL);
    private final Label nVal = new Label(), mVal = new Label(), kVal = new Label(), setVal = new Label(),
            fprVal = new Label(), sizeVal = new Label(), rawVal = new Label();

    public ReportsView(TracingEngine engine) {
        this.engine = engine;
        getStyleClass().add("view");
        setSpacing(22);

        TextField device = new TextField();
        device.setPromptText("Positive device code name");
        HBox.setHgrow(device, Priority.ALWAYS);
        Label feedback = new Label();
        feedback.setWrapText(true);

        var report = Ui.primary("Report positive");
        report.setOnAction(e -> {
            try {
                boolean added = engine.reportPositive(device.getText());
                Ui.flash(feedback, added ? "Token hashed into the Bloom filter." : "That token was already reported.", added);
                if (added) device.clear();
            } catch (IllegalArgumentException ex) {
                Ui.flash(feedback, ex.getMessage(), false);
            }
        });
        var self = Ui.ghost("I tested positive (report my code names)");
        self.setOnAction(e -> {
            int n = engine.reportSelfPositive();
            Ui.flash(feedback, n + " of your code names added to the filter.", n > 0);
        });
        var community = Ui.ghost("Simulate 25 community cases");
        community.setOnAction(e -> {
            engine.simulateCommunityCases(25);
            Ui.flash(feedback, "25 anonymous cases added.", true);
        });

        VBox reportCard = Ui.card("Health authority: report positive cases",
                Ui.muted("The server never stores a list of names. Each token is salted, hashed and folded into a single bit array."),
                new HBox(12, device, report),
                new HBox(10, self, community),
                feedback);

        GridPane stats = new GridPane();
        stats.setHgap(36);
        stats.setVgap(10);
        addRow(stats, 0, "Items inserted (n)", nVal);
        addRow(stats, 1, "Bits in array (m)", mVal);
        addRow(stats, 2, "Hash functions (k)", kVal);
        addRow(stats, 3, "Bits set to 1", setVal);
        addRow(stats, 4, "Est. false-positive rate", fprVal);
        addRow(stats, 5, "Filter size (fixed)", sizeVal);
        addRow(stats, 6, "Raw token list at full capacity", rawVal);

        VBox statsCard = Ui.card("Bloom filter statistics", stats);

        Label caption = Ui.muted("Each square is one bit of the array (first " + COLS * ROWS + " bits). Lit = 1.");
        VBox bitsCard = Ui.card("Bit array", bitCanvas, caption);

        TextField probe = new TextField();
        probe.setPromptText("Token to test, e.g. ID-EPH-BETA");
        HBox.setHgrow(probe, Priority.ALWAYS);
        Label probeResult = new Label();
        probeResult.setWrapText(true);
        var test = Ui.primary("Test lookup");
        Runnable doProbe = () -> {
            try {
                boolean hit = engine.probe(probe.getText());
                BloomFilter f = engine.filter();
                if (hit) Ui.flash(probeResult, "Possibly infected: all " + f.hashCount() + " bits are set (O(k) lookup).", false);
                else Ui.flash(probeResult, "Definitely not in the list: at least one of " + f.hashCount() + " bits is 0.", true);
            } catch (IllegalArgumentException ex) {
                Ui.flash(probeResult, ex.getMessage(), false);
            }
        };
        test.setOnAction(e -> doProbe.run());
        probe.setOnAction(e -> doProbe.run());
        VBox probeCard = Ui.card("Constant-time lookup", new HBox(12, probe, test), probeResult);

        getChildren().addAll(
                Ui.header("Infection Reports", "Space-saving Bloom filter shared by the server"),
                reportCard, statsCard, bitsCard, probeCard);
        engine.addListener(this::refresh);
        refresh();
    }

    private static void addRow(GridPane g, int row, String key, Label value) {
        Label k = new Label(key);
        k.getStyleClass().add("muted");
        value.getStyleClass().add("mono-strong");
        g.add(k, 0, row);
        g.add(value, 1, row);
    }

    private void refresh() {
        BloomFilter f = engine.filter();
        nVal.setText(f.inserted() + " (capacity " + f.capacity() + ")");
        mVal.setText(String.valueOf(f.bitCount()));
        kVal.setText(String.valueOf(f.hashCount()));
        setVal.setText(f.bitsSet() + "  (" + String.format("%.1f%%", f.fillRatio() * 100) + ")");
        fprVal.setText(String.format("%.3f%%", f.estimatedFalsePositiveRate() * 100));
        sizeVal.setText(f.sizeBytes() + " bytes");
        int raw = f.capacity() * 11;
        rawVal.setText(raw + " bytes  (" + String.format("%.1fx", (double) raw / f.sizeBytes()) + " larger)");
        drawBits();
    }

    private void drawBits() {
        BloomFilter f = engine.filter();
        GraphicsContext g = bitCanvas.getGraphicsContext2D();
        g.setFill(Color.web("#0f1527"));
        g.fillRect(0, 0, bitCanvas.getWidth(), bitCanvas.getHeight());
        for (int i = 0; i < COLS * ROWS && i < f.bitCount(); i++) {
            int x = (i % COLS) * CELL, y = (i / COLS) * CELL;
            g.setFill(f.bit(i) ? Color.web("#818cf8") : Color.web("#1b2540"));
            g.fillRoundRect(x + 1, y + 1, CELL - 3, CELL - 3, 3, 3);
        }
    }
}
