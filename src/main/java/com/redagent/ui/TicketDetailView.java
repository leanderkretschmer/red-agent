package com.redagent.ui;

import com.redagent.model.Ticket;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class TicketDetailView {
    private MainWindow mainWindow;

    public TicketDetailView(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }

    public javafx.scene.Node getView(Ticket ticket) {
        VBox container = new VBox(20);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #1e1e1e;");

        // Header
        Label titleLabel = new Label("#" + ticket.getId() + ": " + ticket.getSubject());
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        titleLabel.setWrapText(true);
        container.getChildren().add(titleLabel);

        // Status-Badge
        HBox infoBox = new HBox(15);
        Label statusLabel = new Label("Status: " + ticket.getStatus());
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-background-color: #B02B2C; -fx-padding: 6px 12px; -fx-background-radius: 4px;");
        infoBox.getChildren().add(statusLabel);

        // Zeit-Informationen
        String timeInfo = "";
        if (ticket.getEstimatedHours() != null) {
            timeInfo += "Geschätzt: " + ticket.getEstimatedHours() + "h";
        }
        if (ticket.getSpentHours() != null) {
            if (!timeInfo.isEmpty()) timeInfo += " | ";
            timeInfo += "Verbraucht: " + String.format("%.1f", ticket.getSpentHours()) + "h";
        }
        if (!timeInfo.isEmpty()) {
            Label timeLabel = new Label(timeInfo);
            timeLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 13px;");
            infoBox.getChildren().add(timeLabel);
        }
        
        container.getChildren().add(infoBox);

        // Beschreibung
        if (ticket.getDescription() != null && !ticket.getDescription().isEmpty()) {
            Label descLabel = new Label("Beschreibung:");
            descLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10px 0 5px 0;");
            container.getChildren().add(descLabel);
            
            TextArea descriptionArea = new TextArea(ticket.getDescription());
            descriptionArea.setEditable(false);
            descriptionArea.setWrapText(true);
            descriptionArea.setPrefRowCount(5);
            descriptionArea.setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white; -fx-border-color: #3b3b3b;");
            container.getChildren().add(descriptionArea);
        }

        // Start-Button
        Button startButton = new Button("▶ Ticket starten");
        startButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-font-size: 16px; -fx-padding: 12px 24px; -fx-cursor: hand; -fx-background-radius: 6px;");
        startButton.setOnAction(e -> mainWindow.startTicket(ticket));
        startButton.setOnMouseEntered(e -> startButton.setStyle("-fx-background-color: #C9302C; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-font-size: 16px; -fx-padding: 12px 24px; -fx-cursor: hand; -fx-background-radius: 6px;"));
        startButton.setOnMouseExited(e -> startButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-font-size: 16px; -fx-padding: 12px 24px; -fx-cursor: hand; -fx-background-radius: 6px;"));
        
        HBox buttonBox = new HBox();
        buttonBox.getChildren().add(startButton);
        container.getChildren().add(buttonBox);

        // Hinweis für Menüleiste
        Label hintLabel = new Label("💡 Verwenden Sie die Menüleiste rechts für Kommentare, Dateien und Einstellungen");
        hintLabel.setStyle("-fx-text-fill: #888888; -fx-font-size: 12px; -fx-padding: 20px 0 0 0;");
        hintLabel.setWrapText(true);
        container.getChildren().add(hintLabel);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #1e1e1e;");
        scrollPane.setPrefHeight(600);

        return scrollPane;
    }
}
