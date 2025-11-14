package ui;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import models.*;
import persistence.DataManager;
import java.util.List;

public class StudentDashboardController {

    @FXML
    private StackPane contentArea;
    @FXML
    private Label studentNameLabel;

    private DataManager dataManager;
    private Student student;

    public void setStudent(Student student) {
        this.student = student;
        studentNameLabel.setText("👤 " + student.getName());
        showOverview();
    }

    @FXML
    public void initialize() {
        dataManager = MainApp.getDataManager();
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

        Label title = new Label("My Dashboard");
        title.getStyleClass().add("section-title");

        // Profile Card
        VBox profileCard = new VBox(15);
        profileCard.getStyleClass().add("profile-card");
        profileCard.setPadding(new Insets(25));

        HBox profileHeader = new HBox(20);
        profileHeader.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label("👤");
        avatar.setStyle("-fx-font-size: 60px;");

        VBox profileInfo = new VBox(5);
        Label nameLabel = new Label(student.getName());
        nameLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Label admLabel = new Label(student.getAdmissionNo());
        admLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
        profileInfo.getChildren().addAll(nameLabel, admLabel);

        profileHeader.getChildren().addAll(avatar, profileInfo);

        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(20);
        detailsGrid.setVgap(15);
        detailsGrid.setPadding(new Insets(15, 0, 0, 0));

        addDetailRow(detailsGrid, 0, "Room Number:",
                student.getRoomNo() == -1 ? "Not Allocated" : "Room " + student.getRoomNo());

        int attendanceRate = student.getTotalDays() > 0
                ? (int) Math.round((student.getAttendanceCount() * 100.0) / student.getTotalDays())
                : 0;
        addDetailRow(detailsGrid, 1, "Attendance Rate:", attendanceRate + "%");
        addDetailRow(detailsGrid, 2, "Days Out:", String.valueOf(student.getDaysOut()));
        addDetailRow(detailsGrid, 3, "Total Fee:", String.format("₹%.2f", student.getTotalFee()));
        addDetailRow(detailsGrid, 4, "Final Fee:", String.format("₹%.2f", student.getFinalFee()));

        profileCard.getChildren().addAll(profileHeader, new Separator(), detailsGrid);

        content.getChildren().addAll(title, profileCard);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    @FXML
    private void showRoom() {
        VBox content = new VBox(20);
        content.getStyleClass().add("content-section");

        Label title = new Label("Room Details");
        title.getStyleClass().add("section-title");

        VBox infoCard = new VBox(15);
        infoCard.getStyleClass().add("info-box");
        infoCard.setPadding(new Insets(25));

        if (student.getRoomNo() <= 0) {
            Label notAllocated = new Label("Room not allocated yet. Please contact the warden.");
            notAllocated.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");
            infoCard.getChildren().add(notAllocated);
        } else {
            Room room = dataManager.getRoom(student.getRoomNo());

            // Get actual occupancy from students table regardless of room entry
            List<Student> roomOccupants = dataManager.getStudentsByRoom(student.getRoomNo());
            int actualOccupancy = roomOccupants.size();

            GridPane detailsGrid = new GridPane();
            detailsGrid.setVgap(15);
            detailsGrid.setHgap(20);

            if (room != null) {
                // Room exists in rooms table
                addDetailRow(detailsGrid, 0, "Room Number:", String.valueOf(room.getRoomNo()));
                addDetailRow(detailsGrid, 1, "Capacity:", room.getCapacity() + " persons");
                addDetailRow(detailsGrid, 2, "Current Occupancy:", actualOccupancy + "/" + room.getCapacity());
            } else {
                // Room doesn't exist in rooms table, but student has room number - show basic
                // info
                addDetailRow(detailsGrid, 0, "Room Number:", String.valueOf(student.getRoomNo()));
                addDetailRow(detailsGrid, 1, "Capacity:", "Not specified");
                addDetailRow(detailsGrid, 2, "Current Occupancy:", actualOccupancy + " students");
            }

            // Get all students in the same room from the database
            List<Student> roommates = dataManager.getStudentsByRoom(student.getRoomNo());

            if (roommates.size() > 1) {
                // Create a detailed roommates section
                VBox roommatesSection = new VBox(10);
                Label roommatesLabel = new Label("Roommates:");
                roommatesLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
                roommatesSection.getChildren().add(roommatesLabel);

                boolean hasRoommates = false;
                for (Student roommate : roommates) {
                    // Skip the current student
                    if (roommate.getReg() != student.getReg()) {
                        hasRoommates = true;

                        // Check if roommate is present today
                        boolean isPresent = dataManager.isStudentPresentToday(String.valueOf(roommate.getReg()));

                        // Create roommate info row
                        HBox roommateInfo = new HBox(10);
                        roommateInfo.setAlignment(Pos.CENTER_LEFT);

                        Label nameLabel = new Label(roommate.getName());
                        nameLabel.setStyle("-fx-text-fill: #34495e; -fx-font-size: 14px;");

                        Label regLabel = new Label("(" + roommate.getReg() + ")");
                        regLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");

                        Label statusLabel = new Label(isPresent ? "✅ Present" : "❌ Absent");
                        statusLabel.setStyle("-fx-font-size: 12px; " +
                                (isPresent ? "-fx-text-fill: #27ae60;" : "-fx-text-fill: #e74c3c;"));

                        Region spacer = new Region();
                        HBox.setHgrow(spacer, Priority.ALWAYS);

                        roommateInfo.getChildren().addAll(nameLabel, regLabel, spacer, statusLabel);
                        roommatesSection.getChildren().add(roommateInfo);
                    }
                }

                if (hasRoommates) {
                    // Add roommates section to the details grid
                    Label roommatesGridLabel = new Label("Roommates:");
                    roommatesGridLabel.getStyleClass().add("detail-label");
                    detailsGrid.add(roommatesGridLabel, 0, 3);
                    detailsGrid.add(roommatesSection, 1, 3);
                }
            }

            infoCard.getChildren().add(detailsGrid);
        }

        content.getChildren().addAll(title, infoCard);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    /*
     * ATTENDANCE FEATURE REMOVED
     * 
     * @FXML
     * private void showAttendance() {
     * VBox content = new VBox(20);
     * content.getStyleClass().add("content-section");
     * 
     * Label title = new Label("My Attendance");
     * title.getStyleClass().add("section-title");
     * 
     * // Mark Attendance Form
     * VBox form = new VBox(15);
     * form.getStyleClass().add("form-container");
     * form.setPadding(new Insets(20));
     * form.setMaxWidth(500);
     * 
     * Label statusLabel = new Label("Mark yourself present today?");
     * ToggleGroup statusGroup = new ToggleGroup();
     * RadioButton presentBtn = new RadioButton("Yes, I'm Present");
     * presentBtn.setToggleGroup(statusGroup);
     * presentBtn.setSelected(true);
     * RadioButton absentBtn = new RadioButton("No, I'm Absent");
     * absentBtn.setToggleGroup(statusGroup);
     * HBox statusBox = new HBox(15, presentBtn, absentBtn);
     * 
     * Button submitBtn = new Button("Submit Attendance");
     * submitBtn.getStyleClass().add("btn-primary");
     * submitBtn.setOnAction(e -> {
     * boolean present = presentBtn.isSelected();
     * LocalDate today = LocalDate.now();
     * 
     * // Check if already marked
     * List<Attendance> todayRecords = dataManager.getAttendanceByDate(today);
     * boolean alreadyMarked = todayRecords.stream()
     * .anyMatch(a -> a.getAdmissionNo().equals(student.getAdmissionNo()));
     * 
     * if (alreadyMarked) {
     * showAlert("Info", "Attendance already marked for today!",
     * Alert.AlertType.INFORMATION);
     * return;
     * }
     * 
     * Attendance attendance = new Attendance(student.getAdmissionNo(), today,
     * present);
     * dataManager.addAttendance(attendance);
     * 
     * student.setTotalDays(student.getTotalDays() + 1);
     * if (present) {
     * student.setAttendanceCount(student.getAttendanceCount() + 1);
     * }
     * dataManager.saveData();
     * 
     * showAlert("Success", "Attendance marked successfully!",
     * Alert.AlertType.INFORMATION);
     * showAttendance(); // Refresh
     * });
     * 
     * form.getChildren().addAll(statusLabel, statusBox, submitBtn);
     * 
     * // Attendance Stats
     * VBox statsCard = new VBox(15);
     * statsCard.getStyleClass().add("info-box");
     * statsCard.setPadding(new Insets(20));
     * 
     * Label statsTitle = new Label("Attendance Summary");
     * statsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
     * 
     * GridPane statsGrid = new GridPane();
     * statsGrid.setHgap(20);
     * statsGrid.setVgap(15);
     * 
     * int attendanceRate = student.getTotalDays() > 0
     * ? (int) Math.round((student.getAttendanceCount() * 100.0) /
     * student.getTotalDays())
     * : 0;
     * 
     * addDetailRow(statsGrid, 0, "Days Present:",
     * String.valueOf(student.getAttendanceCount()));
     * addDetailRow(statsGrid, 1, "Days Absent:",
     * String.valueOf(student.getTotalDays() - student.getAttendanceCount()));
     * addDetailRow(statsGrid, 2, "Attendance Rate:", attendanceRate + "%");
     * 
     * statsCard.getChildren().addAll(statsTitle, statsGrid);
     * 
     * content.getChildren().addAll(title, form, statsCard);
     * contentArea.getChildren().clear();
     * contentArea.getChildren().add(content);
     * }
     */

    @FXML
    private void showOutpass() {
        VBox content = new VBox(20);
        content.getStyleClass().add("content-section");

        Label title = new Label("Apply for Outpass");
        title.getStyleClass().add("section-title");

        // Application Form
        VBox form = new VBox(15);
        form.getStyleClass().add("form-container");
        form.setPadding(new Insets(20));
        form.setMaxWidth(600);

        Label startLabel = new Label("Start Date");
        DatePicker startDate = new DatePicker();
        startDate.setPromptText("Select start date");

        Label endLabel = new Label("End Date");
        DatePicker endDate = new DatePicker();
        endDate.setPromptText("Select end date");

        Label reasonLabel = new Label("Reason");
        TextArea reasonArea = new TextArea();
        reasonArea.setPromptText("Enter reason for outpass...");
        reasonArea.setPrefRowCount(4);

        Button applyBtn = new Button("Submit Application");
        applyBtn.getStyleClass().add("btn-primary");
        applyBtn.setOnAction(e -> {
            if (startDate.getValue() == null || endDate.getValue() == null || reasonArea.getText().trim().isEmpty()) {
                showAlert("Error", "Please fill all fields", Alert.AlertType.ERROR);
                return;
            }

            if (endDate.getValue().isBefore(startDate.getValue())) {
                showAlert("Error", "End date cannot be before start date", Alert.AlertType.ERROR);
                return;
            }

            String outpassId = "OP" + student.getReg() + "_" + System.currentTimeMillis();

            Outpass outpass = new Outpass(outpassId, student.getAdmissionNo(),
                    startDate.getValue(), endDate.getValue(), reasonArea.getText().trim());
            dataManager.addOutpass(outpass);

            showAlert("Success", "Outpass application submitted successfully!", Alert.AlertType.INFORMATION);
            startDate.setValue(null);
            endDate.setValue(null);
            reasonArea.clear();
            showOutpass(); // Refresh
        });

        form.getChildren().addAll(startLabel, startDate, endLabel, endDate, reasonLabel, reasonArea, applyBtn);

        // My Applications
        Label listTitle = new Label("My Outpass Applications");
        listTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ScrollPane scroll = new ScrollPane();
        VBox outpassList = new VBox(15);
        outpassList.setPadding(new Insets(15));

        List<Outpass> myOutpasses = dataManager.getStudentOutpasses(student.getAdmissionNo());

        if (myOutpasses.isEmpty()) {
            outpassList.getChildren().add(new Label("No outpass applications yet"));
        } else {
            for (Outpass outpass : myOutpasses) {
                outpassList.getChildren().add(createOutpassCard(outpass));
            }
        }

        scroll.setContent(outpassList);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(300);

        content.getChildren().addAll(title, form, listTitle, scroll);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    @FXML
    private void showFees() {
        VBox content = new VBox(20);
        content.getStyleClass().add("content-section");

        Label title = new Label("Fee Details & Mess Cut Information");
        title.getStyleClass().add("section-title");

        VBox feeCard = new VBox(15);
        feeCard.getStyleClass().add("info-box");
        feeCard.setPadding(new Insets(25));

        GridPane detailsGrid = new GridPane();
        detailsGrid.setVgap(15);
        detailsGrid.setHgap(20);

        // Recalculate fees to ensure they're up to date
        student.calculateFinalFee();

        addDetailRow(detailsGrid, 0, "Base Monthly Fee:", String.format("₹%.2f", student.getTotalFee()));
        addDetailRow(detailsGrid, 1, "Consecutive Absent Days:",
                String.valueOf(student.getConsecutiveAbsentDays()) + " days");
        addDetailRow(detailsGrid, 2, "Mess Cut Amount:", String.format("₹%.2f", student.getMessCutAmount()));
        addDetailRow(detailsGrid, 3, "Total Days Out:", String.valueOf(student.getDaysOut()) + " days");
        addDetailRow(detailsGrid, 4, "Attendance Count:",
                String.valueOf(student.getAttendanceCount()) + "/" + student.getTotalDays());

        Separator sep = new Separator();

        HBox finalFeeBox = new HBox(20);
        finalFeeBox.setAlignment(Pos.CENTER_LEFT);
        finalFeeBox.setStyle("-fx-background-color: #3498db; -fx-padding: 15px; -fx-background-radius: 5px;");

        Label finalLabel = new Label("Final Fee Payable:");
        finalLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label finalValue = new Label(String.format("₹%.2f", student.getFinalFee()));
        finalValue.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        finalFeeBox.getChildren().addAll(finalLabel, spacer, finalValue);

        // Mess Cut Information
        VBox messInfoBox = new VBox(10);
        messInfoBox.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15px; -fx-background-radius: 5px;");

        Label messTitle = new Label("Mess Cut Policy");
        messTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        Label mess1 = new Label("• Base monthly fee: ₹4100.00");
        Label mess2 = new Label("• Mess cut eligibility: 7+ consecutive absent days");
        Label mess3 = new Label("• Mess rate: ₹130 per day");
        Label mess4 = new Label("• Current status: " +
                (student.getConsecutiveAbsentDays() >= 7 ? "Eligible for mess cut"
                        : "Not eligible (need " + (7 - student.getConsecutiveAbsentDays())
                                + " more consecutive absent days)"));

        mess1.setStyle("-fx-text-fill: #7f8c8d;");
        mess2.setStyle("-fx-text-fill: #7f8c8d;");
        mess3.setStyle("-fx-text-fill: #7f8c8d;");
        mess4.setStyle("-fx-text-fill: " +
                (student.getConsecutiveAbsentDays() >= 7 ? "#27ae60;" : "#e74c3c;") +
                " -fx-font-weight: bold;");

        messInfoBox.getChildren().addAll(messTitle, mess1, mess2, mess3, mess4);

        // Fee Calculation Breakdown
        if (student.getConsecutiveAbsentDays() >= 7) {
            VBox breakdownBox = new VBox(10);
            breakdownBox.setStyle("-fx-background-color: #e8f5e8; -fx-padding: 15px; -fx-background-radius: 5px;");

            Label breakdownTitle = new Label("Mess Cut Calculation");
            breakdownTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #27ae60;");

            Label calc1 = new Label("Base Fee: ₹" + String.format("%.2f", student.getTotalFee()));
            Label calc2 = new Label("7 Days Mess Cut: ₹" + String.format("%.2f", 7 * 130.0));
            Label calc3 = new Label("Additional Days (" + Math.max(0, student.getConsecutiveAbsentDays() - 7) + "): ₹" +
                    String.format("%.2f", Math.max(0, student.getConsecutiveAbsentDays() - 7) * 130.0));
            Label calc4 = new Label("Total Mess Cut: ₹" + String.format("%.2f", student.getMessCutAmount()));

            calc1.setStyle("-fx-text-fill: #27ae60;");
            calc2.setStyle("-fx-text-fill: #27ae60;");
            calc3.setStyle("-fx-text-fill: #27ae60;");
            calc4.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");

            breakdownBox.getChildren().addAll(breakdownTitle, calc1, calc2, calc3, calc4);
            feeCard.getChildren().addAll(detailsGrid, sep, finalFeeBox, messInfoBox, breakdownBox);
        } else {
            feeCard.getChildren().addAll(detailsGrid, sep, finalFeeBox, messInfoBox);
        }

        content.getChildren().addAll(title, feeCard);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    private void addDetailRow(GridPane grid, int row, String label, String value) {
        Label labelNode = new Label(label);
        labelNode.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        Label valueNode = new Label(value);
        valueNode.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        grid.add(labelNode, 0, row);
        grid.add(valueNode, 1, row);
    }

    private VBox createOutpassCard(Outpass outpass) {
        VBox card = new VBox(10);
        card.getStyleClass().addAll("outpass-card", outpass.getStatus().toString().toLowerCase());
        card.setPadding(new Insets(15));

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        Label idLabel = new Label("ID: " + outpass.getOutpassId());
        idLabel.setStyle("-fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusLabel = new Label(outpass.getStatus().toString());
        statusLabel.getStyleClass().addAll("outpass-status", outpass.getStatus().toString().toLowerCase());

        header.getChildren().addAll(idLabel, spacer, statusLabel);

        Label datesLabel = new Label("From: " + outpass.getStartDate() + " To: " + outpass.getEndDate());
        Label daysLabel = new Label("Days: " + outpass.getDaysRequested());
        Label reasonLabel = new Label("Reason: " + outpass.getReason());

        card.getChildren().addAll(header, datesLabel, daysLabel, reasonLabel);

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
