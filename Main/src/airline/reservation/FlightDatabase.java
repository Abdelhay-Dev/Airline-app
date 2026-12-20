
package airline.reservation;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Seed database containing pre-configured flights and edge cases for testing and GUI display
public class FlightDatabase {

    public static void populateDatabase(Airline airline) {
        // Case 1: Domestic Flight (Cairo -> Sharm El Sheikh) with mixed Economy & Business seats
        Flight f1 = new DomesticFlight(
                "MS101", "Cairo", "Sharm El Sheikh",
                "PL-A320", "Airbus A320", 4,
                LocalDateTime.of(2026, 12, 25, 14, 30),
                LocalDateTime.of(2026, 12, 25, 15, 30),
                120.0, 25.0
        );
        f1.setSeats(createSeats("1A:Business", "1B:Business", "10A:Economy", "10B:Economy"));

        // Case 2: Domestic Flight (Cairo -> Luxor) - Cheaper & Earlier for Generic Sort testing
        Flight f2 = new DomesticFlight(
                "MS205", "Cairo", "Luxor",
                "PL-E190", "Embraer E190", 3,
                LocalDateTime.of(2026, 12, 23, 8, 0),
                LocalDateTime.of(2026, 12, 23, 9, 10),
                90.0, 15.0
        );
        f2.setSeats(createSeats("1A:Business", "5A:Economy", "5B:Economy"));

        // Case 3: International Flight requiring Visa (Cairo -> New York)
        Flight f3 = new InternationalFlight(
                "MS990", "Cairo", "New York",
                "PL-B777", "Boeing 777-300ER", 4,
                LocalDateTime.of(2026, 12, 24, 9, 0),
                LocalDateTime.of(2026, 12, 24, 21, 0),
                850.0, 150.0, true
        );
        f3.setSeats(createSeats("1A:Business", "2A:Business", "20A:Economy", "20B:Economy"));

        // Case 4: International Flight NOT requiring Visa (Cairo -> Dubai)
        Flight f4 = new InternationalFlight(
                "MS912", "Cairo", "Dubai",
                "PL-A330", "Airbus A330", 4,
                LocalDateTime.of(2026, 12, 24, 16, 45),
                LocalDateTime.of(2026, 12, 24, 20, 15),
                320.0, 60.0, false
        );
        f4.setSeats(createSeats("1A:Business", "1B:Business", "14A:Economy", "14B:Economy"));

        // Case 5: Long-haul International Flight (Cairo -> Sao Paulo)
        Flight f5 = new InternationalFlight(
                "MS850", "Cairo", "Sao Paulo",
                "PL-B787", "Boeing 787 Dreamliner", 3,
                LocalDateTime.of(2026, 12, 26, 23, 15),
                LocalDateTime.of(2026, 12, 27, 13, 45),
                980.0, 180.0, true
        );
        f5.setSeats(createSeats("1A:Business", "15A:Economy", "15B:Economy"));

        // Case 6: Sold-Out Flight (Alexandria -> Hurghada) to demonstrate Exception Handling
        Flight f6 = new DomesticFlight(
                "MS300", "Alexandria", "Hurghada",
                "PL-A320B", "Airbus A320", 2,
                LocalDateTime.of(2026, 12, 25, 10, 0),
                LocalDateTime.of(2026, 12, 25, 11, 15),
                110.0, 20.0
        );
        f6.setSeats(createSeats("1A:Business", "8A:Economy"));

        airline.addFlight(f1);
        airline.addFlight(f2);
        airline.addFlight(f3);
        airline.addFlight(f4);
        airline.addFlight(f5);
        airline.addFlight(f6);

        // Pre-book all seats on f6 (Sold-Out Case) and 1 seat on f1 (Already-Booked Seat Case)
        try {
            Passenger dummy1 = new Passenger("P901", "Omar Khaled", "C11223344", "01000000001");
            Passenger dummy2 = new Passenger("P902", "Sara Mahmoud", "C55667788", "01000000002");
            Passenger dummy3 = new Passenger("P903", "Youssef Ali", "C99887766", "01000000003");

            airline.createBooking(dummy1, f6, f6.findSeat("1A"));
            airline.createBooking(dummy2, f6, f6.findSeat("8A"));
            airline.createBooking(dummy3, f1, f1.findSeat("1A")); // 1A on MS101 is pre-booked
        } catch (BookingException e) {
            System.err.println("Database seed warning: " + e.getMessage());
        }
    }

    // Helper method to generate Seat lists cleanly from "SeatNum:Class" strings
    private static List<Seat> createSeats(String... seatSpecs) {
        List<Seat> list = new ArrayList<>();
        for (String spec : seatSpecs) {
            String[] parts = spec.split(":");
            list.add(new Seat(parts[0], parts[1]));
        }
        return list;
    }
}