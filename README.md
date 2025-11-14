# Hostel Management System - JavaFX Application

## Project Overview
A comprehensive JavaFX-based Hostel Management System designed to manage student accommodations, attendance, outpass requests, room allocations, and authentication. The system is built with Java 21 LTS, JavaFX 21.0.1, MySQL database integration, and features a modern user interface with role-based access control.

## 🚀 Key Features

### 🔐 Authentication System
- **Student Login**: Students can log in using their register number as username and password
- **Warden Login**: Wardens have administrative access to all system features
- **Password Management**: Default passwords are set to the student's register number
- **Secure Session Management**: Role-based access control and session handling

### 👨‍💼 Warden Features
- **Student Management**: 
  - Add new students with complete information (Personal, Academic, Hostel, Guardian details)
  - View all students in a comprehensive table with sorting and filtering
  - Update student information including contact details and room assignments
  - Delete students with confirmation dialogs
  - Search students by hostel or view all students
- **Room Allocation System**: 
  - Visual room allocation table showing rooms 001-100
  - Track up to 3 students per room with real-time occupancy status
  - Allocate/remove students to/from rooms with automatic capacity management
  - Room situation tracking (Full/Vacant based on occupancy)
- **Attendance Management**: 
  - Mark attendance for all students using dropdown menus (Present/Absent)
  - Bulk operations: Mark All Present, Refresh attendance list
  - Real-time database updates for attendance tracking
- **Outpass Management**: 
  - Review pending outpass requests in organized tabs
  - Approve/reject outpass applications with status tracking
  - Automatic fee calculations based on days out
- **Dashboard Overview**: 
  - Statistics cards showing total students, rooms, pending outpasses
  - Visual indicators for system status and quick access to features

### 👨‍🎓 Student Features
- **Personal Dashboard**: View personal information and current status
- **Room Information**: Check assigned room and roommate details
- **Attendance History**: View personal attendance records
- **Outpass System**: 
  - Submit outpass requests with date range and reason
  - Track outpass status (Pending/Approved/Rejected)
  - View history of all outpass applications
- **Fee Information**: View current fees and deductions based on outpass usage

## Technical Architecture

### Technology Stack
- **Language**: Java 21 LTS
- **UI Framework**: JavaFX 21.0.1
- **Database**: MySQL 8.0+
- **Build Tool**: Apache Maven 3.8+
- **JDBC Driver**: MySQL Connector/J 8.0.28

