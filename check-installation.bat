@echo off
echo ============================================
echo   Maven Installation Checker
echo ============================================
echo.

echo Checking if Java is installed...
java -version 2>&1 | findstr /i "version" >nul
if %errorlevel% neq 0 (
    echo [X] Java is NOT installed!
    echo.
    echo Please install Java JDK 11 or higher:
    echo Download from: https://adoptium.net/
    echo.
    echo After installation, restart this script.
    echo.
    pause
    exit /b 1
) else (
    echo [OK] Java is installed!
    java -version 2>&1
    echo.
)

echo Checking if Maven is installed...
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo [X] Maven is NOT installed or not in PATH!
    echo.
    echo Please install Maven:
    echo 1. Download from: https://maven.apache.org/download.cgi
    echo 2. Extract ZIP file
    echo 3. Move to C:\Program Files\Apache\maven
    echo 4. Add to PATH: C:\Program Files\Apache\maven\bin
    echo 5. RESTART PowerShell/Terminal
    echo 6. Run this script again
    echo.
    echo Need help? Read INSTALLATION_GUIDE.md
    echo.
    pause
    exit /b 1
) else (
    echo [OK] Maven is installed!
    mvn -version
    echo.
)

echo ============================================
echo   All prerequisites are installed!
echo ============================================
echo.
echo You can now build and run the application!
echo.
echo Next steps:
echo 1. Run: mvn clean install
echo 2. Run: mvn javafx:run
echo    OR
echo    Double-click: run-app.bat
echo.
pause
