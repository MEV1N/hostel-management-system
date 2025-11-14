# 🚀 Quick Start Guide - JavaFX Hostel Management System

## ⚠️ Prerequisites Required

Before running the application, you need to install:

### 1. Java Development Kit (JDK) 11+
- **Download**: https://adoptium.net/
- **Install**: Run the installer and follow instructions
- **Verify**: Open PowerShell and run:
  ```powershell
  java -version
  ```
  You should see version 11 or higher

### 2. Apache Maven
- **Download**: https://maven.apache.org/download.cgi
- **Install Instructions**: https://maven.apache.org/install.html
- **For Windows**:
  1. Extract the downloaded zip file (e.g., `apache-maven-3.9.x-bin.zip`)
  2. Move the extracted folder to `C:\Program Files\Apache\maven`
  3. Add Maven to PATH:
     - Open "Environment Variables"
     - Under "System variables", find and edit "Path"
     - Click "New" and add: `C:\Program Files\Apache\maven\bin`
     - Click "OK" to save
  4. **Restart PowerShell/Terminal**
- **Verify**: Open PowerShell and run:
  ```powershell
  mvn -version
  ```

## 🎯 Running the Application

### Option 1: Using the Batch File (Easiest)

1. Double-click `run-app.bat`
2. Wait for Maven to download dependencies (first time only)
3. The application will start automatically!

### Option 2: Using PowerShell/Terminal

```powershell
# Navigate to project directory
cd c:\Users\mevin\Downloads\hostel-management-system

# First time only: Download dependencies
mvn clean install

# Run the application
mvn javafx:run
```

### Option 3: Using VS Code

1. Install "Extension Pack for Java" in VS Code
2. Install "Maven for Java" extension
3. Open the project folder
4. Press `F5` or click "Run" → "Run Without Debugging"
5. Select `ui.MainApp` as the main class

## 🔐 Login Details

### Warden
- Username: `warden`
- Password: `1234`

### Students
- **Student 1**: ADM001 / pass123 (Raj Kumar)
- **Student 2**: ADM002 / pass456 (Priya Singh)
- **Student 3**: ADM003 / pass789 (Amit Patel)

## 📁 Project Files

The HTML/CSS files in the `ui/` folder are **deprecated**. This is now a **JavaFX desktop application** with:

- ✅ **FXML** files (in `resources/fxml/`) - UI layout
- ✅ **CSS** files (in `resources/css/`) - JavaFX styling
- ✅ **Java Controllers** (in `src/ui/`) - Application logic
- ✅ **Maven** configuration (`pom.xml`) - Dependency management

## 🐛 Troubleshooting

### "mvn is not recognized"
**Solution**: Maven is not installed or not in PATH
1. Install Maven following instructions above
2. Add Maven's `bin` directory to PATH
3. **Restart your terminal/PowerShell**
4. Try again

### "java is not recognized"
**Solution**: Java/JDK is not installed
1. Download JDK from https://adoptium.net/
2. Install it
3. Verify with `java -version`

### Dependencies Download Slowly
**Solution**: First-time Maven setup downloads ~50MB of JavaFX libraries
- Be patient, it's a one-time download
- Requires internet connection

### Application Won't Start
**Solution**: Check these:
1. Java version is 11 or higher: `java -version`
2. Maven is installed: `mvn -version`
3. Run from project root directory
4. Try: `mvn clean install` then `mvn javafx:run`

## 💡 Development

### Project Structure
```
hostel-management-system/
├── src/
│   ├── ui/                     # JavaFX Controllers
│   │   ├── MainApp.java       # Main application entry point
│   │   ├── LoginController.java
│   │   ├── WardenDashboardController.java
│   │   └── StudentDashboardController.java
│   ├── models/                 # Data models
│   ├── managers/               # Business logic
│   ├── persistence/            # Data storage
│   └── utils/                  # Utilities
├── resources/
│   ├── fxml/                   # FXML layouts (UI design)
│   │   ├── Login.fxml
│   │   ├── WardenDashboard.fxml
│   │   └── StudentDashboard.fxml
│   └── css/                    # JavaFX CSS styles
│       └── styles.css
├── pom.xml                     # Maven configuration
└── run-app.bat                 # Windows launcher script
```

### Building JAR File

To create a standalone executable JAR:
```powershell
mvn clean package
```

The JAR will be in: `target/hostel-management-system-1.0.0.jar`

Run it with:
```powershell
java -jar target/hostel-management-system-1.0.0.jar
```

## 📚 Documentation

- Full Documentation: See `JAVAFX_README.md`
- JavaFX Docs: https://openjfx.io/
- Maven Guide: https://maven.apache.org/guides/

## ✨ Features

- 🏢 **Warden Portal**: Room allocation, attendance, outpass management
- 👨‍🎓 **Student Portal**: Self-attendance, outpass application, fee viewing
- 💾 **Data Persistence**: Auto-save to `data/` folder
- 💰 **Auto Fee Calculation**: ₹100/day reduction for approved outpasses
- 🎨 **Modern UI**: Clean JavaFX interface with custom styling

---

**Need Help?** Check `JAVAFX_README.md` for detailed information!
