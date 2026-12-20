

package airline.reservation;


import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Central management class that controls flights, bookings, sorting, and revenue reports
public class Airline {
    private String airlineName;
    private List<Flight> flights;
    private List<Booking> bookings;

    // Constructor initializes airline name and empty lists
    public Airline(String airlineName) {
        if (airlineName == null || airlineName.isBlank()) {
            throw new IllegalArgumentException("Airline name cannot be empty.");
        }
        this.airlineName = airlineName;
        this.flights = new ArrayList<>();
        this.bookings = new ArrayList<>();
    }

    // Add a new flight and prevent duplicate flight numbers
    public void addFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Cannot add a null flight.");
        }
        for (Flight existingFlight : flights) {
            if (existingFlight.getFlightNumber().equalsIgnoreCase(flight.getFlightNumber())) {
                throw new IllegalArgumentException("Flight with number " + flight.getFlightNumber() + " already exists.");
            }
        }
        flights.add(flight);
    }

    // Remove a flight by flight number
    public boolean removeFlight(String flightNumber) {
        Flight flight = findFlightByNumber(flightNumber);
        return flights.remove(flight);
    }

    // Search for a flight by flight number; throws exception if not found
    public Flight findFlightByNumber(String flightNumber) {
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException("Flight number cannot be empty.");
        }
        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                return flight;
            }
        }
        throw new IllegalArgumentException("Flight " + flightNumber + " not found in " + airlineName + ".");
    }

    // Search flights by origin and destination
    public List<Flight> searchFlights(String origin, String destination) {
        List<Flight> results = new ArrayList<>();
        for (Flight flight : flights) {
            if (flight.getOrigin().equalsIgnoreCase(origin) &&
                flight.getDestination().equalsIgnoreCase(destination)) {
                results.add(flight);
            }
        }
        return results;
    }

    // Generic Sort (Natural Ordering via Comparable<Flight> -> sorts by departureTime)
    public void sortFlightsByDeparture() {
        Collections.sort(flights);
    }

    // Generic Sort (Custom Ordering via Comparator -> sort by base price ascending)
    public void sortFlightsByPrice() {
        Collections.sort(flights, Comparator.comparingDouble(Flight::getBasePrice));
    }

    // Generic Sort (Custom Ordering via Comparator -> sort by base price descending)
    public void sortFlightsByPriceDescending() {
        flights.sort((f1, f2) -> Double.compare(f2.getBasePrice(), f1.getBasePrice()));
    }

    // Create a booking, link objects via Booking constructor, and store it
    public Booking createBooking(Passenger passenger, Flight flight, Seat seat) throws BookingException {
        if (flight == null || !flights.contains(flight)) {
            throw new BookingException("Selected flight does not belong to " + airlineName + ".");
        }
        Booking newBooking = new Booking(passenger, flight, seat);
        bookings.add(newBooking);
        FileManager.saveAll(this);
        return newBooking;
    }

    // Find a booking by its ID
    public Booking findBookingById(String bookingId) throws BookingException {
        for (Booking booking : bookings) {
            if (booking.getBookingId().equalsIgnoreCase(bookingId)) {
                return booking;
            }
        }
        throw new BookingException("Booking ID " + bookingId + " not found.");
    }

    // Cancel an existing booking by its ID
    public void cancelBooking(String bookingId) throws BookingException {
        Booking booking = findBookingById(bookingId);
        booking.cancelBooking();
        FileManager.saveAll(this);
    }

    // Calculate total revenue from all CONFIRMED bookings
    public double calculateTotalRevenue() {
        double total = 0.0;
        for (Booking booking : bookings) {
            if (booking.getStatus() == BookingStatus.CONFIRMED) {
                total += booking.getTotalPrice();
            }
        }
        return total;
    }

    // Generate a formatted revenue and status report
    public String generateRevenueReport() {
        long confirmedCount = bookings.stream().filter(b -> b.getStatus() == BookingStatus.CONFIRMED).count();
        long cancelledCount = bookings.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED).count();

        return String.format(
            "=== %s Financial & Operations Report ===\n" +
            "Total Scheduled Flights : %d\n" +
            "Confirmed Bookings      : %d\n" +
            "Cancelled Bookings      : %d\n" +
            "Total Confirmed Revenue : $%.2f\n" +
            "==========================================",
            airlineName, flights.size(), confirmedCount, cancelledCount, calculateTotalRevenue()
        );
    }

    // Getters
    public String getAirlineName() {
        return airlineName;
    }

    public List<Flight> getFlights() {
        return flights;
    }

    public List<Booking> getBookings() {
        return bookings;
    }
}
