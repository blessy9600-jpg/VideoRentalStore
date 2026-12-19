#!/bin/bash
# Compile and start the Video Rental Store desktop app (Linux/macOS).
mkdir -p bin
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src -name "*.java") || exit 1
java -cp "bin:lib/*" ui.DesktopApp
