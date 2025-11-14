package managers;

import models.*;
import persistence.DataManager;
import utils.FeeCalculator;
import java.time.LocalDate;
import java.util.*;

public class StudentManager {
    private DataManager dataManager;
    
    public StudentManager(DataManager dataManager) {
        this.dataManager = dataManager;
    }
    
    public void viewRoomDetails(String admissionNo) {
        Student student = dataManager.getStudent(admissionNo);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        
        if (student.getRoomNo() == -1) {
            System.out.println("Room not allocated yet.");
            return;
        }
        
        Room room = dataManager.getRoom(student.getRoomNo());
        if (room != null) {
            System.out.println("\n========== YOUR ROOM DETAILS ==========");
            System.out.println(room);
            System.out.println("========================================\n");
        }
    }
    
    public void markOwnAttendance(String admissionNo, boolean present) {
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
    
    public void applyForOutpass(String admissionNo, LocalDate startDate, LocalDate endDate, String reason) {
        Student student = dataManager.getStudent(admissionNo);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        
        long daysRequested = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        
        if (daysRequested < FeeCalculator.getMessCutThreshold()) {
            System.out.println("Outpass must be for at least " + FeeCalculator.getMessCutThreshold() + " days for mess cut eligibility.");
        }
        
        String outpassId = "OP" + System.currentTimeMillis();
        Outpass outpass = new Outpass(outpassId, admissionNo, startDate, endDate, reason);
        dataManager.addOutpass(outpass);
        System.out.println("Outpass applied successfully! ID: " + outpassId);
    }
    
    public void viewFees(String admissionNo) {
        Student student = dataManager.getStudent(admissionNo);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        
        System.out.println("\n========== FEE DETAILS ==========");
        System.out.println("Base Mess Fee: Rs. " + FeeCalculator.getBaseFee());
        System.out.println("Days Out: " + student.getDaysOut());
        if (student.getDaysOut() >= FeeCalculator.getMessCutThreshold()) {
            double cut = student.getDaysOut() * FeeCalculator.getDailyCutAmount();
            System.out.println("Mess Cut (Rs. " + FeeCalculator.getDailyCutAmount() + " per day): Rs. " + cut);
        }
        System.out.println("Final Fee: Rs. " + student.getFinalFee());
        System.out.println("=================================\n");
    }
    
    public void viewOutpassStatus(String admissionNo) {
        List<Outpass> outpasses = dataManager.getStudentOutpasses(admissionNo);
        if (outpasses.isEmpty()) {
            System.out.println("No outpass applications found.");
            return;
        }
        
        System.out.println("\n========== YOUR OUTPASS APPLICATIONS ==========");
        for (Outpass o : outpasses) {
            System.out.println(o);
        }
        System.out.println("==============================================\n");
    }
}
