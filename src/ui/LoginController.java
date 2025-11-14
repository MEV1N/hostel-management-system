package ui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import models.Student;
import persistence.DataManager;

public class LoginController {

    @FXML
    private TextField wardenUsername;
    @FXML
    private PasswordField wardenPassword;
    @FXML
    private TextField studentAdmission;
    @FXML
    private PasswordField studentPassword;
    @FXML
    private Label errorLabel;

    private static final String WARDEN_USERNAME = "warden";
    private static final String WARDEN_PASSWORD = "1234";

    @FXML
    private void handleWardenLogin() {
        String username = wardenUsername.getText().trim();
        String password = wardenPassword.getText().trim();

        if (username.equals(WARDEN_USERNAME) && password.equals(WARDEN_PASSWORD)) {
            try {
                MainApp.showWardenDashboard();
            } catch (Exception e) {
                showError("Error loading warden dashboard: " + e.getMessage());
            }
        } else {
            showError("Invalid credentials. Please try again.");
        }
    }

    @FXML
    private void handleStudentLogin() {
        String admissionNo = studentAdmission.getText().trim();
        String password = studentPassword.getText().trim();

        DataManager dataManager = MainApp.getDataManager();
        Student student = dataManager.getStudent(admissionNo);

        if (student != null && student.getPassword().equals(password)) {
            try {
                MainApp.showStudentDashboard(student);
            } catch (Exception e) {
                showError("Error loading student dashboard: " + e.getMessage());
            }
        } else {
            showError("Invalid credentials. Please try again.");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
