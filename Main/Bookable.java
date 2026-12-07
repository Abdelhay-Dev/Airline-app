

// Interface for booking and canceling seats
public interface Bookable {

    // Book a seat in a class
    boolean bookSeat(String seatNumber, String seatClass);

    // Cancel a booked seat
    boolean cancelBooking(String seatNumber);
}