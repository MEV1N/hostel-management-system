package models;

public class RoomAllocation {
    private int roomNo;
    private String student1;
    private String student2;
    private String student3;
    private String situation; // "Full" or "Vacant"

    public RoomAllocation(int roomNo, String student1, String student2, String student3, String situation) {
        this.roomNo = roomNo;
        this.student1 = student1;
        this.student2 = student2;
        this.student3 = student3;
        this.situation = situation;
    }

    public int getRoomNo() {
        return roomNo;
    }

    public String getStudent1() {
        return student1;
    }

    public String getStudent2() {
        return student2;
    }

    public String getStudent3() {
        return student3;
    }

    public String getSituation() {
        return situation;
    }

    public void setStudent1(String student1) {
        this.student1 = student1;
    }

    public void setStudent2(String student2) {
        this.student2 = student2;
    }

    public void setStudent3(String student3) {
        this.student3 = student3;
    }

    public void setSituation(String situation) {
        this.situation = situation;
    }
}
