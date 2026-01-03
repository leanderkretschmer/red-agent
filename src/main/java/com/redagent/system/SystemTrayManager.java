package com.redagent.system;

import com.redagent.model.ActiveTicket;
import com.redagent.ui.MainWindow;
import javafx.application.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.Duration;
import java.time.format.DateTimeFormatter;

public class SystemTrayManager {
    private static final Logger logger = LoggerFactory.getLogger(SystemTrayManager.class);
    private MainWindow mainWindow;
    private TrayIcon trayIcon;
    private SystemTray systemTray;
    private ActiveTicket activeTicket;
    private PopupMenu popupMenu;
    private MenuItem timeMenuItem;
    private MenuItem pauseMenuItem;
    private MenuItem resumeMenuItem;
    private MenuItem stopMenuItem;
    private MenuItem finishMenuItem;
    private String osName;

    public SystemTrayManager(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.osName = System.getProperty("os.name").toLowerCase();
        
        if (SystemTray.isSupported()) {
            initializeSystemTray();
        } else {
            logger.warn("System Tray wird nicht unterstützt");
        }
    }

    private void initializeSystemTray() {
        try {
            systemTray = SystemTray.getSystemTray();
            
            // Icon erstellen (einfaches Text-Icon)
            Image image = createTrayImage("00:00");
            popupMenu = new PopupMenu();
            
            timeMenuItem = new MenuItem("Zeit: 00:00:00");
            timeMenuItem.setEnabled(false);
            popupMenu.add(timeMenuItem);
            
            popupMenu.addSeparator();
            
            pauseMenuItem = new MenuItem("Pausieren");
            pauseMenuItem.addActionListener(e -> Platform.runLater(() -> mainWindow.pauseActiveTicket()));
            popupMenu.add(pauseMenuItem);
            
            resumeMenuItem = new MenuItem("Fortsetzen");
            resumeMenuItem.addActionListener(e -> Platform.runLater(() -> mainWindow.resumeActiveTicket()));
            resumeMenuItem.setEnabled(false);
            popupMenu.add(resumeMenuItem);
            
            stopMenuItem = new MenuItem("Stoppen");
            stopMenuItem.addActionListener(e -> Platform.runLater(() -> mainWindow.stopActiveTicket()));
            popupMenu.add(stopMenuItem);
            
            finishMenuItem = new MenuItem("Beenden");
            finishMenuItem.addActionListener(e -> Platform.runLater(() -> {
                mainWindow.stopActiveTicket();
                // Hier könnte man das Ticket als erledigt markieren
            }));
            popupMenu.add(finishMenuItem);
            
            trayIcon = new TrayIcon(image, "Red Agent", popupMenu);
            trayIcon.setImageAutoSize(true);
            
            trayIcon.addActionListener(e -> {
                Platform.runLater(() -> {
                    if (mainWindow != null) {
                        // Fenster anzeigen/verstecken
                    }
                });
            });
            
            systemTray.add(trayIcon);
        } catch (Exception e) {
            logger.error("Fehler beim Initialisieren des System Trays", e);
        }
    }

    public void setActiveTicket(ActiveTicket ticket) {
        this.activeTicket = ticket;
        updateMenuState();
        updateTimeDisplay();
    }

    public void updateTimeDisplay() {
        if (activeTicket == null || activeTicket.isStopped()) {
            if (trayIcon != null) {
                trayIcon.setImage(createTrayImage("00:00"));
                trayIcon.setToolTip("Red Agent - Kein aktives Ticket");
            }
            if (timeMenuItem != null) {
                timeMenuItem.setLabel("Zeit: 00:00:00");
            }
            return;
        }

        Duration elapsed = activeTicket.getElapsedTime();
        long hours = elapsed.toHours();
        long minutes = elapsed.toMinutes() % 60;
        long seconds = elapsed.getSeconds() % 60;
        
        String timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        String shortTimeStr = String.format("%02d:%02d", hours, minutes);
        
        if (trayIcon != null) {
            trayIcon.setImage(createTrayImage(shortTimeStr));
            String tooltip = "Red Agent - Ticket #" + activeTicket.getTicket().getId();
            if (activeTicket.isPaused()) {
                tooltip += " (Pausiert)";
            }
            trayIcon.setToolTip(tooltip);
        }
        
        if (timeMenuItem != null) {
            timeMenuItem.setLabel("Zeit: " + timeStr);
        }
    }

    private void updateMenuState() {
        if (activeTicket == null || activeTicket.isStopped()) {
            pauseMenuItem.setEnabled(false);
            resumeMenuItem.setEnabled(false);
            stopMenuItem.setEnabled(false);
            finishMenuItem.setEnabled(false);
        } else {
            pauseMenuItem.setEnabled(!activeTicket.isPaused());
            resumeMenuItem.setEnabled(activeTicket.isPaused());
            stopMenuItem.setEnabled(true);
            finishMenuItem.setEnabled(true);
        }
    }

    private Image createTrayImage(String text) {
        // Erstelle ein einfaches Bild mit Text
        int width = 64;
        int height = 64;
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        
        // Hintergrund
        g.setColor(new Color(43, 43, 43));
        g.fillRect(0, 0, width, height);
        
        // Text
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int x = (width - textWidth) / 2;
        int y = (height + fm.getAscent()) / 2;
        g.drawString(text, x, y);
        
        g.dispose();
        return image;
    }

    public void cleanup() {
        if (systemTray != null && trayIcon != null) {
            systemTray.remove(trayIcon);
        }
    }
}

