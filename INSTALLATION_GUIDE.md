# ⚠️ INSTALLATION REQUIRED - Please Read!

## Why Are There Errors?

The JavaFX import errors you're seeing are **NORMAL** and **EXPECTED** before installation!

JavaFX libraries are not included by default - they need to be downloaded by Maven.

## 🔧 Fix: Install Prerequisites

### Step 1: Install Java JDK

1. **Download JDK 11 or higher**:
   - Go to: https://adoptium.net/
   - Click "Download" for Windows
   - Run the installer (keep all default options)

2. **Verify Installation**:
   ```powershell
   java -version
   ```
   You should see: `openjdk version "11.x.x"` or higher

### Step 2: Install Apache Maven

1. **Download Maven**:
   - Go to: https://maven.apache.org/download.cgi
   - Download `apache-maven-3.9.x-bin.zip` (Binary zip archive)

2. **Extract and Install**:
   - Extract the ZIP file
   - Move the folder to: `C:\Program Files\Apache\maven`
   - (or any location you prefer)

3. **Add to System PATH**:
   - Press `Windows Key + R`
   - Type: `sysdm.cpl` and press Enter
   - Click "Advanced" tab → "Environment Variables"
   - Under "System variables", find and select "Path"
   - Click "Edit"
   - Click "New"
   - Add: `C:\Program Files\Apache\maven\bin`
   - Click "OK" on all windows

4. **IMPORTANT: Restart VS Code and PowerShell**

5. **Verify Installation**:
   ```powershell
   mvn -version
   ```
   You should see Maven version information

### Step 3: Build the Project

Once Maven is installed:

```powershell
# Navigate to project directory
cd c:\Users\mevin\Downloads\hostel-management-system

# Download JavaFX dependencies and compile
mvn clean install

# Run the application
mvn javafx:run
```

## ✅ After Installation

Once you run `mvn clean install`:
- ✅ All JavaFX libraries will be downloaded
- ✅ All import errors will disappear
- ✅ The application will compile successfully
- ✅ You can run the app with `mvn javafx:run`

## 🚀 Quick Commands

```powershell
# First time setup
cd c:\Users\mevin\Downloads\hostel-management-system
mvn clean install

# Run the app
mvn javafx:run

# Or double-click
run-app.bat
```

## 🆘 Need Help?

### Maven Not Installing?
- Make sure you downloaded the **binary ZIP** (not source)
- Extract ALL files from the ZIP
- PATH must point to the `bin` folder inside Maven
- **Restart your terminal after adding to PATH**

### Still Getting Errors?
1. Close VS Code completely
2. Open PowerShell
3. Run: `mvn clean install`
4. Wait for downloads to complete
5. Reopen VS Code
6. Errors should be gone!

### Alternative: Use IntelliJ IDEA
IntelliJ IDEA Community (Free) has Maven built-in:
1. Download from: https://www.jetbrains.com/idea/download/
2. Open project folder
3. Wait for Maven to auto-import
4. Right-click `MainApp.java` → Run

## 📝 Summary

**The errors are normal before Maven installation!**

Follow the steps above to:
1. Install Java JDK
2. Install Maven
3. Run `mvn clean install`
4. All errors will be resolved!

---

**Current Status**: ⚠️ Waiting for Maven installation
**Next Step**: Install Maven following instructions above
**Expected Time**: 5-10 minutes (including downloads)
