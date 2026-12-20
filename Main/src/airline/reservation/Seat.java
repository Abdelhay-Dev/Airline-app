
package airline.reservation;
// Represents a single seat on a flight and manages its reservation state
public class Seat {
    private String seatNumber;
    private String seatClass;
    private boolean isBooked;

    // Constructor initializes seat number and class as available
    public Seat(String seatNumber, String seatClass) {
        if (seatNumber == null || seatNumber.isBlank()) {
            throw new IllegalArgumentException("Seat number cannot be empty.");
        }
        if (seatClass == null || seatClass.isBlank()) {
            throw new IllegalArgumentException("Seat class cannot be empty.");
        }
        this.seatNumber = seatNumber;
        this.seatClass = seatClass;
        this.isBooked = false;
    }

    // Getters
    public String getSeatNumber() {
        return seatNumber;
    }

    public String getSeatClass() {
        return seatClass;
    }

    public boolean isBooked() {
        return isBooked;
    }

    // Setters required by Flight.bookSeat() and Flight.cancelBooking()
    public void setBooked(boolean booked) {
        this.isBooked = booked;
    }

    public void setSeatClass(String seatClass) {
        if (seatClass == null || seatClass.isBlank()) {
            throw new IllegalArgumentException("Seat class cannot be empty.");
        }
        this.seatClass = seatClass;
    }

    // Direct reservation helper with state validation
    public void reserveSeat() {
        if (isBooked) {
            throw new IllegalStateException("Seat " + seatNumber + " is already booked.");
        }
        isBooked = true;
    }

    // Direct release helper with state validation
    public void releaseSeat() {
        if (!isBooked) {
            throw new IllegalStateException("Seat " + seatNumber + " is not currently booked.");
        }
        isBooked = false;
    }

    @Override
    public String toString() {
        return seatNumber + " (" + seatClass + ") - " + (isBooked ? "Booked" : "Available");
    }
}