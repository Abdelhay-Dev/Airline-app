package airline.reservation;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Handles saving and loading flights and bookings to/from plain text files
public class FileManager {

    private static final String FLIGHTS_FILE = "flights.txt";
    private static final String BOOKINGS_FILE = "bookings.txt";

    // Save all flights and their seats to flights.txt
    public static void saveFlights(Airline airline) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FLIGHTS_FILE))) {
            for (Flight f : airline.getFlights()) {
                String type = (f instanceof InternationalFlight) ? "INTL" : "DOM";
                String extra1 = (f instanceof InternationalFlight)
                        ? String.valueOf(((InternationalFlight) f).getBaggageFee())
                        : String.valueOf(((DomesticFlight) f).getLocalTax());
                String extra2 = (f instanceof InternationalFlight)
                        ? String.valueOf(((InternationalFlight) f).requiresVisa())
                        : "false";

                // Format seats as: 1A:Business:true,1B:Business:false
                StringBuilder seatsData = new StringBuilder();
                for (int i = 0; i < f.getSeats().size(); i++) {
                    Seat s = f.getSeats().get(i);
                    seatsData.append(s.getSeatNumber()).append(":")
                             .append(s.getSeatClass()).append(":")
                             .append(s.isBooked());
                    if (i < f.getSeats().size() - 1) seatsData.append(",");
                }

                // Write flight line separated by '|'
                writer.println(String.join("|",
                        type,
                        f.getFlightNumber(),
                        f.getOrigin(),
                        f.getDestination(),
                        f.getPlaneId(),
                        f.getPlaneModel(),
                        String.valueOf(f.getCapacity()),
                        String.valueOf(f.getAvailableCapacity()),
                        f.getDepartureTime().toString(),
                        f.getArrivalTime().toString(),
                        String.valueOf(f.getBasePrice()),
                        extra1,
                        extra2,
                        seatsData.toString()
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving flights: " + e.getMessage());
        }
    }

    // Save all bookings to bookings.txt
    public static void saveBookings(Airline airline) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            for (Booking b : airline.getBookings()) {
                writer.println(String.join("|",
                        b.getBookingId(),
                        b.getPassenger().getPassengerId(),
                        b.getPassenger().getName(),
                        b.getPassenger().getPassportNumber(),
                        b.getPassenger().getPhone(),
                        b.getFlight().getFlightNumber(),
                        b.getSeat().getSeatNumber(),
                        String.valueOf(b.getTotalPrice()),
                        b.getStatus().name()
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving bookings: " + e.getMessage());
        }
    }

    // Save both flights and bookings at once
    public static void saveAll(Airline airline) {
        saveFlights(airline);
        saveBookings(airline);
    }

    // Load flights from flights.txt; returns false if file does not exist yet
    public static boolean loadFlights(Airline airline) {
        File file = new File(FLIGHTS_FILE);
        if (!file.exists()) return false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|");
                String type = parts[0];
                String flightNumber = parts[1];
                String origin = parts[2];
                String destination = parts[3];
                String planeId = parts[4];
                String planeModel = parts[5];
                int capacity = Integer.parseInt(parts[6]);
                LocalDateTime dep = LocalDateTime.parse(parts[8]);
                LocalDateTime arr = LocalDateTime.parse(parts[9]);
                double basePrice = Double.parseDouble(parts[10]);
                double extra1 = Double.parseDouble(parts[11]);
                boolean extra2 = Boolean.parseBoolean(parts[12]);

                Flight flight;
                if (type.equals("INTL")) {
                    flight = new InternationalFlight(flightNumber, origin, destination,
                            planeId, planeModel, capacity, dep, arr, basePrice, extra1, extra2);
                } else {
                    flight = new DomesticFlight(flightNumber, origin, destination,
                            planeId, planeModel, capacity, dep, arr, basePrice, extra1);
                }

                // Restore seats and their booked status
                List<Seat> seats = new ArrayList<>();
                if (parts.length > 13 && !parts[13].isBlank()) {
                    String[] seatTokens = parts[13].split(",");
                    for (String token : seatTokens) {
                        String[] sParts = token.split(":");
                        Seat seat = new Seat(sParts[0], sParts[1]);
                        seat.setBooked(Boolean.parseBoolean(sParts[2]));
                        seats.add(seat);
                    }
                }
                flight.setSeats(seats);
                airline.addFlight(flight);
            }
            return !airline.getFlights().isEmpty();
        } catch (Exception e) {
            System.err.println("Error loading flights: " + e.getMessage());
            return false;
        }
    }

    // Load bookings from bookings.txt and attach them to Airline
    public static void loadBookings(Airline airline) {
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|");
                String pId = parts[1];
                String pName = parts[2];
                String passport = parts[3];
                String phone = parts[4];
                String flightNum = parts[5];
                String seatNum = parts[6];
                BookingStatus status = BookingStatus.valueOf(parts[8]);

                Passenger p = new Passenger(pId, pName, passport, phone);
                Flight f = airline.findFlightByNumber(flightNum);
                Seat s = f.findSeat(seatNum);

                // Temporarily free seat so Booking constructor doesn't throw "already booked"
                boolean wasBooked = s.isBooked();
                s.setBooked(false);
                Booking b = new Booking(p, f, s);
                if (status == BookingStatus.CANCELLED) {
                    b.cancelBooking();
                } else {
                    s.setBooked(wasBooked);
                }
                airline.getBookings().add(b);
            }
        } catch (Exception e) {
            System.err.println("Error loading bookings: " + e.getMessage());
        }
    }
}