# Maven Auto-Installer for Windows
# Run this script in PowerShell as Administrator

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "   Maven Auto-Installer" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Check if running as Administrator
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)

if (-not $isAdmin) {
    Write-Host "[ERROR] This script must be run as Administrator!" -ForegroundColor Red
    Write-Host ""
    Write-Host "To run as Administrator:" -ForegroundColor Yellow
    Write-Host "1. Right-click on PowerShell" -ForegroundColor Yellow
    Write-Host "2. Select 'Run as Administrator'" -ForegroundColor Yellow
    Write-Host "3. Navigate to project folder:" -ForegroundColor Yellow
    Write-Host "   cd c:\Users\mevin\Downloads\hostel-management-system" -ForegroundColor Yellow
    Write-Host "4. Run: .\install-maven.ps1" -ForegroundColor Yellow
    Write-Host ""
    pause
    exit 1
}

Write-Host "[1/5] Checking Java installation..." -ForegroundColor Yellow

try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    Write-Host "[OK] Java is installed: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Java is not installed!" -ForegroundColor Red
    Write-Host "Please install Java from: https://adoptium.net/" -ForegroundColor Yellow
    pause
    exit 1
}

Write-Host ""
Write-Host "[2/5] Downloading Maven 3.9.9..." -ForegroundColor Yellow

$mavenUrl = "https://dlcdn.apache.org/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip"
$tempZip = "$env:TEMP\apache-maven-3.9.9-bin.zip"
$installDir = "C:\Program Files\Apache"
$mavenDir = "$installDir\apache-maven-3.9.9"

try {
    Invoke-WebRequest -Uri $mavenUrl -OutFile $tempZip -UseBasicParsing
    Write-Host "[OK] Maven downloaded successfully!" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Failed to download Maven!" -ForegroundColor Red
    Write-Host "Error: $_" -ForegroundColor Red
    Write-Host ""
    Write-Host "Please download manually from:" -ForegroundColor Yellow
    Write-Host "https://maven.apache.org/download.cgi" -ForegroundColor Cyan
    pause
    exit 1
}

Write-Host ""
Write-Host "[3/5] Extracting Maven..." -ForegroundColor Yellow

try {
    # Create directory if it doesn't exist
    if (-not (Test-Path $installDir)) {
        New-Item -ItemType Directory -Path $installDir -Force | Out-Null
    }
    
    # Remove old version if exists
    if (Test-Path $mavenDir) {
        Remove-Item $mavenDir -Recurse -Force
    }
    
    # Extract
    Expand-Archive -Path $tempZip -DestinationPath $installDir -Force
    Write-Host "[OK] Maven extracted to: $mavenDir" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Failed to extract Maven!" -ForegroundColor Red
    Write-Host "Error: $_" -ForegroundColor Red
    pause
    exit 1
}

Write-Host ""
Write-Host "[4/5] Adding Maven to System PATH..." -ForegroundColor Yellow

try {
    $mavenBin = "$mavenDir\bin"
    
    # Get current PATH
    $currentPath = [Environment]::GetEnvironmentVariable("Path", "Machine")
    
    # Check if Maven is already in PATH
    if ($currentPath -notlike "*$mavenBin*") {
        # Add Maven to PATH
        $newPath = $currentPath + ";$mavenBin"
        [Environment]::SetEnvironmentVariable("Path", $newPath, "Machine")
        
        # Update current session PATH
        $env:Path = [Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [Environment]::GetEnvironmentVariable("Path", "User")
        
        Write-Host "[OK] Maven added to System PATH!" -ForegroundColor Green
    } else {
        Write-Host "[OK] Maven already in PATH!" -ForegroundColor Green
    }
} catch {
    Write-Host "[ERROR] Failed to update PATH!" -ForegroundColor Red
    Write-Host "Error: $_" -ForegroundColor Red
    Write-Host ""
    Write-Host "You may need to add manually:" -ForegroundColor Yellow
    Write-Host "$mavenBin" -ForegroundColor Cyan
    pause
    exit 1
}

Write-Host ""
Write-Host "[5/5] Cleaning up..." -ForegroundColor Yellow

try {
    Remove-Item $tempZip -Force
    Write-Host "[OK] Temporary files removed!" -ForegroundColor Green
} catch {
    Write-Host "[WARNING] Could not remove temp files" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Green
Write-Host "   Maven Installation Complete!" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green
Write-Host ""
Write-Host "Maven Version:" -ForegroundColor Cyan

# Refresh PATH and test
$env:Path = [Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [Environment]::GetEnvironmentVariable("Path", "User")

try {
    & mvn -version
    Write-Host ""
    Write-Host "[SUCCESS] Maven is working correctly!" -ForegroundColor Green
} catch {
    Write-Host "[WARNING] Maven command not immediately available" -ForegroundColor Yellow
    Write-Host "Please close and reopen PowerShell, then run: mvn -version" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "   NEXT STEPS" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "1. Close this PowerShell window" -ForegroundColor Yellow
Write-Host "2. Open a NEW PowerShell window" -ForegroundColor Yellow
Write-Host "3. Navigate to project:" -ForegroundColor Yellow
Write-Host "   cd c:\Users\mevin\Downloads\hostel-management-system" -ForegroundColor Cyan
Write-Host "4. Build the project:" -ForegroundColor Yellow
Write-Host "   mvn clean install" -ForegroundColor Cyan
Write-Host "5. Run the application:" -ForegroundColor Yellow
Write-Host "   mvn javafx:run" -ForegroundColor Cyan
Write-Host ""
Write-Host "OR simply double-click: run-app.bat" -ForegroundColor Green
Write-Host ""

pause
