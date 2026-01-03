package com.redagent.ui;

import com.redagent.model.Ticket;
import com.redagent.redmine.RedmineClient;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class TicketSettingsView {
    private static final Logger logger = LoggerFactory.getLogger(TicketSettingsView.class);
    private MainWindow mainWindow;

    public TicketSettingsView(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }

    public javafx.scene.Node getView(Ticket ticket) {
        VBox container = new VBox(20);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #1e1e1e;");

        // Header
        Label headerLabel = new Label("Ticket-Einstellungen");
        headerLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        container.getChildren().add(headerLabel);

        // Ticket-Info
        Label ticketInfoLabel = new Label("Ticket #" + ticket.getId() + ": " + ticket.getSubject());
        ticketInfoLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 16px;");
        container.getChildren().add(ticketInfoLabel);

        // Zugewiesene Person
        VBox assigneeBox = new VBox(8);
        Label assigneeLabel = new Label("Zugewiesene Person:");
        assigneeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        
        ComboBox<String> assigneeComboBox = new ComboBox<>();
        assigneeComboBox.setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white; -fx-border-color: #3b3b3b;");
        assigneeComboBox.setPrefWidth(300);
        loadUsers(assigneeComboBox, ticket);
        
        assigneeBox.getChildren().addAll(assigneeLabel, assigneeComboBox);
        container.getChildren().add(assigneeBox);

        // Status
        VBox statusBox = new VBox(8);
        Label statusLabel = new Label("Status:");
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        
        ComboBox<String> statusComboBox = new ComboBox<>();
        statusComboBox.setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white; -fx-border-color: #3b3b3b;");
        statusComboBox.setPrefWidth(300);
        loadStatuses(statusComboBox, ticket);
        
        statusBox.getChildren().addAll(statusLabel, statusComboBox);
        container.getChildren().add(statusBox);

        // Geschätzte Stunden
        VBox estimatedHoursBox = new VBox(8);
        Label estimatedLabel = new Label("Geschätzte Stunden:");
        estimatedLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        
        TextField estimatedField = new TextField();
        estimatedField.setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white; -fx-border-color: #3b3b3b;");
        estimatedField.setPrefWidth(300);
        if (ticket.getEstimatedHours() != null) {
            estimatedField.setText(String.valueOf(ticket.getEstimatedHours()));
        }
        estimatedField.setPromptText("z.B. 8");
        
        estimatedHoursBox.getChildren().addAll(estimatedLabel, estimatedField);
        container.getChildren().add(estimatedHoursBox);

        // Speichern-Button
        Button saveButton = new Button("Änderungen speichern");
        saveButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12px 24px; -fx-cursor: hand;");
        saveButton.setOnMouseEntered(e -> saveButton.setStyle("-fx-background-color: #C9302C; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12px 24px; -fx-cursor: hand;"));
        saveButton.setOnMouseExited(e -> saveButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12px 24px; -fx-cursor: hand;"));
        saveButton.setOnAction(e -> {
            saveTicketSettings(ticket, assigneeComboBox.getValue(), statusComboBox.getValue(), estimatedField.getText());
        });
        
        container.getChildren().add(saveButton);

        return container;
    }

    private void loadUsers(ComboBox<String> comboBox, Ticket ticket) {
        CompletableFuture.supplyAsync(() -> {
            try {
                return mainWindow.getRedmineClient().getUsers();
            } catch (Exception e) {
                logger.error("Error loading users", e);
                return List.<String>of();
            }
        }).thenAccept(users -> {
            javafx.application.Platform.runLater(() -> {
                comboBox.getItems().addAll(users);
                // Setze aktuellen Wert falls vorhanden
            });
        });
    }

    private void loadStatuses(ComboBox<String> comboBox, Ticket ticket) {
        CompletableFuture.supplyAsync(() -> {
            try {
                return mainWindow.getRedmineClient().getStatuses();
            } catch (Exception e) {
                logger.error("Error loading statuses", e);
                return List.<String>of();
            }
        }).thenAccept(statuses -> {
            javafx.application.Platform.runLater(() -> {
                comboBox.getItems().addAll(statuses);
                comboBox.setValue(ticket.getStatus());
            });
        });
    }

    private void saveTicketSettings(Ticket ticket, String assignee, String status, String estimatedHours) {
        CompletableFuture.runAsync(() -> {
            try {
                Integer assignedToId = null; // TODO: Map assignee name to ID
                Integer statusId = null; // TODO: Map status name to ID
                Integer estimatedHoursInt = null;
                
                if (estimatedHours != null && !estimatedHours.trim().isEmpty()) {
                    try {
                        estimatedHoursInt = Integer.parseInt(estimatedHours.trim());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Geschätzte Stunden muss eine Zahl sein");
                    }
                }
                
                mainWindow.getRedmineClient().updateTicket(ticket.getId(), assignedToId, statusId, estimatedHoursInt);
                
                logger.info("Saving ticket settings for ticket #{}", ticket.getId());
                javafx.application.Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Erfolg");
                    alert.setHeaderText("Einstellungen gespeichert");
                    alert.setContentText("Die Ticket-Einstellungen wurden erfolgreich aktualisiert.");
                    alert.showAndWait();
                    // Aktualisiere Ticket-Ansicht
                    mainWindow.showTicketDetails(ticket);
                });
            } catch (Exception e) {
                logger.error("Error saving ticket settings", e);
                javafx.application.Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Fehler");
                    alert.setHeaderText("Einstellungen konnten nicht gespeichert werden");
                    alert.setContentText(e.getMessage());
                    alert.showAndWait();
                });
            }
        });
    }
}

