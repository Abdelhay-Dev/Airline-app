package airline.reservation;

/**
 * Custom Exception for handling booking-related runtime errors
 * such as null entities, already booked seats, or double cancellations.
 */
public class BookingException extends Exception {
    public BookingException(String message) {
        super(message);
    }
}