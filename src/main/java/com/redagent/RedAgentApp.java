package com.redagent;

import com.redagent.ui.MainWindow;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RedAgentApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(RedAgentApp.class);
    private MainWindow mainWindow;

    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Starting Red Agent Application");
            
            // Stelle sicher, dass AWT Toolkit initialisiert ist (für SystemTray)
            java.awt.Toolkit.getDefaultToolkit();
            
            mainWindow = new MainWindow();
            mainWindow.show();
        } catch (Exception e) {
            logger.error("Error starting application", e);
            Platform.exit();
        }
    }

    @Override
    public void stop() {
        logger.info("Stopping Red Agent Application");
        if (mainWindow != null) {
            mainWindow.cleanup();
        }
    }

    public static void main(String[] args) {
        // Stelle sicher, dass JavaFX nicht im Headless-Modus läuft
        System.setProperty("java.awt.headless", "false");
        launch(args);
    }
}

