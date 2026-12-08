package com.privtrace.ui;

import com.privtrace.core.TracingEngine;
import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        TracingEngine engine = new TracingEngine();

        Map<String, ScrollPane> pages = new LinkedHashMap<>();
        pages.put("Dashboard", page(new DashboardView(engine)));
        pages.put("Record Contacts", page(new ContactView(engine)));
        pages.put("Infection Reports", page(new ReportsView(engine)));
        pages.put("Exposure Alerts", page(new AlertsView(engine)));
        pages.put("Privacy Engine", page(new PrivacyView(engine)));
        pages.put("Proximity Graph", page(new GraphView(engine)));

        StackPane content = new StackPane();
        content.getStyleClass().add("content");

        Label brand = new Label("PrivTrace");
        brand.getStyleClass().add("brand");
        Label sub = new Label("Privacy-preserving contact tracing");
        sub.getStyleClass().add("brand-sub");
        VBox brandBox = new VBox(2, brand, sub);
        brandBox.getStyleClass().add("brand-box");

        VBox sidebar = new VBox(6);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(250);
        sidebar.getChildren().add(brandBox);

        ToggleGroup group = new ToggleGroup();
        ToggleButton first = null;
        for (String name : pages.keySet()) {
            ToggleButton b = new ToggleButton(name);
            b.getStyleClass().add("nav-button");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setToggleGroup(group);
            b.setUserData(name);
            sidebar.getChildren().add(b);
            if (first == null) first = b;
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label footer = new Label("Local simulation only.\nNo names, no phone numbers,\nno GPS locations stored.");
        footer.getStyleClass().add("footer");
        sidebar.getChildren().addAll(spacer, footer);

        group.selectedToggleProperty().addListener((obs, old, sel) -> {
            if (sel == null) {
                if (old != null) old.setSelected(true);
                return;
            }
            content.getChildren().setAll(pages.get((String) sel.getUserData()));
        });
        first.setSelected(true);

        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-pane");
        root.setLeft(sidebar);
        root.setCenter(content);

        Scene scene = new Scene(root, 1200, 780);
        scene.getStylesheets().add(getClass().getResource("/com/privtrace/style.css").toExternalForm());
        stage.setTitle("PrivTrace - Privacy Preserving Contact Tracing");
        stage.setMinWidth(1000);
        stage.setMinHeight(660);
        stage.setScene(scene);
        stage.show();
    }

    private static ScrollPane page(Node view) {
        ScrollPane sp = new ScrollPane(view);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.getStyleClass().add("page-scroll");
        return sp;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
