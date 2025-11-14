import managers.*;
import models.*;
import persistence.DataManager;
import java.time.LocalDate;
import java.util.*;

public class HostelManagementApp {
    private static DataManager dataManager;
    private static WardenManager wardenManager;
    private static StudentManager studentManager;
    private static Scanner scanner;

    private static final String WARDEN_USERNAME = "warden";
    private static final String WARDEN_PASSWORD = "1234";

    public static void main(String[] args) {
        initializeApp();
        mainMenu();
    }

    private static void initializeApp() {
        dataManager = new DataManager();
        wardenManager = new WardenManager(dataManager);
        studentManager = new StudentManager(dataManager);
        scanner = new Scanner(System.in);
    }

    private static void mainMenu() {
        while (true) {
            System.out.println("\n========== HOSTEL MANAGEMENT SYSTEM ==========");
            System.out.println("1. Warden Login");
            System.out.println("2. Student Login");
            System.out.println("3. Exit");
            System.out.println("=============================================");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    wardenLogin();
                    break;
                case "2":
                    studentLogin();
                    break;
                case "3":
                    System.out.println("Thank you for using Hostel Management System. Goodbye!");
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void wardenLogin() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        if (username.equals(WARDEN_USERNAME) && password.equals(WARDEN_PASSWORD)) {
            System.out.println("Welcome, Warden!");
            wardenMenu();
        } else {
            System.out.println("Invalid credentials. Please try again.");
        }
    }

    private static void wardenMenu() {
        while (true) {
            System.out.println("\n========== WARDEN MENU ==========");
            System.out.println("1. Allocate Room");
            System.out.println("2. Mark Attendance");
            System.out.println("3. View Pending Outpass");
            System.out.println("4. Approve Outpass");
            System.out.println("5. Reject Outpass");
            System.out.println("6. View All Students");
            System.out.println("7. View Student Details");
            System.out.println("8. Logout");
            System.out.println("=================================");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    allocateRoomMenu();
                    break;
                case "2":
                    markAttendanceMenu();
                    break;
                case "3":
                    viewPendingOutpass();
                    break;
                case "4":
                    approveOutpassMenu();
                    break;
                case "5":
                    rejectOutpassMenu();
                    break;
                case "6":
                    wardenManager.viewAllStudents();
                    break;
                case "7":
                    viewStudentDetailsMenu();
                    break;
                case "8":
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void allocateRoomMenu() {
        System.out.print("Enter student admission number: ");
        String admissionNo = scanner.nextLine().trim();
        System.out.print("Enter room number: ");
        String roomNoStr = scanner.nextLine().trim();

        try {
            int roomNo = Integer.parseInt(roomNoStr);
            wardenManager.allocateRoom(admissionNo, roomNo);
        } catch (NumberFormatException e) {
            System.out.println("Invalid room number.");
        }
    }

    private static void markAttendanceMenu() {
        System.out.print("Enter student admission number: ");
        String admissionNo = scanner.nextLine().trim();
        System.out.print("Is student present? (yes/no): ");
        String presentStr = scanner.nextLine().trim().toLowerCase();

        boolean present = presentStr.equals("yes") || presentStr.equals("y");
        wardenManager.markAttendance(admissionNo, present);
    }

    private static void viewPendingOutpass() {
        List<Outpass> pendingOutpasses = dataManager.getPendingOutpasses();
        if (pendingOutpasses.isEmpty()) {
            System.out.println("No pending outpass applications.");
            return;
        }

        System.out.println("\n========== PENDING OUTPASS APPLICATIONS ==========");
        for (int i = 0; i < pendingOutpasses.size(); i++) {
            System.out.println((i + 1) + ". " + pendingOutpasses.get(i));
        }
        System.out.println("==================================================\n");
    }

    private static void approveOutpassMenu() {
        System.out.print("Enter outpass ID to approve: ");
        String outpassId = scanner.nextLine().trim();
        wardenManager.approveOutpass(outpassId);
    }

    private static void rejectOutpassMenu() {
        System.out.print("Enter outpass ID to reject: ");
        String outpassId = scanner.nextLine().trim();
        wardenManager.rejectOutpass(outpassId);
    }

    private static void viewStudentDetailsMenu() {
        System.out.print("Enter student admission number: ");
        String admissionNo = scanner.nextLine().trim();
        wardenManager.viewStudentDetails(admissionNo);
    }

    private static void studentLogin() {
        System.out.print("Enter admission number: ");
        String admissionNo = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        Student student = dataManager.getStudent(admissionNo);
        if (student != null && student.getPassword().equals(password)) {
            System.out.println("Welcome, " + student.getName() + "!");
            studentMenu(admissionNo);
        } else {
            System.out.println("Invalid credentials. Please try again.");
        }
    }

    private static void studentMenu(String admissionNo) {
        while (true) {
            System.out.println("\n========== STUDENT MENU ==========");
            System.out.println("1. View Room Details");
            System.out.println("2. Mark Attendance");
            System.out.println("3. Apply for Outpass");
            System.out.println("4. View Outpass Status");
            System.out.println("5. View Fees");
            System.out.println("6. Logout");
            System.out.println("==================================");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    studentManager.viewRoomDetails(admissionNo);
                    break;
                case "2":
                    markOwnAttendanceMenu(admissionNo);
                    break;
                case "3":
                    applyForOutpassMenu(admissionNo);
                    break;
                case "4":
                    studentManager.viewOutpassStatus(admissionNo);
                    break;
                case "5":
                    studentManager.viewFees(admissionNo);
                    break;
                case "6":
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void markOwnAttendanceMenu(String admissionNo) {
        System.out.print("Mark yourself present? (yes/no): ");
        String presentStr = scanner.nextLine().trim().toLowerCase();

        boolean present = presentStr.equals("yes") || presentStr.equals("y");
        studentManager.markOwnAttendance(admissionNo, present);
    }

    private static void applyForOutpassMenu(String admissionNo) {
        System.out.print("Enter start date (yyyy-MM-dd): ");
        String startDateStr = scanner.nextLine().trim();
        System.out.print("Enter end date (yyyy-MM-dd): ");
        String endDateStr = scanner.nextLine().trim();
        System.out.print("Enter reason: ");
        String reason = scanner.nextLine().trim();

        try {
            LocalDate startDate = LocalDate.parse(startDateStr);
            LocalDate endDate = LocalDate.parse(endDateStr);
            studentManager.applyForOutpass(admissionNo, startDate, endDate, reason);
        } catch (Exception e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd format.");
        }
    }
}
