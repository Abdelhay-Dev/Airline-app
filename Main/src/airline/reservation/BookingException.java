package airline.reservation;

// Custom checked exception for handling booking and cancellation errors
public class BookingException extends Exception {
    public BookingException(String message) {
        super(message);
    }
}