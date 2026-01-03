package com.redagent.ui;

import com.redagent.config.Settings;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Optional;

public class SettingsDialog extends Dialog<Settings> {
    private TextField serverUrlField;
    private PasswordField apiKeyField;

    public SettingsDialog() {
        setTitle("Einstellungen");
        setHeaderText("Redmine-Konfiguration");

        ButtonType saveButtonType = new ButtonType("Speichern", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        Settings settings = Settings.getInstance();

        Label serverLabel = new Label("Redmine Server URL:");
        serverLabel.setStyle("-fx-text-fill: black;");
        grid.add(serverLabel, 0, 0);

        serverUrlField = new TextField();
        serverUrlField.setText(settings.getRedmineServerUrl());
        serverUrlField.setPromptText("https://redmine.example.com");
        grid.add(serverUrlField, 1, 0);

        Label apiKeyLabel = new Label("API Key:");
        apiKeyLabel.setStyle("-fx-text-fill: black;");
        grid.add(apiKeyLabel, 0, 1);

        apiKeyField = new PasswordField();
        apiKeyField.setText(settings.getApiKey());
        grid.add(apiKeyField, 1, 1);

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                settings.setRedmineServerUrl(serverUrlField.getText().trim());
                settings.setApiKey(apiKeyField.getText().trim());
                settings.save();
                return settings;
            }
            return null;
        });
    }
}