### Project Structure
\`\`\`
hostel-management-system/
├── src/
│   ├── models/                    # Data Models
│   │   ├── Student.java          # Student entity with authentication
│   │   ├── Room.java             # Room entity for hostel management
│   │   ├── RoomAllocation.java   # Room allocation tracking model
│   │   ├── Outpass.java          # Outpass request entity
│   │   └── Attendance.java       # Attendance record model
│   ├── persistence/               # Database Layer
│   │   ├── DataManager.java      # Main data access object (DAO)
│   │   ├── DatabaseManager.java  # Database initialization & schema
│   │   └── DBConnection.java     # Database connection management
│   ├── ui/                       # User Interface Layer
│   │   ├── MainApp.java          # JavaFX application entry point
│   │   ├── LoginController.java  # Authentication UI controller
│   │   ├── WardenDashboardController.java  # Warden interface controller
│   │   └── StudentDashboardController.java # Student interface controller
│   ├── managers/                 # Business Logic Layer
│   │   ├── WardenManager.java    # Warden-specific operations
│   │   └── StudentManager.java   # Student-specific operations
│   ├── utils/                    # Utility Classes
│   │   └── FeeCalculator.java    # Fee calculation algorithms
│   └── HostelManagementApp.java  # Application launcher
├── resources/                     # Resources Directory
│   ├── css/
│   │   └── styles.css            # JavaFX styling
│   └── fxml/                     # FXML layout files
│       ├── Login.fxml
│       ├── WardenDashboard.fxml
│       └── StudentDashboard.fxml
├── target/                       # Maven build output
└── pom.xml                       # Maven configuration
\`\`\`

### Database Schema

#### Students Table
\`\`\`sql
CREATE TABLE students (
    Name VARCHAR(50) NOT NULL,
    Reg INT(10) PRIMARY KEY,
    Gender VARCHAR(10) NOT NULL,
    Mobile BIGINT NOT NULL,
    Year INT(10) NOT NULL,
    Dept VARCHAR(20) NOT NULL,
    Hostel VARCHAR(10) NOT NULL,
    Room INT(10) DEFAULT 0,
    Guardian VARCHAR(50) NOT NULL,
    Number BIGINT NOT NULL,
    Present TINYINT(1) DEFAULT 1,
    Password VARCHAR(50) DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
\`\`\`

#### Room Allocations Table
\`\`\`sql
CREATE TABLE room_allocations (
    room_no INT PRIMARY KEY,
    student1 VARCHAR(50),
    student2 VARCHAR(50),
    student3 VARCHAR(50),
    situation VARCHAR(10) DEFAULT 'Vacant',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
\`\`\`

#### Additional Tables
- **rooms**: Traditional room capacity tracking
- **outpass**: Outpass request management
- **attendance**: Daily attendance records
- **room_occupants**: Room assignment tracking (legacy)

## 💻 Core Components & Implementation

### 1. Data Models (models/)

#### Student.java
- **Purpose**: Complete student entity with authentication capabilities
- **Key Fields**: 
  - Basic Info: `name`, `reg` (register number), `gender`, `mobile`, `year`, `dept`
  - Hostel Info: `hostel`, `room`, `present` (attendance status)
  - Guardian Info: `guardian`, `number` (guardian mobile)
  - Auth: `password` (defaults to register number)
- **Methods**: Full getter/setter suite, authentication methods
- **Implementation**: POJO with validation and toString support

#### RoomAllocation.java
- **Purpose**: Tracks room occupancy with up to 3 students per room
- **Key Fields**: `roomNo`, `student1`, `student2`, `student3`, `situation`
- **Usage**: Powers the 001-100 room allocation table in Warden dashboard

#### Room.java / Outpass.java / Attendance.java
- Traditional entities for room capacity, outpass requests, and attendance tracking
- Support legacy operations and provide data consistency

### 2. Database Layer (persistence/)

#### DatabaseManager.java
- **Purpose**: Schema initialization and database setup
- **Key Functions**:
  - `createTables()`: Creates all required tables with proper schema
  - `initializeDefaultRooms()`: Populates rooms 101-410 across hostels MH1/MH2/LH1/LH2
  - `initializeRoomAllocations()`: Creates room_allocations entries for rooms 1-100
  - `initializeStudentPasswords()`: Sets default passwords for existing students
- **Implementation**: Executes DDL statements, handles table creation gracefully

#### DataManager.java
- **Purpose**: Main Data Access Object (DAO) with full CRUD operations
- **Student Operations**:
  - `addStudent(Student)`: Inserts new student with password = register number
  - `getAllStudents()`: Retrieves all students with proper type handling (BIGINT support)
  - `updateStudent(Student)`: Updates all student fields including password
  - `deleteStudent(int)`: Removes student by register number
- **Room Allocation Operations**:
  - `getAllRoomAllocations()`: Fetches rooms 1-100 with occupant details
  - `allocateStudentToRoom(int roomNo, int studentReg)`: Assigns student to room
  - `removeStudentFromRoom(int roomNo, int studentReg)`: Removes student from room
- **Attendance Operations**:
  - `updateStudentPresence(int regNo, boolean isPresent)`: Updates attendance status
  - `addAttendance(Attendance)`: Records attendance with date tracking
- **Authentication**:
  - `updateStudentPassword(int regNo, String newPassword)`: Changes student password
- **Implementation Features**:
  - Transactional operations for room allocation
  - Connection pooling and error handling
  - Type safety for BIGINT fields (mobile numbers)
  - Runtime schema migration (INT→BIGINT conversion)

#### DBConnection.java
- **Purpose**: Database connection management with fallback support
- **Features**: Environment-based configuration, connection validation

### 3. User Interface Layer (ui/)

#### MainApp.java
- **Purpose**: JavaFX application bootstrap and scene management
- **Features**:
  - Application lifecycle management
  - Scene switching between login and dashboards
  - Global DataManager instance management
- **Implementation**: Extends JavaFX Application class

#### LoginController.java
- **Purpose**: Authentication interface and role-based routing
- **Features**:
  - Student login (username: register number, password: register number by default)
  - Warden login with administrative access
  - Input validation and error handling
  - Session management and role detection

#### WardenDashboardController.java
- **Purpose**: Complete warden interface with full administrative capabilities
- **Key Methods**:
  - `showAddStudent()`: Comprehensive student registration form
  - `showStudents()`: TableView with all student data and delete actions
  - `showStudentInfo()`: Search and filter students by hostel
  - `showAttendance()`: Bulk attendance management with dropdowns
  - `showRooms()`: **NEW** - Room allocation table (001-100) with allocate/remove actions
  - `showOutpass()`: Outpass approval workflow with tabs
- **UI Features**:
  - Modern JavaFX controls (TableView, ComboBox, GridPane layouts)
  - Real-time data updates and refresh capabilities
  - Confirmation dialogs for destructive operations
  - Form validation and error alerts
- **Room Allocation Implementation**:
  - TableView showing rooms 001-100 with Student1/2/3 columns
  - Allocate/Remove buttons per row with input dialogs
  - Real-time situation updates (Full/Vacant)
  - Transactional room assignments with rollback

#### StudentDashboardController.java
- **Purpose**: Student-facing interface for self-service operations
- **Features**: Personal info display, outpass requests, attendance viewing

### 4. Business Logic (managers/)
- **WardenManager.java** / **StudentManager.java**: Role-specific business operations
- **Implementation**: Service layer pattern with validation and business rules

### 5. Utilities (utils/)

#### FeeCalculator.java
- **Purpose**: Mess fee calculation with outpass-based deductions
- **Logic**:
  - Base mess fee: ₹4100 per month
  - Mess cut: ₹136 per day (only if total days out ≥ 7)
  - Final fee = 4100 - (days_out × 136)
- **Usage**: Integrated with outpass approval workflow
- **HostelManagementApp.java**: Menu-driven interface with:
  - Main menu for login selection
  - Warden authentication (fixed credentials)
  - Student authentication (admission number + password)
  - Role-specific menus and operations

## Fee Calculation Logic

### Mess Fee Structure
- **Base Fee**: ₹4100 per month
- **Mess Cut Threshold**: 7 days minimum
- **Daily Cut Amount**: ₹136 per day

### Calculation Example
- Student out for 10 days:
  - Fee cut = 10 × 136 = ₹1360
  - Final fee = 4100 - 1360 = ₹2740

- Student out for 5 days (less than threshold):
  - No mess cut applied
  - Final fee = ₹4100

## 🚀 Installation & Setup

### Prerequisites
- **Java 21 LTS** or higher
- **MySQL 8.0+** server
- **Apache Maven 3.8+**
- **JavaFX 21.0.1** (included in dependencies)

### Database Setup
1. **Create MySQL Database**:
   ```sql
   CREATE DATABASE hostel2;
   USE hostel2;
   ```

2. **Configure Database Connection**:
   - Default connection: `jdbc:mysql://localhost:3306/hostel2`
   - Username: `root`
   - Password: `` (empty)
   - Update `DBConnection.java` if different credentials needed

