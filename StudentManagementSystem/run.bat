@echo off
cd /d "%~dp0"
echo Starting Student Management System...
java -cp "out;lib/*" com.skilldzire.studentmgmt.StudentManagementSystem
if %ERRORLEVEL% NEQ 0 (
    pause
)
