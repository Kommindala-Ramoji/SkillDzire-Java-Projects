@echo off
cd /d "%~dp0"
echo Starting Virtual Pet Simulator...
java -cp out com.skilldzire.virtualpet.VirtualPetSimulator
if %ERRORLEVEL% NEQ 0 (
    pause
)
