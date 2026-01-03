@echo off
REM Entfernt alle temporären Build-Dateien

echo Entferne temporäre Build-Dateien...

if exist target (
    echo Lösche target-Verzeichnis...
    rmdir /s /q target
    echo target-Verzeichnis gelöscht.
)

if exist dependency-reduced-pom.xml (
    echo Lösche dependency-reduced-pom.xml...
    del /q dependency-reduced-pom.xml
    echo dependency-reduced-pom.xml gelöscht.
)

echo.
echo Alle temporären Dateien wurden entfernt.
echo.

