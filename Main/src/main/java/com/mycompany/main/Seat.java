package com.mycompany.main;

public class Seat {
    private String seatNumber;
    private String seatClass;
    private boolean isBooked;
    public Seat(String seatNumber, String seatClass) {
        this.seatNumber = seatNumber;
        this.seatClass = seatClass;
        this.isBooked = false;
    }
    public String getSeatNumber() {
        return seatNumber;
    }
    public String getSeatClass() {
        return seatClass;
    }
    public boolean isBooked() {
        return isBooked;
    }
    public void reserveSeat() {
        if (!isBooked) {
            isBooked = true;
            System.out.println("Seat " + seatNumber + " has been reserved.");
        }
        else {
            System.out.println("Seat " + seatNumber + " is already booked.");
        }
    }
    public void releaseSeat() {
        if (isBooked) {
            isBooked = false;
            System.out.println("Seat " + seatNumber + " has been released.");
        }
        else {
            System.out.println("Seat " + seatNumber + " is not currently booked.");
        }
    }
}
