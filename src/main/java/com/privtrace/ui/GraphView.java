package com.privtrace.ui;

import com.privtrace.core.TracingEngine;
import com.privtrace.ds.ProximityGraph;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GraphView extends VBox {
    private final TracingEngine engine;
    private final Canvas canvas = new Canvas();
    private final StackPane holder = new StackPane(canvas);

    public GraphView(TracingEngine engine) {
        this.engine = engine;
        getStyleClass().add("view");
        setSpacing(22);

        Label me = new Label("\u25CF This device");
        me.getStyleClass().add("legend-me");
        Label flagged = new Label("\u25CF Matches infection filter");
        flagged.getStyleClass().add("legend-bad");
        Label other = new Label("\u25CF Other device");
        other.getStyleClass().add("legend-other");
        HBox legend = new HBox(22, me, flagged, other);

        holder.getStyleClass().add("canvas-card");
        holder.setMinSize(0, 460);
        holder.setPrefHeight(520);
        VBox.setVgrow(holder, Priority.ALWAYS);
        canvas.widthProperty().bind(holder.widthProperty());
        canvas.heightProperty().bind(holder.heightProperty());
        canvas.widthProperty().addListener(o -> draw());
        canvas.heightProperty().addListener(o -> draw());

        getChildren().addAll(
                Ui.header("Proximity Graph", "Relative contacts only. Edge thickness shows time spent together; there is no location data."),
                legend, holder);
        engine.addListener(this::draw);
        draw();
    }

    private void draw() {
        double w = canvas.getWidth(), h = canvas.getHeight();
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        if (w < 60 || h < 60) return;

        ProximityGraph graph = engine.graph();
        List<String> nodes = new ArrayList<>(graph.nodes());
        g.setTextAlign(TextAlignment.CENTER);
        if (nodes.isEmpty()) {
            g.setFill(Color.web("#64748b"));
            g.setFont(Font.font("System", 15));
            g.fillText("No contacts yet. Record a meeting or load demo data.", w / 2, h / 2);
            return;
        }

        String center = engine.currentId();
        List<String> ring = new ArrayList<>(nodes);
        ring.remove(center);
        Map<String, Point2D> pos = new HashMap<>();
        double cx = w / 2, cy = h / 2, radius = Math.max(60, Math.min(w, h) / 2 - 70);
        if (nodes.contains(center)) pos.put(center, new Point2D(cx, cy));
        for (int i = 0; i < ring.size(); i++) {
            double ang = 2 * Math.PI * i / ring.size() - Math.PI / 2;
            pos.put(ring.get(i), new Point2D(cx + radius * Math.cos(ang), cy + radius * Math.sin(ang)));
        }

        g.setFont(Font.font("System", FontWeight.NORMAL, 11));
        for (String a : nodes) {
            for (ProximityGraph.Edge e : graph.neighbors(a)) {
                if (a.compareTo(e.to()) >= 0) continue;
                Point2D p = pos.get(a), q = pos.get(e.to());
                if (p == null || q == null) continue;
                g.setStroke(Color.web("#6366f1", 0.55));
                g.setLineWidth(1.2 + Math.min(6, e.minutes() / 10.0));
                g.strokeLine(p.getX(), p.getY(), q.getX(), q.getY());
                g.setFill(Color.web("#94a3b8"));
                g.fillText(e.minutes() + "m", (p.getX() + q.getX()) / 2, (p.getY() + q.getY()) / 2 - 6);
            }
        }

        g.setFont(Font.font("System", FontWeight.BOLD, 11));
        for (String id : nodes) {
            Point2D p = pos.get(id);
            boolean mine = engine.isMine(id);
            boolean bad = engine.isFlagged(id);
            Color fill = bad ? Color.web("#ef4444") : mine ? Color.web("#6366f1") : Color.web("#38bdf8");
            double r = id.equals(center) ? 22 : 15;
            g.setFill(fill.deriveColor(0, 1, 1, 0.25));
            g.fillOval(p.getX() - r - 6, p.getY() - r - 6, 2 * (r + 6), 2 * (r + 6));
            g.setFill(fill);
            g.fillOval(p.getX() - r, p.getY() - r, 2 * r, 2 * r);
            g.setFill(Color.web("#e2e8f0"));
            g.fillText(id, p.getX(), p.getY() + r + 18);
        }
    }
}
