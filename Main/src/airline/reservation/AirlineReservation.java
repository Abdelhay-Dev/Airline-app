
package airline.reservation;
import java.util.List;
import java.util.Scanner;

// Interactive Main driver connected to FlightDatabase for console testing
public class AirlineReservation {

    private static final Scanner scanner = new Scanner(System.in);
    private static Airline airline;

    public static void main1(String[] args) {
        // Initialize Airline and populate all test cases from FlightDatabase
        airline = new Airline("EgyptAir");
        FlightDatabase.populateDatabase(airline);

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        displayAllFlights();
                        break;
                    case "2":
                        sortFlightsMenu();
                        break;
                    case "3":
                        searchFlightsMenu();
                        break;
                    case "4":
                        createBookingMenu();
                        break;
                    case "5":
                        cancelBookingMenu();
                        break;
                    case "6":
                        displayAllBookings();
                        break;
                    case "7":
                        System.out.println("\n" + airline.generateRevenueReport());
                        break;
                    case "0":
                        running = false;
                        System.out.println("Exiting Airline Reservation System. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose a number from the menu.");
                }
            } catch (BookingException | IllegalArgumentException | IllegalStateException e) {
                // Catch and display clear error messages without crashing the application
                System.out.println("\n[ERROR] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\n[UNEXPECTED ERROR] " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n=========================================");
        System.out.println("   " + airline.getAirlineName().toUpperCase() + " RESERVATION SYSTEM   ");
        System.out.println("=========================================");
        System.out.println("1. View All Flights & Seats");
        System.out.println("2. Sort Flights (Generic Sort)");
        System.out.println("3. Search Flights by Route");
        System.out.println("4. Book a Ticket");
        System.out.println("5. Cancel a Booking");
        System.out.println("6. View All Bookings");
        System.out.println("7. Generate Revenue Report");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void displayAllFlights() {
        System.out.println("\n--- Scheduled Flights ---");
        List<Flight> flights = airline.getFlights();
        if (flights.isEmpty()) {
            System.out.println("No flights available.");
            return;
        }
        for (Flight f : flights) {
            System.out.println("[" + f.getFlightType() + "] " + f + " | Base Price: $" + f.getBasePrice());
            System.out.print("   Seats: ");
            for (Seat s : f.getSeats()) {
                System.out.print("[" + s + "] ");
            }
            System.out.println();
        }
    }

    private static void sortFlightsMenu() {
        System.out.println("\nSort Flights By:");
        System.out.println("1. Departure Time (Comparable - Natural Order)");
        System.out.println("2. Base Price (Comparator - Lowest to Highest)");
        System.out.println("3. Base Price (Comparator - Highest to Lowest)");
        System.out.print("Choose sorting method: ");
        String sortChoice = scanner.nextLine().trim();

        if (sortChoice.equals("1")) {
            airline.sortFlightsByDeparture();
            System.out.println("Flights sorted by departure time!");
            displayAllFlights();
        } else if (sortChoice.equals("2")) {
            airline.sortFlightsByPrice();
            System.out.println("Flights sorted by base price (ascending)!");
            displayAllFlights();
        } else if (sortChoice.equals("3")) {
            airline.sortFlightsByPriceDescending();
            System.out.println("Flights sorted by base price (descending)!");
            displayAllFlights();
        } else {
            System.out.println("Invalid sorting choice.");
        }
    }

    private static void searchFlightsMenu() {
        System.out.print("\nEnter Origin (e.g., Cairo): ");
        String origin = scanner.nextLine().trim();
        System.out.print("Enter Destination (e.g., New York): ");
        String destination = scanner.nextLine().trim();

        List<Flight> results = airline.searchFlights(origin, destination);
        if (results.isEmpty()) {
            System.out.println("No flights found from " + origin + " to " + destination + ".");
        } else {
            System.out.println("\n--- Matching Flights ---");
            for (Flight f : results) {
                System.out.println(f);
            }
        }
    }

    private static void createBookingMenu() throws BookingException {
        displayAllFlights();
        System.out.print("\nEnter Flight Number to book (e.g., MS101): ");
        String flightNum = scanner.nextLine().trim();
        Flight selectedFlight = airline.findFlightByNumber(flightNum);

        System.out.print("Enter Seat Number (e.g., 1A or 10A): ");
        String seatNum = scanner.nextLine().trim();
        Seat selectedSeat = selectedFlight.findSeat(seatNum);

        System.out.print("Enter Passenger ID (e.g., P001): ");
        String pId = scanner.nextLine().trim();
        System.out.print("Enter Passenger Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Passport Number: ");
        String passport = scanner.nextLine().trim();
        System.out.print("Enter Phone Number: ");
        String phone = scanner.nextLine().trim();

        Passenger passenger = new Passenger(pId, name, passport, phone);
        Booking booking = airline.createBooking(passenger, selectedFlight, selectedSeat);

        System.out.println("\nBooking Confirmed Successfully!");
        System.out.println(booking.getBookingSummary());
    }

    private static void cancelBookingMenu() throws BookingException {
        System.out.print("\nEnter Booking ID to cancel (e.g., BK-XXXXXX): ");
        String bookingId = scanner.nextLine().trim();
        airline.cancelBooking(bookingId);
        System.out.println("Booking " + bookingId + " has been cancelled and the seat is now available.");
    }

    private static void displayAllBookings() {
        System.out.println("\n--- All Bookings ---");
        List<Booking> bookings = airline.getBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings recorded yet.");
            return;
        }
        for (Booking b : bookings) {
            System.out.println(b);
        }
    }
}