package airline.reservation;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Booking {
    private final String bookingId;
    private Passenger passenger;
    private Flight flight;
    private Seat seat;
    private double totalPrice;
    private BookingStatus status;
    private final LocalDateTime bookingDate;

    /**
     * Constructor links Passenger, Flight, and Seat, validates inputs and visa rules,
     * reserves the seat via Flight, and calculates the final price via polymorphism.
     */
    public Booking(Passenger passenger, Flight flight, Seat seat) throws BookingException {
        if (passenger == null) {
            throw new BookingException("Booking failed: Passenger cannot be null.");
        }
        if (flight == null) {
            throw new BookingException("Booking failed: Flight cannot be null.");
        }
        if (seat == null) {
            throw new BookingException("Booking failed: Seat cannot be null.");
        }

        // Check passport requirement if the flight is an InternationalFlight requiring visa
        if (flight instanceof InternationalFlight) {
            InternationalFlight intlFlight = (InternationalFlight) flight;
            if (intlFlight.requiresVisa() && (passenger.getPassportNumber() == null || passenger.getPassportNumber().trim().isEmpty())) {
                throw new BookingException("Booking failed: Valid passport number is required for international flight " + flight.getFlightNumber());
            }
        }

        this.bookingId = "BK-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        this.passenger = passenger;
        this.flight = flight;
        this.seat = seat;
        this.bookingDate = LocalDateTime.now();
        this.status = BookingStatus.PENDING;

        // Calculate price using Polymorphism (calls DomesticFlight or InternationalFlight override)
        this.totalPrice = calculateTotalPrice();

        // Confirm and reserve the seat via Flight's Bookable implementation
        confirmBooking();
    }

    /**
     * Calls Flight's polymorphic calculatePrice(String seatClass) method.
     */
    public double calculateTotalPrice() {
        return flight.calculatePrice(seat.getSeatClass());
    }

    /**
     * Delegates seat reservation to Flight.bookSeat(seatNumber, seatClass)
     * and wraps runtime exceptions into a clean BookingException.
     */
    public void confirmBooking() throws BookingException {
        if (this.status == BookingStatus.CONFIRMED) {
            throw new BookingException("Booking " + bookingId + " is already confirmed.");
        }

        try {
            boolean booked = flight.bookSeat(seat.getSeatNumber(), seat.getSeatClass());
            if (!booked) {
                throw new BookingException("Failed to book seat " + seat.getSeatNumber());
            }
            this.status = BookingStatus.CONFIRMED;
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new BookingException("Booking Error: " + e.getMessage());
        }
    }

    /**
     * Delegates seat release to Flight.cancelBooking(seatNumber)
     * and wraps runtime exceptions into a clean BookingException.
     */
    public void cancelBooking() throws BookingException {
        if (this.status == BookingStatus.CANCELLED) {
            throw new BookingException("Booking " + bookingId + " is already cancelled.");
        }

        try {
            boolean cancelled = flight.cancelBooking(seat.getSeatNumber());
            if (!cancelled) {
                throw new BookingException("Failed to cancel seat " + seat.getSeatNumber());
            }
            this.status = BookingStatus.CANCELLED;
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new BookingException("Cancellation Error: " + e.getMessage());
        }
    }

    /**
     * Generates a formatted ticket summary for console or JavaFX UI display.
     */
    public String getBookingSummary() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format(
            "=========================================\n" +
            "           TICKET SUMMARY (%s)           \n" +
            "=========================================\n" +
            "Booking ID   : %s\n" +
            "Booking Date : %s\n" +
            "Passenger    : %s (Passport: %s)\n" +
            "Flight       : %s - %s (%s -> %s)\n" +
            "Departure    : %s\n" +
            "Arrival      : %s\n" +
            "Seat         : %s [%s]\n" +
            "Total Price  : $%.2f\n" +
            "=========================================",
            status,
            bookingId,
            bookingDate.format(formatter),
            passenger.getName(), passenger.getPassportNumber(),
            flight.getFlightNumber(), flight.getPlaneModel(),
            flight.getOrigin(), flight.getDestination(),
            flight.getDepartureTime().format(formatter),
            flight.getArrivalTime().format(formatter),
            seat.getSeatNumber(), seat.getSeatClass(),
            totalPrice
        );
    }

    // Getters (Encapsulation)
    public String getBookingId() {
        return bookingId;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Flight getFlight() {
        return flight;
    }

    public Seat getSeat() {
        return seat;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    @Override
    public String toString() {
        return String.format("Booking[%s | %s | Flight: %s | Seat: %s | $%.2f | %s]",
                bookingId, passenger.getName(), flight.getFlightNumber(),
                seat.getSeatNumber(), totalPrice, status);
    }
}