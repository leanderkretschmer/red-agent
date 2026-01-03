#!/bin/bash
# Kompiliert die Red Agent Anwendung und erstellt den DMG-Installer

echo ""
echo "========================================"
echo "  Red Agent - Installer erstellen"
echo "========================================"
echo ""

# Prüfe ob Maven installiert ist
if ! command -v mvn &> /dev/null; then
    echo "Maven nicht gefunden im PATH."
    echo "Bitte installieren Sie Maven oder verwenden Sie IntelliJ IDEA:"
    echo "1. Rechtsklick auf das Projekt"
    echo "2. Maven -> Reload Project"
    echo "3. Maven -> Lifecycle -> package"
    exit 1
fi

echo "Kompiliere Projekt und erstelle DMG-Installer..."
echo ""

mvn clean package

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo "  Build erfolgreich!"
    echo "========================================"
    echo ""
    echo "Der DMG-Installer wurde erstellt in:"
    echo "  target/installer/"
    echo ""
    echo "Sie finden dort:"
    echo "  - Red Agent-1.0.0.dmg (macOS Installer)"
    echo ""
    echo "Sie können die DMG-Datei öffnen und installieren."
    echo ""
else
    echo ""
    echo "========================================"
    echo "  Build fehlgeschlagen!"
    echo "========================================"
    echo ""
    echo "Bitte überprüfen Sie die Fehlermeldungen oben."
    echo ""
    exit 1
fi

