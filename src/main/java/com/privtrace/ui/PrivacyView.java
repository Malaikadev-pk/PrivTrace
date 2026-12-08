package com.privtrace.ui;

import com.privtrace.core.Release;
import com.privtrace.core.TracingEngine;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class PrivacyView extends VBox {
    private final TracingEngine engine;
    private final Slider epsilon = new Slider(0.1, 3.0, 1.0);
    private final Label epsLabel = new Label();
    private final Label realVal = new Label();
    private final Label noisyVal = new Label();
    private final Label budgetVal = new Label();
    private final XYChart.Series<Number, Number> realSeries = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> noisySeries = new XYChart.Series<>();

    public PrivacyView(TracingEngine engine) {
        this.engine = engine;
        getStyleClass().add("view");
        setSpacing(22);

        FlowPane stats = new FlowPane(16, 16);
        stats.getChildren().addAll(
                Ui.stat("REAL INFECTION COUNT", realVal, "accent-green"),
                Ui.stat("PRIVATE NOISY COUNT", noisyVal, "accent-amber"),
                Ui.stat("EPSILON SPENT", budgetVal, "accent-violet"));

        epsilon.setShowTickLabels(true);
        epsilon.setShowTickMarks(true);
        epsilon.setMajorTickUnit(0.5);
        epsilon.setMinorTickCount(4);
        epsilon.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(epsilon, Priority.ALWAYS);
        epsilon.valueProperty().addListener((o, a, b) -> updateEpsLabel());
        updateEpsLabel();

        var publish = Ui.primary("Publish public report");
        publish.setOnAction(e -> engine.publishReport(epsilon.getValue()));
        var publish10 = Ui.ghost("Publish x10 (demo)");
        publish10.setOnAction(e -> {
            for (int i = 0; i < 10; i++) engine.publishReport(epsilon.getValue());
        });

        VBox control = Ui.card("Laplacian differential privacy engine",
                Ui.muted("Noise drawn from Laplace(0, 1/epsilon) is added to the count before it is published. Small epsilon = stronger privacy, more noise."),
                epsilon, epsLabel, new HBox(10, publish, publish10));

        NumberAxis x = new NumberAxis();
        x.setLabel("Published report #");
        x.setTickUnit(1);
        x.setMinorTickVisible(false);
        x.setForceZeroInRange(false);
        NumberAxis y = new NumberAxis();
        y.setLabel("Infection count");
        LineChart<Number, Number> chart = new LineChart<>(x, y);
        chart.setAnimated(false);
        chart.setPrefHeight(340);
        realSeries.setName("Real (private)");
        noisySeries.setName("Noisy (public)");
        chart.getData().add(realSeries);
        chart.getData().add(noisySeries);

        getChildren().addAll(
                Ui.header("Privacy Engine", "Publish accurate trends without exposing any single person"),
                stats, control, Ui.card("Real vs. noisy count", chart));
        engine.addListener(this::refresh);
        refresh();
    }

    private void updateEpsLabel() {
        double e = epsilon.getValue();
        epsLabel.setText(String.format("epsilon = %.2f     noise scale b = %.2f     typical error about +/-%.1f cases",
                e, 1.0 / e, engine.expectedError(e)));
        epsLabel.getStyleClass().remove("mono-strong");
        epsLabel.getStyleClass().add("mono-strong");
    }

    private void refresh() {
        realVal.setText(String.valueOf(engine.trueCount()));
        Release last = engine.latestRelease();
        noisyVal.setText(last == null ? "-" : String.valueOf(last.noisy()));
        budgetVal.setText(String.format("%.1f", engine.epsilonSpent()));
        realSeries.getData().clear();
        noisySeries.getData().clear();
        for (Release r : engine.releases()) {
            realSeries.getData().add(new XYChart.Data<Number, Number>(r.index(), r.real()));
            noisySeries.getData().add(new XYChart.Data<Number, Number>(r.index(), r.noisy()));
        }
    }
}
