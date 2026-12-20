package airline.reservation;



// Interface defining the contract for booking and canceling flight seats
public interface Bookable {

    // Book a specific seat in a given cabin class
    boolean bookSeat(String seatNumber, String seatClass);

    // Cancel an existing seat reservation
    boolean cancelBooking(String seatNumber);
}