package models;

import java.io.Serializable;
import java.time.LocalDate;

public class Attendance implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String admissionNo;
    private LocalDate date;
    private boolean present;
    
    public Attendance(String admissionNo, LocalDate date, boolean present) {
        this.admissionNo = admissionNo;
        this.date = date;
        this.present = present;
    }
    
    public String getAdmissionNo() { return admissionNo; }
    public LocalDate getDate() { return date; }
    public boolean isPresent() { return present; }
    
    @Override
    public String toString() {
        return String.format("Student: %s | Date: %s | Present: %s", admissionNo, date, present ? "Yes" : "No");
    }
}
