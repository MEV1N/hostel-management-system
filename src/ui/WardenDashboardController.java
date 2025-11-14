package ui;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.layout.StackPane;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import models.*;
import persistence.DataManager;
import java.util.List;
import java.util.Optional;

public class WardenDashboardController {

    @FXML
    private StackPane contentArea;

    private DataManager dataManager;

    @FXML
    public void initialize() {
        dataManager = MainApp.getDataManager();
        showOverview();
    }

    @FXML
    private void handleLogout() {
        try {
            MainApp.showLoginScreen();
        } catch (Exception e) {
            showAlert("Error", "Could not return to login screen", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void showOverview() {
        VBox content = new VBox(20);
        content.getStyleClass().add("content-section");

        Label title = new Label("Dashboard Overview");
        title.getStyleClass().add("section-title");

        // Stats Grid
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(20);
        statsGrid.getStyleClass().add("stats-grid");

        // Total Students
        VBox studentsCard = createStatCard("👥", String.valueOf(dataManager.getAllStudents().size()), "Total Students");
        statsGrid.add(studentsCard, 0, 0);

        // Total Rooms
        VBox roomsCard = createStatCard("🛏️", String.valueOf(dataManager.getAllRooms().size()), "Total Rooms");
        statsGrid.add(roomsCard, 1, 0);

        // Pending Outpasses
        long pendingCount = dataManager.getAllOutpasses().stream()
                .filter(o -> o.getStatus() == Outpass.Status.PENDING).count();
        VBox outpassCard = createStatCard("📝", String.valueOf(pendingCount), "Pending Outpasses");
        statsGrid.add(outpassCard, 2, 0);

        // Attendance Rate
        VBox attendanceCard = createStatCard("✓", "N/A", "Today's Attendance");
        statsGrid.add(attendanceCard, 3, 0);

        content.getChildren().addAll(title, statsGrid);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    @FXML
    private void showAddStudent() {
        VBox content = new VBox(20);
        content.getStyleClass().add("content-section");

        Label title = new Label("Add New Student");
        title.getStyleClass().add("section-title");

        ScrollPane scrollPane = new ScrollPane();
        VBox form = new VBox(20);
        form.getStyleClass().add("form-container");
        form.setPadding(new Insets(30));
        form.setMaxWidth(800);

        // Personal Information Section
        Label personalSection = new Label("Personal Information");
        personalSection.getStyleClass().add("section-subtitle");
        personalSection.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        GridPane personalGrid = new GridPane();
        personalGrid.setHgap(20);
        personalGrid.setVgap(15);

        // Row 1: Name and Register Number
        Label nameLabel = new Label("Full Name *");
        TextField nameField = new TextField();
        nameField.setPromptText("Enter student's full name");

        Label regLabel = new Label("Register Number *");
        TextField regField = new TextField();
        regField.setPromptText("e.g., ADM001");

        personalGrid.add(nameLabel, 0, 0);
        personalGrid.add(nameField, 1, 0);
        personalGrid.add(regLabel, 2, 0);
        personalGrid.add(regField, 3, 0);

        // Row 2: Gender and Mobile
        Label genderLabel = new Label("Gender *");
        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female", "Other");
        genderBox.setPromptText("Select gender");

        Label mobileLabel = new Label("Mobile Number *");
        TextField mobileField = new TextField();
        mobileField.setPromptText("Enter 10-digit mobile number");

        personalGrid.add(genderLabel, 0, 1);
        personalGrid.add(genderBox, 1, 1);
        personalGrid.add(mobileLabel, 2, 1);
        personalGrid.add(mobileField, 3, 1);

        // Academic Information Section
        Label academicSection = new Label("Academic Information");
        academicSection.getStyleClass().add("section-subtitle");
        academicSection.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        GridPane academicGrid = new GridPane();
        academicGrid.setHgap(20);
        academicGrid.setVgap(15);

        // Row 1: Year and Department
        Label yearLabel = new Label("Year *");
        ComboBox<String> yearBox = new ComboBox<>();
        yearBox.getItems().addAll("1st Year", "2nd Year", "3rd Year", "4th Year");
        yearBox.setPromptText("Select year");

        Label deptLabel = new Label("Department *");
        ComboBox<String> deptBox = new ComboBox<>();
        deptBox.getItems().addAll("Computer Science", "Information Technology", "Electronics", "Mechanical", "Civil",
                "Electrical", "Chemical", "Biotechnology");
        deptBox.setPromptText("Select department");

        academicGrid.add(yearLabel, 0, 0);
        academicGrid.add(yearBox, 1, 0);
        academicGrid.add(deptLabel, 2, 0);
        academicGrid.add(deptBox, 3, 0);

        // Hostel Information Section
        Label hostelSection = new Label("Hostel Information");
        hostelSection.getStyleClass().add("section-subtitle");
        hostelSection.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        GridPane hostelGrid = new GridPane();
        hostelGrid.setHgap(20);
        hostelGrid.setVgap(15);

        Label hostelLabel = new Label("Hostel *");
        ComboBox<String> hostelBox = new ComboBox<>();
        hostelBox.getItems().addAll("MH1 - Men's Hostel 1", "MH2 - Men's Hostel 2", "LH1 - Ladies Hostel 1",
                "LH2 - Ladies Hostel 2");
        hostelBox.setPromptText("Select hostel");

        Label roomLabel = new Label("Room Number");
        TextField roomField = new TextField();
        roomField.setPromptText("Leave empty for auto-allocation");

        hostelGrid.add(hostelLabel, 0, 0);
        hostelGrid.add(hostelBox, 1, 0);
        hostelGrid.add(roomLabel, 2, 0);
        hostelGrid.add(roomField, 3, 0);

        // Guardian Information Section
        Label guardianSection = new Label("Guardian Information");
        guardianSection.getStyleClass().add("section-subtitle");
        guardianSection.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        GridPane guardianGrid = new GridPane();
        guardianGrid.setHgap(20);
        guardianGrid.setVgap(15);

        Label guardianNameLabel = new Label("Guardian Name *");
        TextField guardianNameField = new TextField();
        guardianNameField.setPromptText("Enter guardian's full name");

        Label guardianMobileLabel = new Label("Guardian Mobile *");
        TextField guardianMobileField = new TextField();
        guardianMobileField.setPromptText("Enter guardian's mobile number");

        guardianGrid.add(guardianNameLabel, 0, 0);
        guardianGrid.add(guardianNameField, 1, 0);
        guardianGrid.add(guardianMobileLabel, 2, 0);
        guardianGrid.add(guardianMobileField, 3, 0);

        // Action Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addButton = new Button("Add Student");
        addButton.getStyleClass().add("btn-success");
        addButton.setPrefWidth(150);

        Button clearButton = new Button("Clear Form");
        clearButton.getStyleClass().add("btn-danger");
        clearButton.setPrefWidth(150);

        // Add Student Action
        addButton.setOnAction(e -> {
            // Validate required fields
            if (nameField.getText().trim().isEmpty() || regField.getText().trim().isEmpty() ||
                    genderBox.getValue() == null || mobileField.getText().trim().isEmpty() ||
                    yearBox.getValue() == null || deptBox.getValue() == null ||
                    hostelBox.getValue() == null || guardianNameField.getText().trim().isEmpty() ||
                    guardianMobileField.getText().trim().isEmpty()) {

                showAlert("Error", "Please fill all required fields marked with *", Alert.AlertType.ERROR);
                return;
            }

            // Check if student already exists
            if (dataManager.getStudent(regField.getText().trim()) != null) {
                showAlert("Error", "Student with this register number already exists", Alert.AlertType.ERROR);
                return;
            }

            // Validate mobile numbers
            String mobile = mobileField.getText().trim();
            String guardianMobile = guardianMobileField.getText().trim();
            if (!mobile.matches("\\d{10}") || !guardianMobile.matches("\\d{10}")) {
                showAlert("Error", "Mobile numbers must be exactly 10 digits", Alert.AlertType.ERROR);
                return;
            }

            try {
                // Extract hostel code from selection
                String hostelCode = hostelBox.getValue().split(" - ")[0];

                // Create new student using new schema
                Student newStudent = new Student();
                newStudent.setReg(Integer.parseInt(regField.getText().trim()));
                newStudent.setName(nameField.getText().trim());
                newStudent.setGender(genderBox.getValue());
                newStudent.setMobile(Long.parseLong(mobile));
                newStudent.setYear(Integer.parseInt(yearBox.getValue().replaceAll("[^0-9]", "")));
                newStudent.setDept(deptBox.getValue());
                newStudent.setHostel(hostelCode);
                newStudent.setGuardian(guardianNameField.getText().trim());
                newStudent.setNumber(Long.parseLong(guardianMobile));
                newStudent.setPresent(true);

                // Handle room allocation if specified
                String roomNoStr = roomField.getText().trim();
                if (!roomNoStr.isEmpty()) {
                    try {
                        int roomNo = Integer.parseInt(roomNoStr);
                        Room room = dataManager.getRoom(roomNo);
                        if (room != null && room.getOccupancy() < room.getCapacity()) {
                            newStudent.setRoom(roomNo);
                            room.addOccupant(newStudent.getAdmissionNo());
                        } else {
                            newStudent.setRoom(0); // No room allocated
                            showAlert("Warning",
                                    "Room " + roomNo + " is not available. Student added without room allocation.",
                                    Alert.AlertType.WARNING);
                        }
                    } catch (NumberFormatException ex) {
                        newStudent.setRoom(0); // No room allocated
                        showAlert("Warning", "Invalid room number. Student added without room allocation.",
                                Alert.AlertType.WARNING);
                    }
                } else {
                    // Set room to 0 if not specified (default value)
                    newStudent.setRoom(0);
                }

                // Add student to database
                dataManager.addStudent(newStudent);

                showAlert("Success", "Student " + newStudent.getName() + " added successfully!\nRegister No: "
                        + newStudent.getAdmissionNo(), Alert.AlertType.INFORMATION);

                // Clear form
                clearButton.fire();

            } catch (Exception ex) {
                showAlert("Error", "Failed to add student: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        // Clear Form Action
        clearButton.setOnAction(e -> {
            nameField.clear();
            regField.clear();
            genderBox.setValue(null);
            mobileField.clear();
            yearBox.setValue(null);
            deptBox.setValue(null);
            hostelBox.setValue(null);
            roomField.clear();
            guardianNameField.clear();
            guardianMobileField.clear();
        });

        buttonBox.getChildren().addAll(addButton, clearButton);

        // Add all sections to form
        form.getChildren().addAll(
                personalSection, personalGrid,
                academicSection, academicGrid,
                hostelSection, hostelGrid,
                guardianSection, guardianGrid,
                buttonBox);

        scrollPane.setContent(form);
        scrollPane.setFitToWidth(true);

        content.getChildren().addAll(title, scrollPane);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    @FXML
    private void showAllocateRoom() {
        VBox content = new VBox(20);
        content.getStyleClass().add("content-section");

        Label title = new Label("Allocate Room");
        title.getStyleClass().add("section-title");

        // Form
        VBox form = new VBox(15);
        form.getStyleClass().add("form-container");
        form.setPadding(new Insets(20));
        form.setMaxWidth(500);

        Label admLabel = new Label("Student Admission Number");
        TextField admField = new TextField();
        admField.setPromptText("e.g., ADM001");

        Label roomLabel = new Label("Room Number");
        TextField roomField = new TextField();
        roomField.setPromptText("e.g., 101");

        Button allocateBtn = new Button("Allocate Room");
        allocateBtn.getStyleClass().add("btn-primary");
        allocateBtn.setOnAction(e -> {
            String admNo = admField.getText().trim();
            String roomNoStr = roomField.getText().trim();

            if (admNo.isEmpty() || roomNoStr.isEmpty()) {
                showAlert("Error", "Please fill all fields", Alert.AlertType.ERROR);
                return;
            }

            try {
                int roomNo = Integer.parseInt(roomNoStr);
                Student student = dataManager.getStudent(admNo);

                if (student == null) {
                    showAlert("Error", "Student not found", Alert.AlertType.ERROR);
                    return;
                }

                Room room = dataManager.getRoom(roomNo);
                if (room == null) {
                    showAlert("Error", "Room not found", Alert.AlertType.ERROR);
                    return;
                }

                if (room.getOccupancy() >= room.getCapacity()) {
                    showAlert("Error", "Room is full", Alert.AlertType.ERROR);
                    return;
                }

                // Remove from old room if allocated
                if (student.getRoomNo() != -1 && student.getRoomNo() != 0) {
                    dataManager.removeStudentFromRoom(student.getRoomNo(), Integer.parseInt(admNo));
                }

                // Allocate new room using proper DataManager method
                dataManager.allocateStudentToRoom(roomNo, Integer.parseInt(admNo));

                showAlert("Success", "Room " + roomNo + " allocated to " + student.getName(),
                        Alert.AlertType.INFORMATION);
                admField.clear();
                roomField.clear();
                showAllocateRoom(); // Refresh

            } catch (NumberFormatException ex) {
                showAlert("Error", "Invalid room number", Alert.AlertType.ERROR);
            }
        });

        form.getChildren().addAll(admLabel, admField, roomLabel, roomField, allocateBtn);

        // Refresh Button
        Button refreshRoomsBtn = new Button("🔄 Refresh Room Status");
        refreshRoomsBtn.getStyleClass().add("btn-secondary");
        refreshRoomsBtn.setOnAction(e -> {
            showAllocateRoom(); // Refresh the entire view
            showAlert("Success", "Room status refreshed!", Alert.AlertType.INFORMATION);
        });

        // Room Status Overview
        Label roomStatusLabel = new Label("Room Status Overview");
        roomStatusLabel.getStyleClass().add("section-subtitle");

        // Legend
        HBox legend = new HBox(20);
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.setPadding(new Insets(10, 0, 10, 0));

        HBox availableLegend = new HBox(5);
        availableLegend.setAlignment(Pos.CENTER_LEFT);
        Label availableBox = new Label("  ");
        availableBox.setStyle(
                "-fx-background-color: #27ae60; -fx-pref-width: 20px; -fx-pref-height: 15px; -fx-background-radius: 3px;");
        Label availableText = new Label("Available");
        availableLegend.getChildren().addAll(availableBox, availableText);

        HBox occupiedLegend = new HBox(5);
        occupiedLegend.setAlignment(Pos.CENTER_LEFT);
        Label occupiedBox = new Label("  ");
        occupiedBox.setStyle(
                "-fx-background-color: #e74c3c; -fx-pref-width: 20px; -fx-pref-height: 15px; -fx-background-radius: 3px;");
        Label occupiedText = new Label("Fully Occupied");
        occupiedLegend.getChildren().addAll(occupiedBox, occupiedText);

        legend.getChildren().addAll(availableLegend, occupiedLegend);

        // Room Statistics
        int totalRooms = 0;
        int availableRooms = 0;
        int fullyOccupiedRooms = 0;
        int totalCapacity = 0;
        int totalOccupancy = 0;

        try {
            dataManager.refreshRoomOccupancy(); // Ensure fresh data
            List<Room> statsRooms = dataManager.getAllRooms();

            for (Room room : statsRooms) {
                totalRooms++;
                totalCapacity += room.getCapacity();
                int realOccupancy = dataManager.getRealRoomOccupancy(room.getRoomNo());
                totalOccupancy += realOccupancy;

                if (realOccupancy < room.getCapacity()) {
                    availableRooms++;
                } else {
                    fullyOccupiedRooms++;
                }
            }
        } catch (Exception e) {
            System.err.println("Error calculating room statistics: " + e.getMessage());
        }

        HBox statsBox = new HBox(30);
        statsBox.setAlignment(Pos.CENTER_LEFT);
        statsBox.setPadding(new Insets(10, 0, 15, 0));
        statsBox.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15px; -fx-background-radius: 8px;");

        Label totalStat = new Label("Total Rooms: " + totalRooms);
        totalStat.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label availableStat = new Label("Available: " + availableRooms);
        availableStat.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #27ae60;");

        Label occupiedStat = new Label("Fully Occupied: " + fullyOccupiedRooms);
        occupiedStat.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #e74c3c;");

        Label capacityStat = new Label("Overall Occupancy: " + totalOccupancy + "/" + totalCapacity + " beds");
        capacityStat.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #3498db;");

        statsBox.getChildren().addAll(totalStat, availableStat, occupiedStat, capacityStat);

        // Room Grid - optimized for full-width display
        FlowPane roomsPane = new FlowPane(20, 20);
        roomsPane.setPadding(new Insets(20));
        roomsPane.setAlignment(Pos.TOP_LEFT);

        // Refresh room occupancy based on actual student allocations
        try {
            dataManager.refreshRoomOccupancy();
        } catch (Exception e) {
            System.err.println("Warning: Could not refresh room occupancy: " + e.getMessage());
        }

        // Show ALL rooms with real status and color coding
        List<Room> allRooms = dataManager.getAllRooms();
        allRooms.sort((r1, r2) -> Integer.compare(r1.getRoomNo(), r2.getRoomNo())); // Sort by room number

        for (Room room : allRooms) {
            // Get real-time occupancy to ensure accuracy
            int realOccupancy = dataManager.getRealRoomOccupancy(room.getRoomNo());

            // Update room object with real occupancy if different
            if (realOccupancy != room.getOccupancy()) {
                room.setOccupancy(realOccupancy);
            }
            VBox roomCard = new VBox(8);
            roomCard.setAlignment(Pos.CENTER);
            roomCard.setPadding(new Insets(15));
            roomCard.setPrefSize(140, 120);

            // Determine availability status
            boolean isAvailable = room.getOccupancy() < room.getCapacity();
            int availableSpots = room.getCapacity() - room.getOccupancy();

            // Set background color based on availability
            String backgroundColor = isAvailable ? "#d5f4e6" : "#fadbd8"; // Light green or light red
            String borderColor = isAvailable ? "#27ae60" : "#e74c3c"; // Dark green or dark red

            roomCard.setStyle(String.format(
                    "-fx-background-color: %s; " +
                            "-fx-border-color: %s; " +
                            "-fx-border-width: 2px; " +
                            "-fx-border-radius: 8px; " +
                            "-fx-background-radius: 8px; " +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);",
                    backgroundColor, borderColor));

            Label roomNum = new Label("Room " + room.getRoomNo());
            roomNum.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

            Label hostelInfo = new Label(room.getHostel());
            hostelInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");

            Label capacityInfo = new Label("Capacity: " + room.getCapacity());
            capacityInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: #333;");

            Label occupancyInfo = new Label("Occupied: " + room.getOccupancy());
            occupancyInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: #333;");

            Label statusLabel;
            if (isAvailable) {
                statusLabel = new Label("✓ " + availableSpots + " spot" + (availableSpots == 1 ? "" : "s") + " free");
                statusLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60; -fx-font-size: 11px;");
            } else {
                statusLabel = new Label("✗ FULL");
                statusLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c; -fx-font-size: 11px;");
            }

            roomCard.getChildren().addAll(roomNum, hostelInfo, capacityInfo, occupancyInfo, statusLabel);
            roomsPane.getChildren().add(roomCard);
        }

        // Add all content including rooms directly to the main VBox
        content.getChildren().addAll(title, form, refreshRoomsBtn, roomStatusLabel, legend, statsBox, roomsPane);

        // Wrap entire content in ScrollPane to make whole page scrollable
        ScrollPane mainScroll = new ScrollPane();
        mainScroll.setContent(content);
        mainScroll.setFitToWidth(true);
        mainScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainScroll.getStyleClass().add("scroll-pane");

        contentArea.getChildren().clear();
        contentArea.getChildren().add(mainScroll);
    }

    @FXML
    private void showAttendance() {
        VBox content = new VBox(20);
        content.getStyleClass().add("content-section");

        Label title = new Label("Mark Attendance");
        title.getStyleClass().add("section-title");

        // Date Selection Section
        VBox dateSection = new VBox(10);
        dateSection.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 20px; -fx-background-radius: 8px;");

        Label dateLabel = new Label("Select Date for Attendance:");
        dateLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        HBox dateBox = new HBox(15);
        dateBox.setAlignment(Pos.CENTER_LEFT);

        DatePicker datePicker = new DatePicker();
        datePicker.setValue(java.time.LocalDate.now()); // Default to today
        datePicker.setStyle("-fx-pref-width: 200px;");

        Label selectedDateInfo = new Label("Marking attendance for: " + datePicker.getValue().toString());
        selectedDateInfo.setStyle("-fx-text-fill: #666; -fx-font-style: italic;");

        // Update info label when date changes (table refresh will be set up later)
        datePicker.setOnAction(e -> {
            selectedDateInfo.setText("Marking attendance for: " + datePicker.getValue().toString());
        });

        dateBox.getChildren().addAll(new Label("Date:"), datePicker);
        dateSection.getChildren().addAll(dateLabel, dateBox, selectedDateInfo);

        // Instructions
        Label instructionLabel = new Label("Mark attendance for selected date - Students sorted by room number:");
        instructionLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666; -fx-font-weight: bold;");

        // Default status information
        Label defaultStatusLabel = new Label(
                "ℹ️ All students default to 'Present' - Change to 'Absent' only when needed");
        defaultStatusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #2c3e50; -fx-background-color: #e8f4f8; " +
                "-fx-padding: 10px; -fx-background-radius: 5px; -fx-font-weight: bold;");

        // Attendance Table
        TableView<Student> attendanceTable = new TableView<>();
        attendanceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Room column (moved first for better organization)
        TableColumn<Student, String> roomCol = new TableColumn<>("Room No");
        roomCol.setCellValueFactory(data -> {
            int room = data.getValue().getRoom();
            String roomDisplay = room == 0 ? "Not Allocated" : String.valueOf(room);
            return new javafx.beans.property.SimpleStringProperty(roomDisplay);
        });
        roomCol.setPrefWidth(100);
        roomCol.setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;");

        // Name column (primary identifier)
        TableColumn<Student, String> nameCol = new TableColumn<>("Student Name");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        nameCol.setPrefWidth(200);
        nameCol.setStyle("-fx-font-weight: bold;");

        // Registration Number column
        TableColumn<Student, String> regCol = new TableColumn<>("Reg No");
        regCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getReg())));
        regCol.setPrefWidth(100);

        // Hostel column
        TableColumn<Student, String> hostelCol = new TableColumn<>("Hostel");
        hostelCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getHostel()));
        hostelCol.setPrefWidth(80);

        // Department column
        TableColumn<Student, String> deptCol = new TableColumn<>("Dept");
        deptCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDept()));
        deptCol.setPrefWidth(100);

        // Attendance Status column with ComboBox
        TableColumn<Student, ComboBox<String>> attendanceCol = new TableColumn<>("Attendance Status");
        attendanceCol.setCellValueFactory(data -> {
            ComboBox<String> comboBox = new ComboBox<>();
            comboBox.getItems().addAll("Present", "Absent");

            // Set default value based on attendance for selected date
            Student student = data.getValue();

            // Check if attendance already exists for the selected date (with error
            // handling)
            try {
                Boolean attendanceForDate = dataManager.getAttendanceForDate(student.getReg(), datePicker.getValue());
                if (attendanceForDate != null) {
                    // Use the recorded attendance for this date
                    comboBox.setValue(attendanceForDate ? "Present" : "Absent");
                } else {
                    // Default to Present for new attendance records
                    comboBox.setValue("Present");
                }
            } catch (Exception ex) {
                System.err.println(
                        "Warning: Could not load attendance for " + student.getName() + ": " + ex.getMessage());
                // Default to Present if we can't load attendance data
                comboBox.setValue("Present");
            }

            // Add listener to update database when value changes
            comboBox.setOnAction(e -> {
                String selectedValue = comboBox.getValue();
                boolean isPresent = "Present".equals(selectedValue);

                try {
                    // Get selected date from DatePicker
                    java.time.LocalDate selectedDate = datePicker.getValue();

                    // Update attendance for the selected date with tracking (for mess cut
                    // calculations)
                    dataManager.updateStudentAttendanceWithTracking(student.getReg(), isPresent);

                    // Record attendance in attendance table using student name as foreign key
                    dataManager.recordAttendanceByName(student.getName(), student.getReg(), selectedDate, isPresent);

                    // Update the student object
                    student.setPresent(isPresent);

                    // Show confirmation with date and room number
                    String status = isPresent ? "Present" : "Absent";
                    String roomInfo = student.getRoom() == 0 ? "No Room" : "Room " + student.getRoom();
                    showAlert("Attendance Updated",
                            student.getName() + " (" + roomInfo + ") marked as " + status + " for " + selectedDate,
                            Alert.AlertType.INFORMATION);

                } catch (Exception ex) {
                    showAlert("Error", "Failed to update attendance for " + student.getName() + ": " + ex.getMessage(),
                            Alert.AlertType.ERROR);

                    // Revert the combobox to previous value
                    comboBox.setValue(student.isPresent() ? "Present" : "Absent");
                }
            });

            return new javafx.beans.property.SimpleObjectProperty<>(comboBox);
        });
        attendanceCol.setPrefWidth(150);

        // Add columns in logical order: Room, Name, Reg No, Hostel, Dept, Attendance
        attendanceTable.getColumns().add(roomCol);
        attendanceTable.getColumns().add(nameCol);
        attendanceTable.getColumns().add(regCol);
        attendanceTable.getColumns().add(hostelCol);
        attendanceTable.getColumns().add(deptCol);
        attendanceTable.getColumns().add(attendanceCol);

        // Initialize default attendance for today's date (with error handling)
        try {
            dataManager.initializeDefaultAttendance(datePicker.getValue());
        } catch (Exception e) {
            System.err.println("Warning: Could not initialize default attendance: " + e.getMessage());
            // Continue without failing - attendance can still be marked manually
        }

        // Load all students and sort by room number for better organization
        ObservableList<Student> students = FXCollections.observableArrayList();
        try {
            students.addAll(dataManager.getAllStudents());
        } catch (Exception e) {
            System.err.println("Error loading students: " + e.getMessage());
            showAlert("Database Error", "Could not load student list. Please check database connection.",
                    Alert.AlertType.ERROR);
            return; // Exit early if we can't load students
        }
        students.sort((s1, s2) -> {
            // Sort by room number first, then by name
            if (s1.getRoom() != s2.getRoom()) {
                return Integer.compare(s1.getRoom(), s2.getRoom());
            }
            return s1.getName().compareTo(s2.getName());
        });
        attendanceTable.setItems(students);

        // Now that the table is created, update the date picker listener to refresh the
        // table
        datePicker.setOnAction(e -> {
            selectedDateInfo.setText("Marking attendance for: " + datePicker.getValue().toString());

            try {
                // Initialize default attendance (Present) for all students for the selected
                // date
                dataManager.initializeDefaultAttendance(datePicker.getValue());

                // Reload students and sort by room number
                ObservableList<Student> refreshedStudents = FXCollections
                        .observableArrayList(dataManager.getAllStudents());
                refreshedStudents.sort((s1, s2) -> {
                    // Sort by room number first, then by name
                    if (s1.getRoom() != s2.getRoom()) {
                        return Integer.compare(s1.getRoom(), s2.getRoom());
                    }
                    return s1.getName().compareTo(s2.getName());
                });
                attendanceTable.setItems(refreshedStudents);

                // Refresh the table to update ComboBox values for the new date
                attendanceTable.refresh();
            } catch (Exception ex) {
                System.err.println("Error updating attendance for new date: " + ex.getMessage());
                showAlert("Error", "Could not update attendance for selected date: " + ex.getMessage(),
                        Alert.AlertType.ERROR);
            }
        });

        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button refreshButton = new Button("Refresh List");
        refreshButton.getStyleClass().add("btn-primary");
        refreshButton.setOnAction(e -> {
            // Reload students from database and sort by room
            ObservableList<Student> refreshedStudents = FXCollections.observableArrayList(dataManager.getAllStudents());
            refreshedStudents.sort((s1, s2) -> {
                if (s1.getRoom() != s2.getRoom()) {
                    return Integer.compare(s1.getRoom(), s2.getRoom());
                }
                return s1.getName().compareTo(s2.getName());
            });
            attendanceTable.setItems(refreshedStudents);
            showAlert("Success", "Student list refreshed and sorted by room number!", Alert.AlertType.INFORMATION);
        });

        Button markAllPresentButton = new Button("Mark All Present for Selected Date");
        markAllPresentButton.getStyleClass().add("btn-success");
        markAllPresentButton.setOnAction(e -> {
            try {
                java.time.LocalDate selectedDate = datePicker.getValue();

                for (Student student : students) {
                    // Update with tracking for consecutive days and mess cut
                    dataManager.updateStudentAttendanceWithTracking(student.getReg(), true);

                    // Record in attendance table using student name as foreign key
                    dataManager.recordAttendanceByName(student.getName(), student.getReg(), selectedDate, true);

                    student.setPresent(true);
                }
                // Refresh the table
                attendanceTable.refresh();
                showAlert("Success",
                        "All students marked as Present for " + selectedDate + "!",
                        Alert.AlertType.INFORMATION);
            } catch (Exception ex) {
                showAlert("Error", "Failed to mark all present: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        buttonBox.getChildren().addAll(refreshButton, markAllPresentButton);

        content.getChildren().addAll(title, dateSection, instructionLabel, defaultStatusLabel, attendanceTable,
                buttonBox);
        VBox.setVgrow(attendanceTable, Priority.ALWAYS);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    @FXML
    private void showOutpass() {
        VBox content = new VBox(20);
        content.getStyleClass().add("content-section");

        Label title = new Label("Manage Outpass Applications");
        title.getStyleClass().add("section-title");

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Pending Tab
        Tab pendingTab = new Tab("Pending");
        ScrollPane pendingScroll = new ScrollPane();
        VBox pendingBox = new VBox(15);
        pendingBox.setPadding(new Insets(15));

        List<Outpass> pending = dataManager.getAllOutpasses().stream()
                .filter(o -> o.getStatus() == Outpass.Status.PENDING)
                .toList();

        if (pending.isEmpty()) {
            pendingBox.getChildren().add(new Label("No pending outpass applications"));
        } else {
            for (Outpass outpass : pending) {
                pendingBox.getChildren().add(createOutpassCard(outpass));
            }
        }

        pendingScroll.setContent(pendingBox);
        pendingScroll.setFitToWidth(true);
        pendingTab.setContent(pendingScroll);

        // Approved Tab
        Tab approvedTab = new Tab("Approved");
        ScrollPane approvedScroll = new ScrollPane();
        VBox approvedBox = new VBox(15);
        approvedBox.setPadding(new Insets(15));

        List<Outpass> approved = dataManager.getAllOutpasses().stream()
                .filter(o -> o.getStatus() == Outpass.Status.APPROVED)
                .toList();

        if (approved.isEmpty()) {
            approvedBox.getChildren().add(new Label("No approved outpass applications"));
        } else {
            for (Outpass outpass : approved) {
                approvedBox.getChildren().add(createOutpassCard(outpass));
            }
        }

        approvedScroll.setContent(approvedBox);
        approvedScroll.setFitToWidth(true);
        approvedTab.setContent(approvedScroll);

        // Rejected Tab
        Tab rejectedTab = new Tab("Rejected");
        ScrollPane rejectedScroll = new ScrollPane();
        VBox rejectedBox = new VBox(15);
        rejectedBox.setPadding(new Insets(15));

        List<Outpass> rejected = dataManager.getAllOutpasses().stream()
                .filter(o -> o.getStatus() == Outpass.Status.REJECTED)
                .toList();

        if (rejected.isEmpty()) {
            rejectedBox.getChildren().add(new Label("No rejected outpass applications"));
        } else {
            for (Outpass outpass : rejected) {
                rejectedBox.getChildren().add(createOutpassCard(outpass));
            }
        }

        rejectedScroll.setContent(rejectedBox);
        rejectedScroll.setFitToWidth(true);
        rejectedTab.setContent(rejectedScroll);

        tabPane.getTabs().addAll(pendingTab, approvedTab, rejectedTab);

        content.getChildren().addAll(title, tabPane);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    @FXML
    private void showStudents() {
        VBox content = new VBox(20);
        content.getStyleClass().add("content-section");

        Label title = new Label("All Students");
        title.getStyleClass().add("section-title");

        TableView<Student> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Registration Number column
        TableColumn<Student, String> regCol = new TableColumn<>("Reg No");
        regCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getReg())));

        // Name column
        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));

        // Gender column
        TableColumn<Student, String> genderCol = new TableColumn<>("Gender");
        genderCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getGender()));

