package airline.reservation;
import java.time.LocalDateTime;

// Subclass representing local flights with added domestic tax
public class DomesticFlight extends Flight {
    private final double localTax;

    // Constructor passes shared attributes to Flight superclass and sets local tax
    public DomesticFlight(
            String flightNumber,
            String origin,
            String destination,
            String planeId,
            String planeModel,
            int capacity,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime,
            double basePrice,
            double localTax
    ) {
        super(flightNumber, origin, destination, planeId, planeModel, capacity, departureTime, arrivalTime, basePrice);
        if (localTax < 0) {
            throw new IllegalArgumentException("Local tax cannot be negative.");
        }
        this.localTax = localTax;
    }

    // Override calculatePrice to include local tax and Business class multiplier
    @Override
    public double calculatePrice(String seatClass) {
        double price = getBasePrice() + localTax;
        if (seatClass != null && seatClass.equalsIgnoreCase("Business")) {
            price *= 1.5; // 50% surcharge for Business class
        }
        return price;
    }

    public double getLocalTax() {
        return localTax;
    }
}