@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
if not exist database mkdir database
dir /s /b src\*.java > bin\sources.txt
javac -encoding UTF-8 -cp "lib\sqlite-jdbc.jar" -d bin @bin\sources.txt
if errorlevel 1 (
    del bin\sources.txt
    echo Build failed.
    pause
    exit /b 1
)
del bin\sources.txt
java -cp "bin;lib\sqlite-jdbc.jar" Main