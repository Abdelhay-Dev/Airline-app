package airline.reservation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Central management class that controls flights, bookings, sorting, and revenue reports
public class Airline {
    private String airlineName;
    private List<Flight> flights;
    private List<Booking> bookings;

    public Airline(String airlineName) {
        if (airlineName == null || airlineName.isBlank()) {
            throw new IllegalArgumentException("Airline name cannot be empty.");
        }
        this.airlineName = airlineName;
        this.flights = new ArrayList<>();
        this.bookings = new ArrayList<>();
    }

    public void addFlight(Flight flight) {
        if (flight == null) throw new IllegalArgumentException("Cannot add a null flight.");
        for (Flight existingFlight : flights) {
            if (existingFlight.getFlightNumber().equalsIgnoreCase(flight.getFlightNumber())) {
                throw new IllegalArgumentException("Flight with number " + flight.getFlightNumber() + " already exists.");
            }
        }
        flights.add(flight);
    }

    public boolean removeFlight(String flightNumber) {
        Flight flight = findFlightByNumber(flightNumber);
        return flights.remove(flight);
    }

    public Flight findFlightByNumber(String flightNumber) {
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException("Flight number cannot be empty.");
        }
        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(flightNumber)) return flight;
        }
        throw new IllegalArgumentException("Flight " + flightNumber + " not found in " + airlineName + ".");
    }

    public List<Flight> searchFlights(String origin, String destination) {
        List<Flight> results = new ArrayList<>();
        for (Flight flight : flights) {
            if (flight.getOrigin().equalsIgnoreCase(origin) &&
                flight.getDestination().equalsIgnoreCase(destination)) {
                results.add(flight);
            }
        }
        results.sort(Comparator.comparing((Flight f) -> f.getAvailableCapacity() == 0));
        return results;
    }

    public void moveSoldOutFlightsToBottom() {
        flights.sort(Comparator.comparing((Flight f) -> f.getAvailableCapacity() == 0));
    }

    public void sortFlightsByDeparture() {
        flights.sort(Comparator
                .comparing((Flight f) -> f.getAvailableCapacity() == 0)
                .thenComparing(Comparator.naturalOrder()));
    }

    public void sortFlightsByPrice() {
        flights.sort(Comparator
                .comparing((Flight f) -> f.getAvailableCapacity() == 0)
                .thenComparingDouble(Flight::getBasePrice));
    }

    public void sortFlightsByPriceDescending() {
        flights.sort(Comparator
                .comparing((Flight f) -> f.getAvailableCapacity() == 0)
                .thenComparing((f1, f2) -> Double.compare(f2.getBasePrice(), f1.getBasePrice())));
    }

    public Booking createBooking(Passenger passenger, Flight flight, Seat seat) throws BookingException {
        if (flight == null || !flights.contains(flight)) {
            throw new BookingException("Selected flight does not belong to " + airlineName + ".");
        }
        Booking newBooking = new Booking(passenger, flight, seat);
        bookings.add(newBooking);
        moveSoldOutFlightsToBottom();
        FileManager.saveAll(this);
        return newBooking;
    }

    public Booking findBookingById(String bookingId) throws BookingException {
        for (Booking booking : bookings) {
            if (booking.getBookingId().equalsIgnoreCase(bookingId)) return booking;
        }
        throw new BookingException("Booking ID " + bookingId + " not found.");
    }

    public void cancelBooking(String bookingId) throws BookingException {
        Booking booking = findBookingById(bookingId);
        booking.cancelBooking();
        moveSoldOutFlightsToBottom();
        FileManager.saveAll(this);
    }

    public double calculateTotalRevenue() {
        double total = 0.0;
        for (Booking booking : bookings) {
            if (booking.getStatus() == BookingStatus.CONFIRMED) {
                total += booking.getTotalPrice();
            }
        }
        return total;
    }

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

    public String getAirlineName() { return airlineName; }
    public List<Flight> getFlights() { return flights; }
    public List<Booking> getBookings() { return bookings; }
}