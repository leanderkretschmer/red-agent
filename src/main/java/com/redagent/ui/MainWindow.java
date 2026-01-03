package com.redagent.ui;

import com.redagent.config.Settings;
import com.redagent.model.ActiveTicket;
import com.redagent.model.Ticket;
import com.redagent.redmine.RedmineClient;
import com.redagent.system.*;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class MainWindow {
    private static final Logger logger = LoggerFactory.getLogger(MainWindow.class);
    
    private Stage stage;
    private HBox mainContainer;
    private VBox contentArea;
    private VBox menuBar;
    private Button toggleButton;
    private boolean isExpanded = true;
    
    private RedmineClient redmineClient;
    private TicketListView ticketListView;
    private TicketDetailView ticketDetailView;
    private CommentsView commentsView;
    private FilesView filesView;
    private TicketSettingsView ticketSettingsView;
    private SystemTrayManager systemTrayManager;
    private DesktopManager desktopManager;
    private ActiveTicket activeTicket;
    private Timeline timeUpdateTimeline;
    
    private Ticket currentTicket;
    private Button homeButton;
    private Button commentsButton;
    private Button filesButton;
    private Button ticketSettingsButton;
    private Button appSettingsButton;

    public MainWindow() {
        this.redmineClient = new RedmineClient();
        this.systemTrayManager = new SystemTrayManager(this);
        this.desktopManager = new DesktopManager();
        initializeUI();
    }

    private void initializeUI() {
        stage = new Stage();
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setAlwaysOnTop(true);
        stage.setResizable(false);

        // Position rechts oben
        positionWindow();

        // Hauptcontainer (HBox für Seitenlayout)
        mainContainer = new HBox();
        mainContainer.setStyle("-fx-background-color: #1e1e1e; -fx-border-color: #B02B2C; -fx-border-width: 1px;");
        
        // Toggle-Button (links)
        toggleButton = new Button("◀");
        toggleButton.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8px; -fx-cursor: hand;");
        toggleButton.setPrefWidth(35);
        toggleButton.setPrefHeight(35);
        toggleButton.setOnAction(e -> toggleExpand());

        // Content Area (links)
        contentArea = new VBox();
        contentArea.setPrefWidth(400);
        contentArea.setPrefHeight(700);
        contentArea.setStyle("-fx-background-color: #1e1e1e;");
        contentArea.setPadding(new Insets(15));

        // Menüleiste (rechts, vertikal)
        menuBar = createMenuBar();

        // Hauptlayout
        HBox contentWrapper = new HBox();
        contentWrapper.getChildren().addAll(contentArea);
        
        HBox root = new HBox();
        root.getChildren().addAll(toggleButton, contentWrapper, menuBar);

        mainContainer.getChildren().add(root);

        Scene scene = new Scene(mainContainer);
        scene.setFill(null);
        stage.setScene(scene);

        // Initialisiere Views
        ticketListView = new TicketListView(this);
        ticketDetailView = new TicketDetailView(this);
        commentsView = new CommentsView(this);
        filesView = new FilesView(this);
        ticketSettingsView = new TicketSettingsView(this);

        // Zeige Ticket-Liste
        showHomeView();

        // Prüfe Konfiguration
        checkConfiguration();
    }

    private VBox createMenuBar() {
        VBox menu = new VBox(10);
        menu.setPrefWidth(60);
        menu.setStyle("-fx-background-color: #2a1f1f; -fx-border-color: #B02B2C; -fx-border-width: 0 0 0 1px;");
        menu.setPadding(new Insets(15, 10, 15, 10));
        menu.setAlignment(Pos.TOP_CENTER);

        // Home-Button (immer sichtbar)
        homeButton = createMenuButton("🏠", "Home");
        homeButton.setOnAction(e -> showHomeView());
        menu.getChildren().add(homeButton);

        // Spacer
        Region spacer1 = new Region();
        spacer1.setPrefHeight(20);
        menu.getChildren().add(spacer1);

        // Kommentare-Button (nur wenn Ticket offen)
        commentsButton = createMenuButton("💬", "Kommentare");
        commentsButton.setVisible(false);
        commentsButton.setManaged(false);
        commentsButton.setOnAction(e -> showCommentsView());
        menu.getChildren().add(commentsButton);

        // Dateien-Button (nur wenn Ticket offen)
        filesButton = createMenuButton("📎", "Dateien");
        filesButton.setVisible(false);
        filesButton.setManaged(false);
        filesButton.setOnAction(e -> showFilesView());
        menu.getChildren().add(filesButton);

        // Ticket-Einstellungen-Button (nur wenn Ticket offen)
        ticketSettingsButton = createMenuButton("🔧", "Ticket-Einstellungen");
        ticketSettingsButton.setVisible(false);
        ticketSettingsButton.setManaged(false);
        ticketSettingsButton.setOnAction(e -> showTicketSettingsView());
        menu.getChildren().add(ticketSettingsButton);

        // Spacer (füllt Raum bis unten)
        Region spacer2 = new Region();
        VBox.setVgrow(spacer2, Priority.ALWAYS);
        menu.getChildren().add(spacer2);

        // App-Einstellungen-Button (immer sichtbar, unten)
        appSettingsButton = createMenuButton("⚙️", "Einstellungen");
        appSettingsButton.setOnAction(e -> showSettings());
        menu.getChildren().add(appSettingsButton);

        return menu;
    }

    private Button createMenuButton(String icon, String tooltip) {
        Button button = new Button(icon);
        button.setPrefWidth(45);
        button.setPrefHeight(45);
        button.setStyle("-fx-background-color: #3b2a2a; -fx-text-fill: white; -fx-font-size: 20px; " +
                "-fx-background-radius: 8px; -fx-cursor: hand; -fx-border-color: #4a2a2a; -fx-border-width: 1px;");
        button.setTooltip(new Tooltip(tooltip));
        
        // Hover-Effekt mit Redmine-Rot
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #B02B2C; -fx-text-fill: white; -fx-font-size: 20px; " +
                "-fx-background-radius: 8px; -fx-cursor: hand; -fx-border-color: #C9302C; -fx-border-width: 1px;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #3b2a2a; -fx-text-fill: white; -fx-font-size: 20px; " +
                "-fx-background-radius: 8px; -fx-cursor: hand; -fx-border-color: #4a2a2a; -fx-border-width: 1px;"));
        
        return button;
    }

    private void positionWindow() {
        javafx.stage.Screen screen = javafx.stage.Screen.getPrimary();
        double screenWidth = screen.getVisualBounds().getWidth();
        double windowWidth = isExpanded ? 500 : 35;
        double x = screenWidth - windowWidth - 10;
        double y = 10;
        stage.setX(x);
        stage.setY(y);
    }

    private void toggleExpand() {
        isExpanded = !isExpanded;
        
        if (isExpanded) {
            toggleButton.setText("◀");
            contentArea.setVisible(true);
            contentArea.setManaged(true);
            menuBar.setVisible(true);
            menuBar.setManaged(true);
            stage.setWidth(500);
        } else {
            toggleButton.setText("▶");
            contentArea.setVisible(false);
            contentArea.setManaged(false);
            menuBar.setVisible(false);
            menuBar.setManaged(false);
            stage.setWidth(35);
        }
        
        positionWindow();
    }

    public void show() {
        stage.show();
        loadTickets();
    }

    public void cleanup() {
        if (timeUpdateTimeline != null) {
            timeUpdateTimeline.stop();
        }
        if (systemTrayManager != null) {
            systemTrayManager.cleanup();
        }
    }

    private void checkConfiguration() {
        Settings settings = Settings.getInstance();
        if (!settings.isConfigured()) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Konfiguration erforderlich");
                alert.setHeaderText("Redmine nicht konfiguriert");
                alert.setContentText("Bitte konfigurieren Sie den Redmine-Server und API-Key in den Einstellungen.");
                alert.showAndWait();
                showSettings();
            });
        }
    }

    private void showSettings() {
        SettingsDialog dialog = new SettingsDialog();
        Optional<Settings> result = dialog.showAndWait();
        if (result.isPresent()) {
            loadTickets();
        }
    }

    public void loadTickets() {
        new Thread(() -> {
            try {
                int userId = redmineClient.getCurrentUserId();
                List<Ticket> tickets = redmineClient.getAssignedTickets(userId);
                Platform.runLater(() -> {
                    ticketListView.updateTickets(tickets);
                });
            } catch (Exception e) {
                logger.error("Error loading tickets", e);
                Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Fehler");
                    alert.setHeaderText("Tickets konnten nicht geladen werden");
                    alert.setContentText(e.getMessage());
                    alert.showAndWait();
                });
            }
        }).start();
    }

    public void showHomeView() {
        currentTicket = null;
        updateMenuBarVisibility();
        contentArea.getChildren().clear();
        contentArea.getChildren().add(ticketListView.getView());
        loadTickets();
    }

    public void showTicketDetails(Ticket ticket) {
        currentTicket = ticket;
        updateMenuBarVisibility();
        contentArea.getChildren().clear();
        contentArea.getChildren().add(ticketDetailView.getView(ticket));
    }

    public void showCommentsView() {
        if (currentTicket != null) {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(commentsView.getView(currentTicket));
        }
    }

    public void showFilesView() {
        if (currentTicket != null) {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(filesView.getView(currentTicket));
        }
    }

    public void showTicketSettingsView() {
        if (currentTicket != null) {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(ticketSettingsView.getView(currentTicket));
        }
    }

    private void updateMenuBarVisibility() {
        boolean ticketOpen = currentTicket != null;
        commentsButton.setVisible(ticketOpen);
        commentsButton.setManaged(ticketOpen);
        filesButton.setVisible(ticketOpen);
        filesButton.setManaged(ticketOpen);
        ticketSettingsButton.setVisible(ticketOpen);
        ticketSettingsButton.setManaged(ticketOpen);
    }

    public void startTicket(Ticket ticket) {
        if (activeTicket != null && !activeTicket.isStopped()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Ticket bereits aktiv");
            alert.setHeaderText("Ein Ticket läuft bereits");
            alert.setContentText("Möchten Sie das aktuelle Ticket beenden und ein neues starten?");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                stopActiveTicket();
            } else {
                return;
            }
        }

        activeTicket = new ActiveTicket(ticket);
        
        // Desktop-Management und Browser öffnen
        try {
            desktopManager.openTicketInNewDesktop(redmineClient.getTicketUrl(ticket.getId()));
        } catch (Exception e) {
            logger.error("Error opening ticket in browser", e);
        }

        // System Tray aktualisieren
        systemTrayManager.setActiveTicket(activeTicket);
        
        // Zeit-Update starten
        startTimeTracking();
    }

    public void pauseActiveTicket() {
        if (activeTicket != null && !activeTicket.isStopped()) {
            activeTicket.pause();
            systemTrayManager.updateTimeDisplay();
        }
    }

    public void resumeActiveTicket() {
        if (activeTicket != null && !activeTicket.isStopped()) {
            activeTicket.resume();
            systemTrayManager.updateTimeDisplay();
        }
    }

    public void stopActiveTicket() {
        if (activeTicket != null) {
            activeTicket.stop();
            systemTrayManager.setActiveTicket(null);
            if (timeUpdateTimeline != null) {
                timeUpdateTimeline.stop();
            }
        }
    }

    private void startTimeTracking() {
        if (timeUpdateTimeline != null) {
            timeUpdateTimeline.stop();
        }

        timeUpdateTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (activeTicket != null && !activeTicket.isStopped()) {
                systemTrayManager.updateTimeDisplay();
            }
        }));
        timeUpdateTimeline.setCycleCount(Animation.INDEFINITE);
        timeUpdateTimeline.play();
    }

    public RedmineClient getRedmineClient() {
        return redmineClient;
    }

    public ActiveTicket getActiveTicket() {
        return activeTicket;
    }

    public Ticket getCurrentTicket() {
        return currentTicket;
    }
}
