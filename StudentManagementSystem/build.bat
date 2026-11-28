@echo off
cd /d "%~dp0"
if not exist out mkdir out
echo Compiling Student Management System...
dir /s /b src\main\java\*.java > sources.txt
javac -cp "lib/*" -d out @sources.txt
del sources.txt
if %ERRORLEVEL% EQU 0 (
    echo Build successful!
) else (
    echo Build failed!
    pause
)
