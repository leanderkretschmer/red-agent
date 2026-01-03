package com.redagent.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Settings {
    private static final Logger logger = LoggerFactory.getLogger(Settings.class);
    private static final String SETTINGS_DIR = System.getProperty("user.home") + File.separator + ".redagent";
    private static final String SETTINGS_FILE = SETTINGS_DIR + File.separator + "settings.json";
    
    private String redmineServerUrl;
    private String apiKey;
    
    private static Settings instance;

    private Settings() {
        // Konstruktor ohne load() - wird separat aufgerufen um Endlosschleife zu vermeiden
    }

    public static Settings getInstance() {
        if (instance == null) {
            instance = new Settings();
            instance.load();
        }
        return instance;
    }

    public void save() {
        try {
            Files.createDirectories(Paths.get(SETTINGS_DIR));
            try (FileWriter writer = new FileWriter(SETTINGS_FILE)) {
                JsonObject json = new JsonObject();
                if (redmineServerUrl != null) {
                    json.addProperty("redmineServerUrl", redmineServerUrl);
                }
                if (apiKey != null) {
                    json.addProperty("apiKey", apiKey);
                }
                writer.write(json.toString());
            }
            logger.info("Settings saved successfully");
        } catch (IOException e) {
            logger.error("Error saving settings", e);
        }
    }

    public void load() {
        try {
            File file = new File(SETTINGS_FILE);
            if (file.exists() && file.length() > 0) {
                try (FileReader reader = new FileReader(file)) {
                    JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                    if (json.has("redmineServerUrl")) {
                        this.redmineServerUrl = json.get("redmineServerUrl").getAsString();
                    }
                    if (json.has("apiKey")) {
                        this.apiKey = json.get("apiKey").getAsString();
                    }
                }
                logger.info("Settings loaded successfully");
            } else {
                logger.info("Settings file not found or empty, using defaults");
            }
        } catch (Exception e) {
            logger.error("Error loading settings, using defaults", e);
            // Lösche korrupte Datei
            try {
                File file = new File(SETTINGS_FILE);
                if (file.exists()) {
                    file.delete();
                    logger.info("Deleted corrupt settings file");
                }
            } catch (Exception ex) {
                logger.error("Error deleting corrupt settings file", ex);
            }
        }
    }

    public String getRedmineServerUrl() {
        return redmineServerUrl;
    }

    public void setRedmineServerUrl(String redmineServerUrl) {
        this.redmineServerUrl = redmineServerUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public boolean isConfigured() {
        return redmineServerUrl != null && !redmineServerUrl.isEmpty() 
            && apiKey != null && !apiKey.isEmpty();
    }
}

