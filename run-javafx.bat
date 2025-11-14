@echo off
echo Starting Hostel Management System...
echo.

REM Refresh PATH environment variables
for /f "tokens=*" %%i in ('powershell -Command "[System.Environment]::GetEnvironmentVariable('Path','Machine') + ';' + [System.Environment]::GetEnvironmentVariable('Path','User')"') do set PATH=%%i

REM Run the JavaFX application
mvn javafx:run

pause