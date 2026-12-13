@echo off
chcp 65001 >nul
cd /d "%~dp0"
set JAVA_CMD=java
if exist "jre\bin\java.exe" set JAVA_CMD=jre\bin\java.exe
"%JAVA_CMD%" -version >nul 2>&1
if errorlevel 1 (
  echo Java 17 or newer was not found.
  echo Install Temurin 17 from https://adoptium.net or put a portable JRE into the "jre" folder.
  pause
  exit /b 1
)
"%JAVA_CMD%" -Dfile.encoding=UTF-8 -cp "swapi-explorer.jar;lib\*" ru.sut.swapi.gui.GuiLauncher
pause