3. **Automatic Schema Creation**:
   - Tables are created automatically on first run
   - Initial data (rooms 1-100, default hostels) populated automatically

### Build & Run
1. **Clone Repository**:
   ```bash
   git clone <repository-url>
   cd hostel-management-system
   ```

2. **Compile Project**:
   ```bash
   mvn clean compile
   ```

3. **Run Application**:
   ```bash
   mvn javafx:run
   ```

   Or use the batch files:
   ```bash
   # Windows
   run-javafx.bat
   
   # Or direct execution
   java -cp target/classes --module-path "path/to/javafx/lib" --add-modules javafx.controls,javafx.fxml ui.MainApp
   ```

## 🔐 Authentication & Default Credentials

### Warden Login
- **Username**: `warden`
- **Password**: `warden123`
- **Access**: Full administrative privileges

### Student Login
- **Username**: Student's register number (e.g., `123`, `456`)
- **Password**: Same as register number by default
- **Example**: If register number is `123`, both username and password are `123`
- **Access**: Student-specific features only

### Password Management
- **Default Behavior**: All new students get their register number as password
- **Password Updates**: Passwords can be changed through the DataManager
- **Security**: Passwords stored in plain text (enhance with hashing for production)

## 📊 Data Persistence

### Current Implementation - MySQL Database
- **Database**: `hostel2` MySQL database
- **Connection**: JDBC with MySQL Connector/J 8.0.28
- **Schema Management**: Automatic table creation and migration
- **Key Features**:
  - Transactional operations for data consistency
  - Runtime schema updates (e.g., INT to BIGINT conversion)
  - Connection pooling and error recovery
  - Support for concurrent access

