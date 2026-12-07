/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author fjhfy
 */
    
import java.time.LocalDateTime;

public class InternationalFlight extends Flight {

    private final double baggageFee;
    private final boolean visaCheckRequired;

    public InternationalFlight(String flightNumber, String origin, String destination,LocalDateTime departureTime, double basePrice,double baggageFee, boolean visaCheckRequired) {

        super(flightNumber, origin, destination, departureTime, basePrice);

        if (baggageFee < 0)
            throw new IllegalArgumentException("Baggage fee cannot be negative");

        this.baggageFee = baggageFee;
        this.visaCheckRequired = visaCheckRequired;
    }

    @Override
    public double calculatePrice() {
        return getBasePrice() + baggageFee;
    }

    public boolean requiresVisa() {
        return visaCheckRequired;
    }

    public double getBaggageFee() {
        return baggageFee;
    }
}


