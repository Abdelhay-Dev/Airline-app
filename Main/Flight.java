
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Base class for flights; handles seat booking and sorts by departure time
public abstract class Flight implements Bookable, Comparable<Flight> {

    // Basic flight and plane info
    private String flightNumber;
    private String origin;
    private String destination;
    private String planeId;
    private String planeModel;
    private int capacity;

    // Flight status, time, price, and seats
    protected int availableCapacity;
    protected LocalDateTime departureTime;
    protected LocalDateTime arrivalTime;
    protected double basePrice;
    protected List<Seat> seats;

    // Constructor: check inputs and set initial values
    public Flight(
            String flightNumber,
            String origin,
            String destination,
            String planeId,
            String planeModel,
            int capacity,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime,
            double basePrice
    ) {
        // Capacity must be positive
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        // Arrival cannot be before departure
        if (arrivalTime.isBefore(departureTime)) {
            throw new IllegalArgumentException("Arrival time cannot be before departure time.");
        }

        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.planeId = planeId;
        this.planeModel = planeModel;
        this.capacity = capacity;
        this.availableCapacity = capacity;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.basePrice = basePrice;
        this.seats = new ArrayList<>();
    }

    // Calculate price based on flight type and seat class
    public abstract double calculatePrice(String seatClass);

    // Book a seat if available
    @Override
    public boolean bookSeat(String seatNumber, String seatClass) {
        // No seats left
        if (availableCapacity <= 0) {
            throw new IllegalStateException("No available seats left on flight " + flightNumber);
        }

        // Find the seat and book it if free
        for (Seat seat : seats) {
            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber)) {
                if (seat.isBooked()) {
                    throw new IllegalStateException("Seat " + seatNumber + " is already booked.");
                }

                // Update seat and capacity
                seat.setBooked(true);
                seat.setSeatClass(seatClass);
                availableCapacity--;
                return true;
            }
        }

        // Seat number not found
        throw new IllegalArgumentException("Seat " + seatNumber + " not found on flight " + flightNumber);
    }

    // Cancel a seat booking
    @Override
    public boolean cancelBooking(String seatNumber) {
        // Find the seat and cancel if booked
        for (Seat seat : seats) {
            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber)) {
                if (!seat.isBooked()) {
                    throw new IllegalStateException("Seat " + seatNumber + " is not currently booked.");
                }

                // Free seat and increase available capacity
                seat.setBooked(false);
                if (availableCapacity < capacity) {
                    availableCapacity++;
                }
                return true;
            }
        }

        // Seat number not found
        throw new IllegalArgumentException("Seat " + seatNumber + " not found on flight " + flightNumber);
    }

    // Sort flights from earliest to latest departure
    @Override
    public int compareTo(Flight other) {
        return this.departureTime.compareTo(other.departureTime);
    }

    // Getters
    public String getFlightNumber() {
        return flightNumber;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public String getPlaneId() {
        return planeId;
    }

    public String getPlaneModel() {
        return planeModel;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAvailableCapacity() {
        return availableCapacity;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    // Set seats list (cannot be null)
    public void setSeats(List<Seat> seats) {
        this.seats = Objects.requireNonNull(seats, "Seats list cannot be null.");
    }

    // Short text summary of the flight
    @Override
    public String toString() {
        return flightNumber + " | " + planeModel + " (" + planeId + ") | "
                + origin + " -> " + destination
                + " | Dep: " + departureTime
                + " | Avail: " + availableCapacity + "/" + capacity;
    }
}