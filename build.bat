
@echo off
cd /d "%~dp0"
call mvn -q package -DskipTests
if errorlevel 1 (
  echo Build failed.
  pause
  exit /b 1
)
if exist dist rmdir /s /q dist
mkdir dist
copy target\swapi-explorer-1.0.jar dist\swapi-explorer.jar >nul
xcopy target\lib dist\lib\ /e /i /q >nul
xcopy data dist\data\ /e /i /q >nul
copy start.bat dist\start.bat >nul
copy start-gui.bat dist\start-gui.bat >nul
call mvn -q javadoc:javadoc
if errorlevel 1 (
  echo Javadoc was not generated.
) else (
  xcopy target\site\apidocs dist\docs\ /e /i /q >nul
  echo Javadoc: dist\docs\index.html
)
echo Done. The folder "dist" is ready. Run it with: java -jar swapi-explorer.jar  or  start.bat
pause
