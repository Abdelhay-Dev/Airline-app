package airline.reservation;

import java.time.LocalDateTime;

// Subclass representing international flights with baggage fees and visa check rules
public class InternationalFlight extends Flight {
    private final double baggageFee;
    private final boolean visaCheckRequired;

    // Constructor passes shared attributes to Flight superclass and sets international rules
    public InternationalFlight(
            String flightNumber,
            String origin,
            String destination,
            String planeId,
            String planeModel,
            int capacity,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime,
            double basePrice,
            double baggageFee,
            boolean visaCheckRequired
    ) {
        super(flightNumber, origin, destination, planeId, planeModel, capacity, departureTime, arrivalTime, basePrice);
        if (baggageFee < 0) {
            throw new IllegalArgumentException("Baggage fee cannot be negative.");
        }
        this.baggageFee = baggageFee;
        this.visaCheckRequired = visaCheckRequired;
    }

    // Override calculatePrice to include baggage fees and Business class multiplier
    @Override
    public double calculatePrice(String seatClass) {
        double price = getBasePrice() + baggageFee;
        if (seatClass != null && seatClass.equalsIgnoreCase("Business")) {
            price *= 1.5; // 50% surcharge for Business class
        }
        return price;
    }

    public boolean requiresVisa() {
        return visaCheckRequired;
    }

    public double getBaggageFee() {
        return baggageFee;
    }
}