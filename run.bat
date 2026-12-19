@echo off
REM Compile and start the Video Rental Store desktop app (Windows).
REM Needs: JDK on PATH, MySQL running, MySQL Connector/J .jar inside the lib folder.
if not exist bin mkdir bin
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp "lib\*" -d bin @sources.txt
if errorlevel 1 (del sources.txt & pause & exit /b 1)
del sources.txt
start "" javaw -cp "bin;lib\*" ui.DesktopApp
