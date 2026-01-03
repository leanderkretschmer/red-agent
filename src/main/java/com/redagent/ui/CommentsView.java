package com.redagent.ui;

import com.redagent.model.Comment;
import com.redagent.model.Ticket;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class CommentsView {
    private MainWindow mainWindow;
    private ScrollPane scrollPane;

    public CommentsView(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }

    public javafx.scene.Node getView(Ticket ticket) {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #1e1e1e;");

        // Header
        Label headerLabel = new Label("Kommentare");
        headerLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        container.getChildren().add(headerLabel);

        // Kommentare-Container
        VBox commentsContainer = new VBox(10);
        commentsContainer.setPadding(new Insets(10, 0, 10, 0));
        loadComments(ticket.getId(), commentsContainer);

        scrollPane = new ScrollPane(commentsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #1e1e1e; -fx-border-color: #B02B2C;");
        scrollPane.setPrefHeight(550);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        container.getChildren().add(scrollPane);

        // Kommentar-Eingabefeld
        Label inputLabel = new Label("Neuer Kommentar:");
        inputLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 14px;");
        
        TextArea commentInput = new TextArea();
        commentInput.setPromptText("Ihren Kommentar hier eingeben...");
        commentInput.setPrefRowCount(4);
        commentInput.setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white; -fx-border-color: #3b3b3b;");

        Button sendButton = new Button("Senden");
        sendButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10px 20px; -fx-cursor: hand;");
        sendButton.setOnMouseEntered(e -> sendButton.setStyle("-fx-background-color: #C9302C; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10px 20px; -fx-cursor: hand;"));
        sendButton.setOnMouseExited(e -> sendButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10px 20px; -fx-cursor: hand;"));
        sendButton.setOnAction(e -> {
            String text = commentInput.getText().trim();
            if (!text.isEmpty()) {
                sendComment(ticket.getId(), text, null);
                commentInput.clear();
                loadComments(ticket.getId(), commentsContainer);
            }
        });

        VBox inputBox = new VBox(10);
        inputBox.getChildren().addAll(inputLabel, commentInput, sendButton);
        container.getChildren().add(inputBox);

        return container;
    }

    private void loadComments(int ticketId, VBox container) {
        container.getChildren().clear();
        
        Label loadingLabel = new Label("Lade Kommentare...");
        loadingLabel.setStyle("-fx-text-fill: #888888;");
        container.getChildren().add(loadingLabel);

        CompletableFuture.supplyAsync(() -> {
            try {
                return mainWindow.getRedmineClient().getComments(ticketId);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }).thenAccept(comments -> {
            javafx.application.Platform.runLater(() -> {
                container.getChildren().clear();
                
                if (comments == null || comments.isEmpty()) {
                    Label noCommentsLabel = new Label("Keine Kommentare vorhanden");
                    noCommentsLabel.setStyle("-fx-text-fill: #888888; -fx-font-size: 14px;");
                    container.getChildren().add(noCommentsLabel);
                } else {
                    for (Comment comment : comments) {
                        VBox commentBox = createCommentBox(comment, ticketId, container);
                        container.getChildren().add(commentBox);
                    }
                }
            });
        });
    }

    private VBox createCommentBox(Comment comment, int ticketId, VBox commentsContainer) {
        VBox commentBox = new VBox(8);
        commentBox.setPadding(new Insets(15));
        commentBox.setStyle("-fx-background-color: #2b2b2b; -fx-background-radius: 8px; -fx-border-color: #3b3b3b;");

        HBox headerBox = new HBox(10);
        Label authorLabel = new Label(comment.getAuthor());
        authorLabel.setStyle("-fx-text-fill: #B02B2C; -fx-font-weight: bold; -fx-font-size: 14px;");

        String dateStr = comment.getCreatedOn().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        Label dateLabel = new Label(dateStr);
        dateLabel.setStyle("-fx-text-fill: #888888; -fx-font-size: 12px;");

        headerBox.getChildren().addAll(authorLabel, dateLabel);
        HBox.setHgrow(dateLabel, Priority.ALWAYS);

        Label notesLabel = new Label(comment.getNotes());
        notesLabel.setStyle("-fx-text-fill: white; -fx-font-size: 13px;");
        notesLabel.setWrapText(true);

        Button replyButton = new Button("Antworten");
        replyButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-size: 12px; -fx-cursor: hand;");
        replyButton.setOnMouseEntered(e -> replyButton.setStyle("-fx-background-color: #C9302C; -fx-text-fill: white; -fx-font-size: 12px; -fx-cursor: hand;"));
        replyButton.setOnMouseExited(e -> replyButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-size: 12px; -fx-cursor: hand;"));
        replyButton.setOnAction(e -> showReplyDialog(ticketId, comment, commentsContainer));

        commentBox.getChildren().addAll(headerBox, notesLabel, replyButton);

        return commentBox;
    }

    private void showReplyDialog(int ticketId, Comment parentComment, VBox commentsContainer) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Auf Kommentar antworten");
        dialog.setHeaderText("Antwort auf Kommentar von " + parentComment.getAuthor());

        TextArea replyInput = new TextArea();
        replyInput.setPromptText("Ihre Antwort...");
        replyInput.setPrefRowCount(5);
        replyInput.setStyle("-fx-background-color: white;");

        dialog.getDialogPane().setContent(replyInput);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return replyInput.getText().trim();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(reply -> {
            if (!reply.isEmpty()) {
                sendComment(ticketId, reply, parentComment.getId());
                loadComments(ticketId, commentsContainer);
            }
        });
    }

    private void sendComment(int ticketId, String comment, Integer parentCommentId) {
        CompletableFuture.runAsync(() -> {
            try {
                mainWindow.getRedmineClient().addComment(ticketId, comment, parentCommentId);
            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Fehler");
                    alert.setHeaderText("Kommentar konnte nicht gesendet werden");
                    alert.setContentText(e.getMessage());
                    alert.showAndWait();
                });
            }
        });
    }
}

