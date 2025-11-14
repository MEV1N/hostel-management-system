package models;

import java.io.Serializable;
import java.time.LocalDate;

public class Outpass implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status {
        PENDING, APPROVED, REJECTED
    }

    private String outpassId;
    private String admissionNo;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private Status status;
    private int daysRequested;

    public Outpass(String outpassId, String admissionNo, LocalDate startDate, LocalDate endDate, String reason) {
        this.outpassId = outpassId;
        this.admissionNo = admissionNo;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.status = Status.PENDING;
        this.daysRequested = (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    public Outpass(String outpassId, String admissionNo, LocalDate startDate, LocalDate endDate, String reason,
            Status status) {
        this.outpassId = outpassId;
        this.admissionNo = admissionNo;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.status = status;
        this.daysRequested = (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    public String getOutpassId() {
        return outpassId;
    }

    public String getAdmissionNo() {
        return admissionNo;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getReason() {
        return reason;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public int getDaysRequested() {
        return daysRequested;
    }

    @Override
    public String toString() {
        return String.format("ID: %s | Student: %s | Days: %d | Status: %s | Reason: %s",
                outpassId, admissionNo, daysRequested, status, reason);
    }
}