        // Mobile column
        TableColumn<Student, String> mobileCol = new TableColumn<>("Mobile");
        mobileCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getMobile())));

        // Year column
        TableColumn<Student, String> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getYear())));

        // Department column
        TableColumn<Student, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDept()));

        // Hostel column
        TableColumn<Student, String> hostelCol = new TableColumn<>("Hostel");
        hostelCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getHostel()));

        // Room column
        TableColumn<Student, String> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(data -> {
            int room = data.getValue().getRoom();
            return new javafx.beans.property.SimpleStringProperty(room == 0 ? "Not Allocated" : String.valueOf(room));
        });

        // Guardian column
        TableColumn<Student, String> guardianCol = new TableColumn<>("Guardian");
        guardianCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getGuardian()));

        // Guardian Number column
        TableColumn<Student, String> guardianNoCol = new TableColumn<>("Guardian No");
        guardianNoCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getNumber())));

        // Present status column
        TableColumn<Student, String> presentCol = new TableColumn<>("Present");
        presentCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(data.getValue().isPresent() ? "Yes" : "No"));

        // Actions column with delete button
        TableColumn<Student, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(param -> new TableCell<Student, Void>() {
            private final Button deleteBtn = new Button("Delete");

            {
                deleteBtn.getStyleClass().add("btn-danger");
                deleteBtn.setPrefWidth(70);
                deleteBtn.setOnAction(event -> {
                    Student student = getTableView().getItems().get(getIndex());
                    showDeleteConfirmation(student, table);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteBtn);
                }
            }
        });

        table.getColumns().add(regCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(genderCol);
        table.getColumns().add(mobileCol);
        table.getColumns().add(yearCol);
        table.getColumns().add(deptCol);
        table.getColumns().add(hostelCol);
        table.getColumns().add(roomCol);
        table.getColumns().add(guardianCol);
        table.getColumns().add(guardianNoCol);
        table.getColumns().add(presentCol);
        table.getColumns().add(actionsCol);

        ObservableList<Student> students = FXCollections.observableArrayList(dataManager.getAllStudents());
        table.setItems(students);

        content.getChildren().addAll(title, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    private void showDeleteConfirmation(Student student, TableView<Student> table) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Student");
        alert.setHeaderText("Delete Student Confirmation");
        alert.setContentText("Are you sure you want to delete student: " + student.getName() +
                " (Reg No: " + student.getReg() + ")?\n\nThis action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // Delete from database
                dataManager.deleteStudent(student.getReg());

                // Remove from table
                table.getItems().remove(student);

                // Show success message
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Success");
                successAlert.setHeaderText(null);
                successAlert.setContentText("Student '" + student.getName() + "' has been deleted successfully!");
                successAlert.showAndWait();
            } catch (Exception e) {
                // Show error message if deletion fails
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Error");
                errorAlert.setHeaderText("Failed to Delete Student");
                errorAlert.setContentText("An error occurred while deleting the student: " + e.getMessage());
                errorAlert.showAndWait();
            }
        }
    }

    @FXML
    private void showRooms() {
        VBox content = new VBox(12);
        content.getStyleClass().add("content-section");

        Label title = new Label("Room Allocation (001 - 100)");
        title.getStyleClass().add("section-title");

        // Table view for room allocations
        TableView<models.RoomAllocation> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<models.RoomAllocation, String> roomCol = new TableColumn<>("Room No");
        roomCol.setCellValueFactory(
                c -> new javafx.beans.property.SimpleStringProperty(String.format("%03d", c.getValue().getRoomNo())));
        roomCol.setPrefWidth(80);

        TableColumn<models.RoomAllocation, String> s1Col = new TableColumn<>("Student 1");
        s1Col.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStudent1() == null ? "" : c.getValue().getStudent1()));

        TableColumn<models.RoomAllocation, String> s2Col = new TableColumn<>("Student 2");
        s2Col.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStudent2() == null ? "" : c.getValue().getStudent2()));

        TableColumn<models.RoomAllocation, String> s3Col = new TableColumn<>("Student 3");
        s3Col.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStudent3() == null ? "" : c.getValue().getStudent3()));

        TableColumn<models.RoomAllocation, String> sitCol = new TableColumn<>("Situation");
        sitCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getSituation()));

        TableColumn<models.RoomAllocation, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(param -> new TableCell<models.RoomAllocation, Void>() {
            private final Button allocateBtn = new Button("Allocate");
            private final Button removeBtn = new Button("Remove");

            {
                allocateBtn.getStyleClass().add("btn-primary");
                allocateBtn.setOnAction(e -> {
                    RoomAllocation ra = getTableView().getItems().get(getIndex());
                    TextInputDialog dlg = new TextInputDialog();
                    dlg.setTitle("Allocate Student to Room " + String.format("%03d", ra.getRoomNo()));
                    dlg.setHeaderText("Enter student register number (integer)");
                    dlg.setContentText("Reg No:");
                    Optional<String> res = dlg.showAndWait();
                    res.ifPresent(regStr -> {
                        try {
                            int reg = Integer.parseInt(regStr.trim());
                            dataManager.allocateStudentToRoom(ra.getRoomNo(), reg);
                            showAlert("Success", "Allocated student (Reg: " + reg + ") to room "
                                    + String.format("%03d", ra.getRoomNo()), Alert.AlertType.INFORMATION);
                            showRooms(); // refresh
                        } catch (NumberFormatException ex) {
                            showAlert("Error", "Invalid registration number", Alert.AlertType.ERROR);
                        } catch (Exception ex) {
                            showAlert("Error", "Allocation failed: " + ex.getMessage(), Alert.AlertType.ERROR);
                        }
                    });
                });

                removeBtn.getStyleClass().add("btn-danger");
                removeBtn.setOnAction(e -> {
                    RoomAllocation ra = getTableView().getItems().get(getIndex());
                    TextInputDialog dlg = new TextInputDialog();
                    dlg.setTitle("Remove Student from Room " + String.format("%03d", ra.getRoomNo()));
                    dlg.setHeaderText("Enter student register number to remove");
                    dlg.setContentText("Reg No:");
                    Optional<String> res = dlg.showAndWait();
                    res.ifPresent(regStr -> {
                        try {
                            int reg = Integer.parseInt(regStr.trim());
                            dataManager.removeStudentFromRoom(ra.getRoomNo(), reg);
                            showAlert("Success", "Removed student (Reg: " + reg + ") from room "
                                    + String.format("%03d", ra.getRoomNo()), Alert.AlertType.INFORMATION);
                            showRooms(); // refresh
                        } catch (NumberFormatException ex) {
                            showAlert("Error", "Invalid registration number", Alert.AlertType.ERROR);
                        } catch (Exception ex) {
                            showAlert("Error", "Removal failed: " + ex.getMessage(), Alert.AlertType.ERROR);
                        }
                    });
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(8, allocateBtn, removeBtn);
                    setGraphic(box);
                }
            }
        });

        table.getColumns().add(roomCol);
        table.getColumns().add(s1Col);
        table.getColumns().add(s2Col);
        table.getColumns().add(s3Col);
        table.getColumns().add(sitCol);
        table.getColumns().add(actionsCol);

        ObservableList<models.RoomAllocation> rows = FXCollections
                .observableArrayList(dataManager.getAllRoomAllocations());
        table.setItems(rows);

        // Add quick controls
        HBox controls = new HBox(10);
        Button refresh = new Button("Refresh");
        refresh.getStyleClass().add("btn-primary");
        refresh.setOnAction(e -> {
            table.setItems(FXCollections.observableArrayList(dataManager.getAllRoomAllocations()));
        });

        Button autoFillZero = new Button("Mark Empty Rooms Vacant");
        autoFillZero.getStyleClass().add("btn-secondary");
        autoFillZero.setOnAction(e -> {
            // simply refresh; DB initialization ensures rooms exist
            table.setItems(FXCollections.observableArrayList(dataManager.getAllRoomAllocations()));
            showAlert("Info", "Refreshed room allocations.", Alert.AlertType.INFORMATION);
        });

        controls.getChildren().addAll(refresh, autoFillZero);

        content.getChildren().addAll(title, controls, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    private VBox createStatCard(String icon, String value, String label) {
        VBox card = new VBox(10);
        card.getStyleClass().add("stat-card");
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(25));
        card.setPrefHeight(120);

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 48px;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");

        Label descLabel = new Label(label);
        descLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        card.getChildren().addAll(iconLabel, valueLabel, descLabel);
        return card;
    }

    private VBox createOutpassCard(Outpass outpass) {
        VBox card = new VBox(10);
        card.getStyleClass().addAll("outpass-card", outpass.getStatus().toString().toLowerCase());
        card.setPadding(new Insets(15));

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(header, Priority.ALWAYS);

        Label idLabel = new Label("ID: " + outpass.getOutpassId());
        idLabel.setStyle("-fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusLabel = new Label(outpass.getStatus().toString());
        statusLabel.getStyleClass().addAll("outpass-status", outpass.getStatus().toString().toLowerCase());

        header.getChildren().addAll(idLabel, spacer, statusLabel);

        Student student = dataManager.getStudent(outpass.getAdmissionNo());
        String studentName = student != null ? student.getName() : "Unknown";

        Label studentLabel = new Label("Student: " + studentName + " (" + outpass.getAdmissionNo() + ")");
        Label datesLabel = new Label("From: " + outpass.getStartDate() + " To: " + outpass.getEndDate());
        Label daysLabel = new Label("Days: " + outpass.getDaysRequested());
        Label reasonLabel = new Label("Reason: " + outpass.getReason());

        card.getChildren().addAll(header, studentLabel, datesLabel, daysLabel, reasonLabel);

        if (outpass.getStatus() == Outpass.Status.PENDING) {
            HBox actions = new HBox(10);
            Button approveBtn = new Button("Approve");
            approveBtn.getStyleClass().add("btn-success");
            approveBtn.setOnAction(e -> {
                outpass.setStatus(Outpass.Status.APPROVED);
                dataManager.updateOutpass(outpass);
                if (student != null) {
                    student.setDaysOut(student.getDaysOut() + outpass.getDaysRequested());
                    double reduction = outpass.getDaysRequested() * 100;
                    student.setFinalFee(Math.max(0, student.getFinalFee() - reduction));
                    dataManager.updateStudent(student);
                }
                showAlert("Success", "Outpass approved", Alert.AlertType.INFORMATION);
                showOutpass(); // Refresh
            });

            Button rejectBtn = new Button("Reject");
            rejectBtn.getStyleClass().add("btn-danger");
            rejectBtn.setOnAction(e -> {
                outpass.setStatus(Outpass.Status.REJECTED);
                dataManager.updateOutpass(outpass);
                showAlert("Info", "Outpass rejected", Alert.AlertType.INFORMATION);
                showOutpass(); // Refresh
            });

            actions.getChildren().addAll(approveBtn, rejectBtn);
            card.getChildren().add(actions);
        }

        return card;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
