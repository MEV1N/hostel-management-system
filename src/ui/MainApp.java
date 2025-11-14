package ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import persistence.DataManager;

public class MainApp extends Application {

    private static DataManager dataManager;
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        dataManager = new DataManager();

        // Use only existing database data - no sample data initialization

        showLoginScreen();

        primaryStage.setTitle("Hostel Management System");
        primaryStage.setMinWidth(500);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void showLoginScreen() throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/Login.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(MainApp.class.getResource("/css/styles.css").toExternalForm());
        primaryStage.setScene(scene);
    }

    public static void showWardenDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/WardenDashboard.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(MainApp.class.getResource("/css/styles.css").toExternalForm());
        primaryStage.setScene(scene);
    }

    public static void showStudentDashboard(models.Student student) throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/StudentDashboard.fxml"));
        Parent root = loader.load();
        StudentDashboardController controller = loader.getController();
        controller.setStudent(student);
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(MainApp.class.getResource("/css/styles.css").toExternalForm());
        primaryStage.setScene(scene);
    }

    public static DataManager getDataManager() {
        return dataManager;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
