@echo off
cd /d "%~dp0"
echo Starting Expense Tracker...
java -cp out com.skilldzire.expensetracker.ExpenseTracker
if %ERRORLEVEL% NEQ 0 (
    pause
)
