package com.trackinglab;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Main extends Application {
    private static final int WIDTH = 600;
    private static final int HEIGHT = 400;
    private static final int SCALE = 2;
    
    private RadarDataGenerator generator = new RadarDataGenerator(WIDTH, HEIGHT);
    private Tracker tracker = new Tracker();
    private TextArea logArea;
    private Label statusLabel;
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        
        Canvas canvas = new Canvas(WIDTH * SCALE, HEIGHT * SCALE);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.scale(SCALE, SCALE);

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(120);
        logArea.setStyle("-fx-control-inner-background: #000; -fx-text-fill: #0f0; -fx-font-family: 'Consolas';");
        
        VBox sidePanel = new VBox(15);
        sidePanel.setPrefWidth(200);
        sidePanel.setPadding(new Insets(15));
        sidePanel.setStyle("-fx-background-color: #1a1a1a; -fx-border-color: #333;");

        Text title = new Text("CONTROL PANEL");
        title.setFill(Color.LIME);
        title.setFont(Font.font("Verdana", 16));

        // Sekcja Prędkości
        VBox speedBox = new VBox(5);
        Label speedLbl = new Label("Prędkość obiektów:");
        speedLbl.setTextFill(Color.WHITE);
        HBox speedBtns = new HBox(5);
        Button speedUp = new Button("+");
        Button speedDown = new Button("-");
        speedUp.setOnAction(e -> { generator.adjustSpeed(0.2); addLog("Zwiększono prędkość: " + String.format("%.1f", generator.getSpeedMultiplier())); });
        speedDown.setOnAction(e -> { generator.adjustSpeed(-0.2); addLog("Zmniejszono prędkość: " + String.format("%.1f", generator.getSpeedMultiplier())); });
        speedBtns.getChildren().addAll(speedDown, speedUp);
        speedBox.getChildren().addAll(speedLbl, speedBtns);

        // Sekcja Dodawania
        VBox addBox = new VBox(5);
        Label addLbl = new Label("Dodaj obiekt:");
        addLbl.setTextFill(Color.WHITE);
        Button addSmall = new Button("Mały (Szybki)");
        Button addLarge = new Button("Duży (Wolny)");
        addSmall.setMaxWidth(Double.MAX_VALUE);
        addLarge.setMaxWidth(Double.MAX_VALUE);
        addSmall.setOnAction(e -> { generator.addObject(false); addLog("Dodano mały obiekt."); });
        addLarge.setOnAction(e -> { generator.addObject(true); addLog("Dodano duży obiekt."); });
        addBox.getChildren().addAll(addLbl, addSmall, addLarge);

        // Sekcja Warp
        Button warpBtn = new Button("WARP JUMP");
        warpBtn.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white; -fx-font-weight: bold;");
        warpBtn.setMaxWidth(Double.MAX_VALUE);
        warpBtn.setOnAction(e -> { generator.teleportObjects(); addLog("!!! WARP !!!"); });

        statusLabel = new Label();
        statusLabel.setTextFill(Color.CYAN);
        statusLabel.setWrapText(true);

        sidePanel.getChildren().addAll(title, speedBox, addBox, warpBtn, statusLabel);

        root.setCenter(canvas);
        root.setBottom(logArea);
        root.setRight(sidePanel);

        AnimationTimer timer = new AnimationTimer() {
            private long lastUpdate = 0;
            @Override
            public void handle(long now) {
                if (now - lastUpdate >= 40_000_000) { // ~25 FPS
                    updateAndDraw(gc);
                    lastUpdate = now;
                }
            }
        };
        timer.start();

        primaryStage.setTitle("Radar Tracking System - Interactive");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
        addLog("System gotowy.");
    }

    private void addLog(String message) {
        String timestamp = LocalTime.now().format(timeFormatter);
        logArea.appendText("[" + timestamp + "] " + message + "\n");
        logArea.setScrollTop(Double.MAX_VALUE);
    }

    private void updateAndDraw(GraphicsContext gc) {
        int[][] rawData = generator.generateFrame();
        int threshold = OtsuThresholder.calculateThreshold(rawData);
        boolean[][] binary = OtsuThresholder.applyThreshold(rawData, threshold);
        List<BlobDetector.Blob> blobs = BlobDetector.detectBlobs(binary);
        tracker.processDetections(blobs);
        List<Tracker.Track> activeTracks = tracker.getTracks();

        statusLabel.setText(String.format("Status:\nObiekty: %d\nŚledzone: %d\nPrędkość: %.1fx", 
                generator.getObjectCount(), activeTracks.size(), generator.getSpeedMultiplier()));

        gc.setFill(Color.web("#000500"));
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        // Siatka
        gc.setStroke(Color.web("#002200"));
        gc.setLineWidth(0.5);
        for(int i=0; i<WIDTH; i+=50) gc.strokeLine(i, 0, i, HEIGHT);
        for(int i=0; i<HEIGHT; i+=50) gc.strokeLine(0, i, WIDTH, i);

        // Sygnał
        for (int y = 0; y < HEIGHT; y += 2) {
            for (int x = 0; x < WIDTH; x += 2) {
                int val = rawData[y][x];
                if (val > 40) {
                    gc.setFill(Color.rgb(0, 255, 0, Math.min(1.0, val/255.0) * 0.3));
                    gc.fillRect(x, y, 2, 2);
                }
            }
        }

        // Ścieżki
        for (Tracker.Track track : activeTracks) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(2);
            gc.strokeOval(track.x - 10, track.y - 10, 20, 20);
            gc.setFill(Color.WHITE);
            gc.fillText("ID:" + track.id, track.x + 12, track.y);

            for (int i = 1; i < track.history.size(); i++) {
                double alpha = (double) i / track.history.size();
                gc.setStroke(Color.rgb(0, 255, 255, alpha * 0.6));
                double[] p1 = track.history.get(i-1);
                double[] p2 = track.history.get(i);
                gc.strokeLine(p1[0], p1[1], p2[0], p2[1]);
            }
        }
        
        gc.setFill(Color.rgb(0, 0, 0, 0.8));
        gc.fillRect(0, 0, WIDTH, 25);
        gc.setFill(Color.LIME);
        gc.fillText("OTS: " + threshold + " | DET: " + blobs.size() + " | SPD: " + String.format("%.1fx", generator.getSpeedMultiplier()), 10, 17);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
