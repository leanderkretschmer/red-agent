@echo off
REM Kompiliert die Red Agent Anwendung und erstellt den Installer

echo Suche nach Maven...
where mvn >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo Maven nicht gefunden im PATH.
    echo Bitte kompilieren Sie die Anwendung in IntelliJ IDEA:
    echo 1. Rechtsklick auf das Projekt
    echo 2. Maven -> Reload Project
    echo 3. Maven -> Lifecycle -> package
    echo.
    echo Oder verwenden Sie IntelliJ's Build-Funktion (Strg+F9)
    pause
    exit /b 1
)

echo.
echo ========================================
echo   Red Agent - Installer erstellen
echo ========================================
echo.
echo Kompiliere Projekt und erstelle Installer...
echo.

call mvn clean package

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo   Build erfolgreich!
    echo ========================================
    echo.
    echo Die Anwendung wurde erstellt in:
    echo   target\installer\Red Agent\
    echo.
    echo Die ausführbare Datei finden Sie hier:
    echo   target\installer\Red Agent\Red Agent.exe
    echo.
    echo Diese EXE-Datei startet direkt das Programm
    echo (kein Installer - einfach doppelklicken!)
    echo.
    echo Sie können:
    echo   - Die EXE direkt ausführen
    echo   - Das gesamte "Red Agent"-Verzeichnis kopieren und verteilen
    echo.
    echo Hinweis: Die EXE benötigt das gesamte Verzeichnis,
    echo          um zu funktionieren (nicht isoliert verschieben).
    echo.
) else (
    echo.
    echo ========================================
    echo   Build fehlgeschlagen!
    echo ========================================
    echo.
    echo Bitte überprüfen Sie die Fehlermeldungen oben.
    echo.
)

pause

