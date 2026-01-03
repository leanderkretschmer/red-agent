package com.redagent.ui;

import com.redagent.model.Ticket;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class TicketListView {
    private MainWindow mainWindow;
    private ListView<Ticket> ticketList;

    public TicketListView(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.ticketList = new ListView<>();
        ticketList.setCellFactory(param -> new TicketListCell());
        ticketList.setStyle("-fx-background-color: #1e1e1e; -fx-border-color: #B02B2C;");
        ticketList.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Ticket selected = ticketList.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    mainWindow.showTicketDetails(selected);
                }
            }
        });
    }

    public void updateTickets(List<Ticket> tickets) {
        ticketList.getItems().clear();
        ticketList.getItems().addAll(tickets);
    }

    public javafx.scene.Node getView() {
        Label headerLabel = new Label("Zugewiesene Tickets");
        headerLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        
        VBox container = new VBox(15);
        container.setPadding(new Insets(0));
        container.setStyle("-fx-background-color: #1e1e1e;");
        container.getChildren().addAll(headerLabel, ticketList);
        VBox.setVgrow(ticketList, Priority.ALWAYS);
        
        return container;
    }

    private class TicketListCell extends ListCell<Ticket> {
        @Override
        protected void updateItem(Ticket ticket, boolean empty) {
            super.updateItem(ticket, empty);
            
            if (empty || ticket == null) {
                setText(null);
                setGraphic(null);
            } else {
                VBox vbox = new VBox(8);
                vbox.setPadding(new Insets(12));
                vbox.setStyle("-fx-background-color: #2b2b2b; -fx-background-radius: 6px; -fx-border-color: #4a2a2a;");
                
                Label subjectLabel = new Label("#" + ticket.getId() + ": " + ticket.getSubject());
                subjectLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
                subjectLabel.setWrapText(true);
                
                HBox infoBox = new HBox(12);
                Label statusLabel = new Label(ticket.getStatus());
                statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold; " +
                        "-fx-background-color: #B02B2C; -fx-padding: 4px 8px; -fx-background-radius: 3px;");
                
                String timeInfo = "";
                if (ticket.getEstimatedHours() != null) {
                    timeInfo += "Est: " + ticket.getEstimatedHours() + "h";
                }
                if (ticket.getSpentHours() != null) {
                    if (!timeInfo.isEmpty()) timeInfo += " | ";
                    timeInfo += "Spent: " + String.format("%.1f", ticket.getSpentHours()) + "h";
                }
                Label timeLabel = new Label(timeInfo);
                timeLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 11px;");
                
                infoBox.getChildren().addAll(statusLabel, timeLabel);
                HBox.setHgrow(timeLabel, Priority.ALWAYS);
                
                vbox.getChildren().addAll(subjectLabel, infoBox);
                setGraphic(vbox);
                setStyle("-fx-background-color: transparent; -fx-padding: 5px;");
            }
        }
    }
}
