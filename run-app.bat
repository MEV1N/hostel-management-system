@echo off
echo ============================================
echo   Hostel Management System - JavaFX App
echo ============================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH!
    echo.
    echo Please install Maven from: https://maven.apache.org/download.cgi
    echo After installation, add Maven's bin directory to your PATH.
    echo.
    pause
    exit /b 1
)

echo Maven found! Checking Java...
echo.

REM Check Java version
java -version 2>&1 | findstr /i "version" >nul
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH!
    echo.
    echo Please install JDK 11 or higher from: https://adoptium.net/
    echo.
    pause
    exit /b 1
)

echo Java found! Building project...
echo.

REM Clean and compile
call mvn clean compile
if %errorlevel% neq 0 (
    echo.
    echo ERROR: Build failed! Please check the error messages above.
    pause
    exit /b 1
)

echo.
echo Build successful! Starting application...
echo.

REM Run the application
call mvn javafx:run

pause