### Database Tables
- **`students`**: Complete student information with authentication
- **`room_allocations`**: Room occupancy tracking (001-100)
- **`rooms`**: Traditional room capacity management
- **`outpass`**: Outpass request workflow
- **`attendance`**: Daily attendance tracking

### Data Migration Features
- **Automatic Type Conversion**: INT to BIGINT for mobile numbers
- **Schema Versioning**: Runtime detection and upgrade of table structures
- **Backward Compatibility**: Handles existing data gracefully

## 📋 Usage Guide

### 👨‍💼 Warden Workflow

#### Initial Setup
1. **Login**: Use credentials `warden` / `warden123`
2. **Add Students**: Navigate to "Add Student" tab
   - Fill personal information (Name, Register Number, Gender, Mobile)
   - Add academic details (Year, Department)
   - Select hostel assignment
   - Add guardian information
   - Password automatically set to register number

#### Room Management
1. **Room Allocation**: Go to "Room Allocation" tab
   - View rooms 001-100 in table format
   - Click "Allocate" to assign student to room (enter register number)
   - Click "Remove" to remove student from room
   - Monitor occupancy status (Vacant/Full)
   - Maximum 3 students per room

#### Daily Operations
1. **Attendance Management**: Use "Mark Attendance" tab
   - View all students in table format
   - Use dropdown to mark Present/Absent for each student
   - Bulk operations: "Mark All Present", "Refresh List"

2. **Student Management**: "All Students" and "Student Info" tabs
   - View complete student database
   - Search by hostel or view all
   - Delete students with confirmation
   - Update student information

3. **Outpass Management**: "Manage Outpass" tab
   - Review pending requests in organized tabs
   - Approve/reject with automatic fee calculation
   - Track approved and rejected applications

### 👨‍🎓 Student Workflow

#### Login & Dashboard
1. **Login**: Use register number as both username and password
   - Example: Register number `123` → Username: `123`, Password: `123`
2. **Dashboard**: Access personal information and current status

#### Self-Service Features
1. **Outpass Application**: 
   - Submit requests with date range and reason
   - Track application status
   - View history of all requests

2. **Personal Information**:
   - View room assignment and roommates
   - Check attendance history
   - Monitor current fees and deductions

## 🛠️ Troubleshooting

### Common Issues

#### Database Connection Problems
```bash
# Error: "Failed to establish database connection"
# Solutions:
1. Verify MySQL server is running
2. Check database 'hostel2' exists
3. Verify connection credentials in DBConnection.java
4. Test connection: mysql -u root -p -h localhost
```

