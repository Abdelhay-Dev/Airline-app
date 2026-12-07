/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author fjhfy
 */
import java.time.LocalDateTime;
public class DomesticFlight extends Flight {
        private final double localTax;
public DomesticFlight(String flightNumber, String origin, String destination,LocalDateTime departureTime, double basePrice, double localTax) {
        super(flightNumber, origin, destination, departureTime, basePrice);
 if (localTax < 0)
    throw new IllegalArgumentException("Local tax cannot be negative");
    this.localTax = localTax;
    }
 @Override
    public double calculatePrice() {
        return getBasePrice() + localTax;
    }

    public double getLocalTax() {
        return localTax;
    }
}

