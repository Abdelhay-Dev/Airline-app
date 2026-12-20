
package airline.reservation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Abstract base class for flights; handles seat booking and sorts by departure time
public abstract class Flight implements Bookable, Comparable<Flight> {

    // Basic flight and aircraft details
    private String flightNumber;
    private String origin;
    private String destination;
    private String planeId;
    private String planeModel;
    private int capacity;

    // Flight schedule, pricing, and seat inventory
    protected int availableCapacity;
    protected LocalDateTime departureTime;
    protected LocalDateTime arrivalTime;
    protected double basePrice;
    protected List<Seat> seats;

    // Constructor validates parameters and initializes flight attributes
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
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException("Flight number cannot be empty.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price cannot be negative.");
        }
        if (departureTime == null || arrivalTime == null) {
            throw new IllegalArgumentException("Departure and arrival times cannot be null.");
        }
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

    // Polymorphic method to calculate ticket price based on flight type and seat class
    public abstract double calculatePrice(String seatClass);
    
    // Book a seat if available and update flight capacity
    @Override
    public boolean bookSeat(String seatNumber, String seatClass) {
        if (availableCapacity <= 0) {
            throw new IllegalStateException("No available seats left on flight " + flightNumber);
        }

        for (Seat seat : seats) {
            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber)) {
                if (seat.isBooked()) {
                    throw new IllegalStateException("Seat " + seatNumber + " is already booked.");
                }

                seat.setBooked(true);
                seat.setSeatClass(seatClass);
                availableCapacity--;
                return true;
            }
        }

        throw new IllegalArgumentException("Seat " + seatNumber + " not found on flight " + flightNumber);
    }

    // Cancel a booked seat and restore available capacity
    @Override
    public boolean cancelBooking(String seatNumber) {
        for (Seat seat : seats) {
            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber)) {
                if (!seat.isBooked()) {
                    throw new IllegalStateException("Seat " + seatNumber + " is not currently booked.");
                }

                seat.setBooked(false);
                if (availableCapacity < capacity) {
                    availableCapacity++;
                }
                return true;
            }
        }

        throw new IllegalArgumentException("Seat " + seatNumber + " not found on flight " + flightNumber);
    }

    // Helper method to find a specific seat object by its seat number
    public Seat findSeat(String seatNumber) {
        for (Seat seat : seats) {
            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber)) {
                return seat;
            }
        }
        throw new IllegalArgumentException("Seat " + seatNumber + " not found on flight " + flightNumber);
    }

    // Generic sorting implementation: sorts flights chronologically by departure time
    @Override
    public int compareTo(Flight other) {
        return this.departureTime.compareTo(other.departureTime);
    }

    // Helper methods for JavaFX TableView display
    public String getFlightType() {
        return (this instanceof InternationalFlight) ? "International" : "Domestic";
    }

    public String getSeatAvailabilityText() {
        return availableCapacity + " / " + capacity;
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

    @Override
    public String toString() {
        return flightNumber + " | " + planeModel + " (" + planeId + ") | "
                + origin + " -> " + destination
                + " | Dep: " + departureTime
                + " | Avail: " + availableCapacity + "/" + capacity;
    }
}