#### Compilation Errors
```bash
# Error: "Package javafx.* does not exist"
# Solution: Ensure JavaFX is in classpath
mvn clean compile  # Use Maven instead of direct javac

# Error: "Module not found"
# Solution: Check JavaFX module path
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml
```

#### Runtime Errors
```bash
# Error: "Table doesn't exist"
# Solution: Tables created automatically, but check MySQL permissions

# Error: "Data truncation" for mobile numbers
# Solution: Automatic INT→BIGINT conversion handles this

# Error: "Student not found"
# Solution: Ensure register numbers are entered correctly (integers only)
```

### Performance Optimization
- **Large Dataset**: Room allocation table loads 100 rows efficiently
- **Concurrent Access**: Database handles multiple warden sessions
- **Memory Usage**: JavaFX TableView with lazy loading for large student lists

### Development Notes
- **Hot Reload**: Not available; restart application after code changes
- **Debugging**: Enable verbose logging in DataManager methods
- **Testing**: Use test database to avoid affecting live data
1. Login with admission number (e.g., ADM001) and password (e.g., pass123)
2. Select "View Room Details" to see allocated room
3. Select "Apply for Outpass" with dates and reason
4. Select "View Fees" to check current fee status
5. Select "View Outpass Status" to track applications

## Build Actions Completed

### Phase 1: Core Data Models ✅
- ✅ Created Student.java with serializable attributes (admission number, name, password, room allocation, days out, fees)
- ✅ Created Room.java with room number, capacity, and occupancy tracking
- ✅ Created Outpass.java with request details and status management (PENDING, APPROVED, REJECTED)
- ✅ Created Attendance.java with date and presence status tracking
- ✅ Implemented Serializable interface for all models to support file-based persistence

## 🎯 Feature Summary

### ✅ Completed Features

#### Core Infrastructure
- ✅ **Java 21 LTS Migration**: Updated from earlier Java versions
- ✅ **JavaFX 21.0.1 UI**: Modern desktop application interface
- ✅ **MySQL Database Integration**: Complete database-driven architecture
- ✅ **Maven Build System**: Dependency management and build automation
- ✅ **BIGINT Support**: Handle 10+ digit mobile numbers correctly

#### Authentication System
- ✅ **Role-Based Access Control**: Warden vs Student interfaces
- ✅ **Default Password System**: Register number as default password
- ✅ **Session Management**: Login/logout with proper navigation
- ✅ **Password Management**: Update passwords through DataManager

#### Student Management
- ✅ **Complete Student Registration**: Personal, Academic, Hostel, Guardian info
- ✅ **Student Database Operations**: Add, view, update, delete with confirmation
- ✅ **Student Search & Filtering**: Search by hostel, view all students
- ✅ **Data Validation**: Mobile number format, required field validation

#### Room Allocation System
- ✅ **Room 001-100 Management**: Visual table showing all rooms
- ✅ **Multi-Occupant Rooms**: Up to 3 students per room
- ✅ **Real-Time Occupancy Tracking**: Automatic Full/Vacant status
- ✅ **Transactional Allocation**: Consistent room assignments with rollback
- ✅ **Student-Room Synchronization**: Update student.Room field automatically

#### Attendance Management
- ✅ **Bulk Attendance Interface**: Mark all students at once
- ✅ **Dropdown Controls**: Present/Absent per student
- ✅ **Real-Time Database Updates**: Immediate persistence
- ✅ **Attendance History**: Track daily attendance records

#### Database Architecture
- ✅ **Automatic Schema Creation**: Tables created on first run
- ✅ **Runtime Migration**: INT to BIGINT conversion for existing data
- ✅ **Connection Management**: Pooling, error recovery, fallback connections
- ✅ **Data Integrity**: Foreign key constraints and validation

