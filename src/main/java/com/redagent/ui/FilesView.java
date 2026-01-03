package com.redagent.ui;

import com.redagent.model.Attachment;
import com.redagent.model.Ticket;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class FilesView {
    private MainWindow mainWindow;

    public FilesView(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }

    public javafx.scene.Node getView(Ticket ticket) {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #1e1e1e;");

        // Header
        Label headerLabel = new Label("Dateien");
        headerLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        container.getChildren().add(headerLabel);

        // Dateien-Container
        VBox filesContainer = new VBox(10);
        filesContainer.setPadding(new Insets(10, 0, 10, 0));
        loadAttachments(ticket.getId(), filesContainer);

        ScrollPane scrollPane = new ScrollPane(filesContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #1e1e1e; -fx-border-color: #B02B2C;");
        scrollPane.setPrefHeight(600);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        container.getChildren().add(scrollPane);

        return container;
    }

    private void loadAttachments(int ticketId, VBox container) {
        container.getChildren().clear();
        
        Label loadingLabel = new Label("Lade Dateien...");
        loadingLabel.setStyle("-fx-text-fill: #888888;");
        container.getChildren().add(loadingLabel);

        CompletableFuture.supplyAsync(() -> {
            try {
                return mainWindow.getRedmineClient().getAttachments(ticketId);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }).thenAccept(attachments -> {
            javafx.application.Platform.runLater(() -> {
                container.getChildren().clear();
                
                if (attachments == null || attachments.isEmpty()) {
                    Label noFilesLabel = new Label("Keine Dateien vorhanden");
                    noFilesLabel.setStyle("-fx-text-fill: #888888; -fx-font-size: 14px;");
                    container.getChildren().add(noFilesLabel);
                } else {
                    for (Attachment attachment : attachments) {
                        VBox fileBox = createFileBox(attachment);
                        container.getChildren().add(fileBox);
                    }
                }
            });
        });
    }

    private VBox createFileBox(Attachment attachment) {
        VBox fileBox = new VBox(8);
        fileBox.setPadding(new Insets(15));
        fileBox.setStyle("-fx-background-color: #2b2b2b; -fx-background-radius: 8px; -fx-border-color: #3b3b3b;");

        Label filenameLabel = new Label("📎 " + attachment.getFilename());
        filenameLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");

        String sizeStr = formatFileSize(attachment.getFilesize());
        String dateStr = attachment.getCreatedOn() != null 
            ? attachment.getCreatedOn().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
            : "Unbekannt";
        
        Label infoLabel = new Label("Hochgeladen von: " + attachment.getAuthor() + " | " + dateStr + " | " + sizeStr);
        infoLabel.setStyle("-fx-text-fill: #888888; -fx-font-size: 12px;");

        if (attachment.getCommentId() != null) {
            Label commentLabel = new Label("Zu Kommentar #" + attachment.getCommentId());
            commentLabel.setStyle("-fx-text-fill: #B02B2C; -fx-font-size: 12px;");
            fileBox.getChildren().add(commentLabel);
        }

        javafx.scene.control.Button downloadButton = new javafx.scene.control.Button("Öffnen");
        downloadButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 8px 16px;");
        downloadButton.setOnMouseEntered(e -> downloadButton.setStyle("-fx-background-color: #C9302C; -fx-text-fill: white; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 8px 16px;"));
        downloadButton.setOnMouseExited(e -> downloadButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 8px 16px;"));
        downloadButton.setOnAction(e -> {
            try {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(attachment.getContentUrl()));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        fileBox.getChildren().addAll(filenameLabel, infoLabel, downloadButton);

        return fileBox;
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }
}

