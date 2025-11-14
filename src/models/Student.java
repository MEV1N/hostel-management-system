package models;

import java.io.Serializable;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    // New database schema fields matching your table structure
    private String name; // Name VARCHAR(50)
    private int reg; // Reg INT(10) PRIMARY KEY
    private String gender; // Gender VARCHAR(10)
    private long mobile; // Mobile BIGINT
    private int year; // Year INT(10)
    private String dept; // Dept VARCHAR(20)
    private String hostel; // Hostel VARCHAR(10)
    private int room; // Room INT(10)
    private String guardian; // Guardian VARCHAR(50)
    private long number; // Number BIGINT (guardian number)
    private boolean present; // Present TINYINT(1)
    private String password; // Password VARCHAR(50)

    // Fee and attendance related fields
    private int daysOut; // Days student has been absent
    private double totalFee; // Base monthly fee (default 4100)
    private double finalFee; // Final fee after mess cuts
    private int attendanceCount; // Days present this month
    private int totalDays; // Total days in current month
    private double messCutAmount; // Amount deducted due to mess cuts
    private int consecutiveAbsentDays; // Track consecutive absent days

    // Default constructor
    public Student() {
        this.present = true; // Default to present
        this.room = 0; // Default room
        this.password = null; // Will be set to register number when reg is set

        // Initialize fee fields
        this.daysOut = 0;
        this.totalFee = 4100.0; // Default monthly fee
        this.finalFee = 4100.0; // Initially same as total fee
        this.attendanceCount = 0;
        this.totalDays = 30; // Default month days
        this.messCutAmount = 0.0;
        this.consecutiveAbsentDays = 0;
    }

    // Constructor for basic student creation
    public Student(int reg, String name) {
        this();
        this.reg = reg;
        this.name = name;
    }

    // Constructor for backward compatibility with old code
    public Student(String admissionNo, String name, String password) {
        this();
        try {
            this.reg = Integer.parseInt(admissionNo);
        } catch (NumberFormatException e) {
            this.reg = 0;
        }
        this.name = name;
    }

    // Getters and Setters for new schema
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getReg() {
        return reg;
    }

    public void setReg(int reg) {
        this.reg = reg;
        // Set default password to register number if password is not already set
        if (this.password == null || this.password.isEmpty()) {
            this.password = String.valueOf(reg);
        }
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public long getMobile() {
        return mobile;
    }

    public void setMobile(long mobile) {
        this.mobile = mobile;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getDept() {
        return dept;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    public String getHostel() {
        return hostel;
    }

    public void setHostel(String hostel) {
        this.hostel = hostel;
    }

    public int getRoom() {
        return room;
    }

    public void setRoom(int room) {
        this.room = room;
    }

    public String getGuardian() {
        return guardian;
    }

    public void setGuardian(String guardian) {
        this.guardian = guardian;
    }

    public long getNumber() {
        return number;
    }

    public void setNumber(long number) {
        this.number = number;
    }

    public boolean isPresent() {
        return present;
    }

    public void setPresent(boolean present) {
        this.present = present;
    }

    // Backward compatibility methods
    public String getAdmissionNo() {
        return String.valueOf(reg);
    }

    public void setAdmissionNo(String admissionNo) {
        try {
            this.reg = Integer.parseInt(admissionNo);
        } catch (NumberFormatException e) {
            this.reg = 0;
        }
    }

    public int getRoomNo() {
        return room;
    }

    public void setRoomNo(int room) {
        this.room = room;
    }

    public String getDepartment() {
        return dept;
    }

    public void setDepartment(String department) {
        this.dept = department;
    }

    public String getMobileNumber() {
        return String.valueOf(mobile);
    }

    public void setMobileNumber(String mobileNumber) {
        try {
            this.mobile = Integer.parseInt(mobileNumber.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            this.mobile = 0;
        }
    }

    public String getGuardianName() {
        return guardian;
    }

    public void setGuardianName(String guardianName) {
        this.guardian = guardianName;
    }

    public String getGuardianMobile() {
        return String.valueOf(number);
    }

    public void setGuardianMobile(String guardianMobile) {
        try {
            this.number = Integer.parseInt(guardianMobile.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            this.number = 0;
        }
    }

    // Status methods
    public String getStatus() {
        return present ? "In Hostel" : "Not in Hostel";
    }

    public void markAbsent() {
        this.present = false;
    }

    public void markPresent() {
        this.present = true;
    }

    // Password methods
    public String getPassword() {
        return password != null ? password : String.valueOf(reg);
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getDaysOut() {
        return daysOut;
    }

    public void setDaysOut(int daysOut) {
        this.daysOut = daysOut;
        calculateFinalFee(); // Recalculate fee when days out changes
    }

    public double getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(double totalFee) {
        this.totalFee = totalFee;
        calculateFinalFee(); // Recalculate final fee
    }

    public double getFinalFee() {
        return finalFee;
    }

    public void setFinalFee(double finalFee) {
        this.finalFee = finalFee;
    }

    public int getAttendanceCount() {
        return attendanceCount;
    }

    public void setAttendanceCount(int count) {
        this.attendanceCount = count;
    }

    public int getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(int days) {
        this.totalDays = days;
    }

    public double getMessCutAmount() {
        return messCutAmount;
    }

    public void setMessCutAmount(double messCutAmount) {
        this.messCutAmount = messCutAmount;
    }

    public int getConsecutiveAbsentDays() {
        return consecutiveAbsentDays;
    }

    public void setConsecutiveAbsentDays(int consecutiveAbsentDays) {
        this.consecutiveAbsentDays = consecutiveAbsentDays;
        calculateFinalFee(); // Recalculate fee when consecutive days change
    }

    /**
     * Calculate mess cut based on consecutive absent days
     * Rule: If absent for 7 or more consecutive days, eligible for mess cut
     * Mess fee per day: 130 Rs
     * First 7 days are cut, additional days are added back
     */
    public void calculateFinalFee() {
        double messFeePerDay = 130.0;
        double messCut = 0.0;

        if (consecutiveAbsentDays >= 7) {
            // Calculate mess cut for 7 days
            messCut = 7 * messFeePerDay;

            // Add back additional days beyond 7
            int additionalDays = consecutiveAbsentDays - 7;
            messCut += additionalDays * messFeePerDay;
        }

        this.messCutAmount = messCut;
        this.finalFee = this.totalFee - messCut;

        // Ensure final fee is not negative
        if (this.finalFee < 0) {
            this.finalFee = 0;
        }
    }

    /**
     * Mark student as absent and update consecutive absent days
     */
    public void markAbsentWithTracking() {
        this.present = false;
        this.consecutiveAbsentDays++;
        this.daysOut++;
        calculateFinalFee();
    }

    /**
     * Mark student as present and reset consecutive absent days
     */
    public void markPresentWithTracking() {
        this.present = true;
        this.consecutiveAbsentDays = 0; // Reset consecutive count when present
        this.attendanceCount++;
        calculateFinalFee();
    }

    @Override
    public String toString() {
        return "Student{" +
                "name='" + name + '\'' +
                ", reg=" + reg +
                ", gender='" + gender + '\'' +
                ", mobile=" + mobile +
                ", year=" + year +
                ", dept='" + dept + '\'' +
                ", hostel='" + hostel + '\'' +
                ", room=" + room +
                ", guardian='" + guardian + '\'' +
                ", number=" + number +
                ", present=" + present +
                '}';
    }
}