#### User Interface
- ✅ **Modern JavaFX Design**: Clean, professional interface
- ✅ **Responsive Tables**: Sortable, resizable columns with proper data binding
- ✅ **Form Validation**: Real-time validation with user-friendly error messages
- ✅ **Confirmation Dialogs**: Safe operations for destructive actions
- ✅ **Navigation**: Tab-based interface with role-specific menus
- ✅ Added comprehensive input validation and error handling

### Phase 4: Main Application and Menu System ✅
- ✅ Created HostelManagementApp.java with menu-driven interface
- ✅ Implemented dual authentication system:
  - Warden login with fixed credentials (warden/1234)
  - Student login with admission number and password
- ✅ Built role-specific menu systems for Warden and Student
- ✅ Added sample data initialization on first run
- ✅ Integrated all managers and models into cohesive application
- ✅ Implemented graceful error handling and user feedback

### Phase 5: Documentation ✅
- ✅ Created comprehensive README.md with project overview
- ✅ Documented all features, components, and architecture
- ✅ Provided usage examples and compilation instructions
- ✅ Outlined SQL integration roadmap for future enhancements
- ✅ Created HTML documentation page (index.html) for web-based reference

## 🚧 Future Enhancements

### Planned Features
- 🔄 **Password Hashing**: Implement secure password storage with bcrypt
- 🔄 **Advanced Search**: Full-text search across student information
- 🔄 **Reporting System**: Generate PDF reports for attendance, occupancy, fees
- 🔄 **Email Notifications**: Automated notifications for outpass status
- 🔄 **Bulk Operations**: Import/export students via CSV files
- 🔄 **Audit Trail**: Log all operations for compliance and debugging

### Technical Improvements
- 🔄 **Connection Pooling**: Advanced database connection management
- 🔄 **Caching Layer**: Cache frequently accessed data for performance
- 🔄 **REST API**: Web service layer for mobile app integration
- 🔄 **Configuration Management**: External configuration files for deployment
- 🔄 **Logging Framework**: Structured logging with log levels and rotation
- 🔄 **Unit Testing**: Comprehensive test suite with JUnit 5

### UI/UX Enhancements
- 🔄 **Dark Mode**: Alternative theme for better user experience
- 🔄 **Data Export**: Export tables to Excel/PDF formats
- 🔄 **Advanced Filtering**: Multi-criteria filtering and sorting
- 🔄 **Dashboard Analytics**: Charts and graphs for occupancy trends
- 🔄 **Mobile Responsive**: Progressive Web App version

## 🤝 Contributing

### Development Setup
1. Fork the repository
2. Create feature branch: `git checkout -b feature/amazing-feature`
3. Make changes and test thoroughly
4. Commit changes: `git commit -m 'Add amazing feature'`
5. Push to branch: `git push origin feature/amazing-feature`
6. Open a Pull Request

### Code Standards
- **Java Style**: Follow Google Java Style Guide
- **Documentation**: JavaDoc for all public methods
- **Testing**: Unit tests for new features
- **Database**: All DDL changes must include migration scripts

## 📄 License

This project is licensed under the MIT License.

## 📞 Support & Contact

For questions and support:
- **Documentation**: Check this README and code comments
- **Issues**: Use GitHub Issues for bug reports
- **Discussions**: GitHub Discussions for questions

## 🏆 Acknowledgments

- **JavaFX Community**: For excellent UI framework
- **MySQL Team**: For robust database engine  
- **Apache Maven**: For build automation
- **Contributors**: All developers who contributed

---

**Built with ❤️ using Java 21, JavaFX 21.0.1, and MySQL**

## Troubleshooting

### Data Not Persisting
- Ensure `data/` directory has write permissions
- Check that .dat files are not corrupted
- Delete .dat files to reset data

### Compilation Errors
- Verify Java version is 8 or higher
- Ensure all source files are in correct directories
- Check for missing imports

### Runtime Issues
- Verify sample data is initialized on first run
- Check console output for error messages
- Ensure valid date format (yyyy-MM-dd) for outpass

## License
This project is created for educational purposes.

## Support
For issues or questions, refer to the code comments and documentation within each class.
