package airline.reservation;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Handles loading/saving flights & bookings to text files and seeding default data if missing
public class FileManager {

    private static final String FLIGHTS_FILE = "flights.txt";
    private static final String BOOKINGS_FILE = "bookings.txt";

    // Single entry point to load existing files or seed defaults on first run
    public static void initializeData(Airline airline) {
        File flightsFile = new File(FLIGHTS_FILE);
        if (!flightsFile.exists()) {
            populateDefaultData(airline);
            saveAll(airline);
        } else {
            loadFlights(airline);
            loadBookings(airline);
        }
        airline.moveSoldOutFlightsToBottom();
    }

    // Save both flights and bookings at once
    public static void saveAll(Airline airline) {
        saveFlights(airline);
        saveBookings(airline);
    }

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

                StringBuilder seatsData = new StringBuilder();
                for (int i = 0; i < f.getSeats().size(); i++) {
                    Seat s = f.getSeats().get(i);
                    seatsData.append(s.getSeatNumber()).append(":")
                             .append(s.getSeatClass()).append(":")
                             .append(s.isBooked());
                    if (i < f.getSeats().size() - 1) seatsData.append(",");
                }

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

    // Load flights from flights.txt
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

    // Merged from FlightDatabase: seeds default flights & edge cases only on first run
    private static void populateDefaultData(Airline airline) {
        Flight f1 = new DomesticFlight(
                "MS101", "Cairo", "Sharm El Sheikh", "PL-A320", "Airbus A320", 4,
                LocalDateTime.of(2026, 12, 25, 14, 30), LocalDateTime.of(2026, 12, 25, 15, 30),
                120.0, 25.0
        );
        f1.setSeats(createSeats("1A:Business", "1B:Business", "10A:Economy", "10B:Economy"));

        Flight f2 = new DomesticFlight(
                "MS205", "Cairo", "Luxor", "PL-E190", "Embraer E190", 3,
                LocalDateTime.of(2026, 12, 23, 8, 0), LocalDateTime.of(2026, 12, 23, 9, 10),
                90.0, 15.0
        );
        f2.setSeats(createSeats("1A:Business", "5A:Economy", "5B:Economy"));

        Flight f3 = new InternationalFlight(
                "MS990", "Cairo", "New York", "PL-B777", "Boeing 777-300ER", 4,
                LocalDateTime.of(2026, 12, 24, 9, 0), LocalDateTime.of(2026, 12, 24, 21, 0),
                850.0, 150.0, true
        );
        f3.setSeats(createSeats("1A:Business", "2A:Business", "20A:Economy", "20B:Economy"));

        Flight f4 = new InternationalFlight(
                "MS912", "Cairo", "Dubai", "PL-A330", "Airbus A330", 4,
                LocalDateTime.of(2026, 12, 24, 16, 45), LocalDateTime.of(2026, 12, 24, 20, 15),
                320.0, 60.0, false
        );
        f4.setSeats(createSeats("1A:Business", "1B:Business", "14A:Economy", "14B:Economy"));

        Flight f5 = new InternationalFlight(
                "MS850", "Cairo", "Sao Paulo", "PL-B787", "Boeing 787 Dreamliner", 3,
                LocalDateTime.of(2026, 12, 26, 23, 15), LocalDateTime.of(2026, 12, 27, 13, 45),
                980.0, 180.0, true
        );
        f5.setSeats(createSeats("1A:Business", "15A:Economy", "15B:Economy"));

        Flight f6 = new DomesticFlight(
                "MS300", "Alexandria", "Hurghada", "PL-A320B", "Airbus A320", 2,
                LocalDateTime.of(2026, 12, 25, 10, 0), LocalDateTime.of(2026, 12, 25, 11, 15),
                110.0, 20.0
        );
        f6.setSeats(createSeats("1A:Business", "8A:Economy"));

        airline.addFlight(f1);
        airline.addFlight(f2);
        airline.addFlight(f3);
        airline.addFlight(f4);
        airline.addFlight(f5);
        airline.addFlight(f6);

        // Pre-book f6 (Sold-Out case) and 1 seat on f1 (with valid '+' international phone format)
        try {
            Passenger dummy1 = new Passenger("P-900001", "Omar Khaled", "C11223344", "+201000000001");
            Passenger dummy2 = new Passenger("P-900002", "Sara Mahmoud", "C55667788", "+201000000002");
            Passenger dummy3 = new Passenger("P-900003", "Youssef Ali", "C99887766", "+201000000003");

            airline.createBooking(dummy1, f6, f6.findSeat("1A"));
            airline.createBooking(dummy2, f6, f6.findSeat("8A"));
            airline.createBooking(dummy3, f1, f1.findSeat("1A"));
        } catch (BookingException e) {
            System.err.println("Database seed warning: " + e.getMessage());
        }
    }

    private static List<Seat> createSeats(String... seatSpecs) {
        List<Seat> list = new ArrayList<>();
        for (String spec : seatSpecs) {
            String[] parts = spec.split(":");
            list.add(new Seat(parts[0], parts[1]));
        }
        return list;
    }
}