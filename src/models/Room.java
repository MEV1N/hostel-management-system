package models;

import java.io.Serializable;

public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private int roomNo;
    private int capacity;
    private int occupancy;
    private String[] occupants;
    private String hostel; // MH1, MH2, LH1, LH2

    public Room(int roomNo, int capacity) {
        this.roomNo = roomNo;
        this.capacity = capacity;
        this.occupancy = 0;
        this.occupants = new String[capacity];
        this.hostel = "";
    }

    public Room(int roomNo, int capacity, int occupancy, String hostel) {
        this.roomNo = roomNo;
        this.capacity = capacity;
        this.occupancy = occupancy;
        this.occupants = new String[capacity];
        this.hostel = hostel;
    }

    public int getRoomNo() {
        return roomNo;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOccupancy() {
        return occupancy;
    }

    public String[] getOccupants() {
        return occupants;
    }

    public String getHostel() {
        return hostel;
    }

    public void setHostel(String hostel) {
        this.hostel = hostel;
    }

    public void setOccupancy(int occupancy) {
        this.occupancy = occupancy;
    }

    public boolean addOccupant(String admissionNo) {
        if (occupancy < capacity) {
            occupants[occupancy] = admissionNo;
            occupancy++;
            return true;
        }
        return false;
    }

    public boolean removeOccupant(String admissionNo) {
        for (int i = 0; i < occupancy; i++) {
            if (occupants[i].equals(admissionNo)) {
                occupants[i] = occupants[occupancy - 1];
                occupants[occupancy - 1] = null;
                occupancy--;
                return true;
            }
        }
        return false;
    }

    public boolean isAvailable() {
        return occupancy < capacity;
    }

    public String getOccupiedBy() {
        if (occupancy > 0) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < occupancy; i++) {
                if (i > 0)
                    sb.append(", ");
                sb.append(occupants[i]);
            }
            return sb.toString();
        }
        return "None";
    }

    @Override
    public String toString() {
        return String.format("Room %d | Capacity: %d | Occupancy: %d", roomNo, capacity, occupancy);
    }
}
