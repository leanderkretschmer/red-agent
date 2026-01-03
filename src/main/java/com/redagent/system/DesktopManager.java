package com.redagent.system;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

public class DesktopManager {
    private static final Logger logger = LoggerFactory.getLogger(DesktopManager.class);
    private String osName;

    public DesktopManager() {
        this.osName = System.getProperty("os.name").toLowerCase();
    }

    public void openTicketInNewDesktop(String url) throws IOException {
        if (osName.contains("win")) {
            openTicketWindows(url);
        } else if (osName.contains("mac")) {
            openTicketMacOS(url);
        } else {
            // Fallback für andere Betriebssysteme
            Desktop.getDesktop().browse(URI.create(url));
        }
    }

    private void openTicketWindows(String url) throws IOException {
        try {
            // Windows: Versuche Virtual Desktop API zu nutzen (benötigt Windows 10+)
            // Fallback: Öffne Browser in neuem Fenster
            String browser = detectBrowser();
            if (browser != null) {
                ProcessBuilder pb = new ProcessBuilder(
                    browser,
                    "--new-window",
                    url
                );
                pb.start();
            } else {
                // Fallback: Standard-Browser
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (Exception e) {
            logger.warn("Konnte Browser nicht öffnen, verwende Fallback", e);
            // Fallback: Browser normal öffnen
            Desktop.getDesktop().browse(URI.create(url));
        }
    }
    
    private String detectBrowser() {
        // Versuche gängige Browser zu finden
        String[] browsers = {"chrome", "msedge", "firefox", "opera"};
        String osName = System.getProperty("os.name").toLowerCase();
        
        if (osName.contains("win")) {
            String programFiles = System.getenv("ProgramFiles");
            String programFilesX86 = System.getenv("ProgramFiles(x86)");
            
            // Chrome
            if (new java.io.File(programFiles + "\\Google\\Chrome\\Application\\chrome.exe").exists()) {
                return programFiles + "\\Google\\Chrome\\Application\\chrome.exe";
            }
            if (new java.io.File(programFilesX86 + "\\Google\\Chrome\\Application\\chrome.exe").exists()) {
                return programFilesX86 + "\\Google\\Chrome\\Application\\chrome.exe";
            }
            
            // Edge
            if (new java.io.File(programFiles + "\\Microsoft\\Edge\\Application\\msedge.exe").exists()) {
                return programFiles + "\\Microsoft\\Edge\\Application\\msedge.exe";
            }
            if (new java.io.File(programFilesX86 + "\\Microsoft\\Edge\\Application\\msedge.exe").exists()) {
                return programFilesX86 + "\\Microsoft\\Edge\\Application\\msedge.exe";
            }
        }
        
        return null;
    }

    private void openTicketMacOS(String url) throws IOException {
        try {
            // macOS: Öffne Browser in neuem Fenster
            // Versuche Safari, Chrome oder Firefox
            String browser = detectMacBrowser();
            if (browser != null) {
                ProcessBuilder pb = new ProcessBuilder("open", "-a", browser, "--new", url);
                pb.start();
            } else {
                // Fallback: Standard-Browser
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (Exception e) {
            logger.warn("Konnte Browser nicht öffnen, verwende Fallback", e);
            // Fallback: Browser normal öffnen
            Desktop.getDesktop().browse(URI.create(url));
        }
    }
    
    private String detectMacBrowser() {
        // Versuche gängige Browser zu finden
        String[] browsers = {"Safari", "Google Chrome", "Firefox", "Opera"};
        for (String browser : browsers) {
            java.io.File app = new java.io.File("/Applications/" + browser + ".app");
            if (app.exists()) {
                return browser;
            }
        }
        return null;
    }
}

