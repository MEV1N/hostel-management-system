package managers;

import models.*;
import persistence.DataManager;
import utils.FeeCalculator;
import java.time.LocalDate;
import java.util.*;

public class WardenManager {
    private DataManager dataManager;

    public WardenManager(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public boolean allocateRoom(String admissionNo, int roomNo) {
        Student student = dataManager.getStudent(admissionNo);
        Room room = dataManager.getRoom(roomNo);

        if (student == null || room == null) {
            System.out.println("Invalid student or room number.");
            return false;
        }

        if (!room.isAvailable()) {
            System.out.println("Room is full.");
            return false;
        }

        if (student.getRoomNo() != -1) {
            Room oldRoom = dataManager.getRoom(student.getRoomNo());
            if (oldRoom != null) {
                oldRoom.removeOccupant(admissionNo);
                dataManager.updateRoom(oldRoom);
            }
        }

        room.addOccupant(admissionNo);
        student.setRoomNo(roomNo);
        dataManager.updateRoom(room);
        dataManager.updateStudent(student);
        System.out.println("Room allocated successfully!");
        return true;
    }

    public void markAttendance(String admissionNo, boolean present) {
        Student student = dataManager.getStudent(admissionNo);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        Attendance attendance = new Attendance(admissionNo, LocalDate.now(), present);
        dataManager.addAttendance(attendance);

        if (present) {
            student.setAttendanceCount(student.getAttendanceCount() + 1);
        }
        student.setTotalDays(student.getTotalDays() + 1);
        dataManager.updateStudent(student);
        System.out.println("Attendance marked successfully!");
    }

    // New methods using composite key
    public void approveOutpass(String student, String startDate, String endDate) {
        Outpass outpass = dataManager.getOutpass(student, startDate, endDate);
        if (outpass == null) {
            System.out.println("Outpass not found.");
            return;
        }

        outpass.setStatus(Outpass.Status.APPROVED);
        dataManager.updateOutpass(outpass);

        Student studentObj = dataManager.getStudent(outpass.getAdmissionNo());
        if (studentObj != null) {
            studentObj.setDaysOut(studentObj.getDaysOut() + outpass.getDaysRequested());
            double finalFee = FeeCalculator.calculateFinalFee(studentObj.getDaysOut());
            studentObj.setFinalFee(finalFee);
            dataManager.updateStudent(studentObj);
        }

        System.out.println("Outpass approved successfully!");
    }

    public void rejectOutpass(String student, String startDate, String endDate) {
        Outpass outpass = dataManager.getOutpass(student, startDate, endDate);
        if (outpass == null) {
            System.out.println("Outpass not found.");
            return;
        }

        outpass.setStatus(Outpass.Status.REJECTED);
        dataManager.updateOutpass(outpass);
        System.out.println("Outpass rejected successfully!");
    }

    // Legacy methods for backward compatibility (console interface)
    public void approveOutpass(String outpassId) {
        System.out.println("Legacy outpass ID method not supported with current database structure.");
        System.out.println("Please use the JavaFX interface for outpass management.");
    }

    public void rejectOutpass(String outpassId) {
        System.out.println("Legacy outpass ID method not supported with current database structure.");
        System.out.println("Please use the JavaFX interface for outpass management.");
    }

    public void viewAllStudents() {
        List<Student> students = dataManager.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.println("\n========== ALL STUDENTS ==========");
        for (Student s : students) {
            System.out.println(s);
        }
        System.out.println("==================================\n");
    }

    public void viewStudentDetails(String admissionNo) {
        Student student = dataManager.getStudent(admissionNo);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("\n========== STUDENT DETAILS ==========");
        System.out.println(student);
        System.out.println("Attendance: " + student.getAttendanceCount() + "/" + student.getTotalDays());
        System.out.println("=====================================\n");
    }
}
