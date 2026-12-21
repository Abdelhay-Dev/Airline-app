package airline.reservation;

import java.util.UUID;

// Represents a passenger with strict input validation and auto-generated unique ID
public class Passenger {
    private String passengerId;
    private String name;
    private String passportNumber;
    private String phone;

    // Constructor for creating a NEW passenger (auto-generates a unique random ID)
    public Passenger(String name, String passportNumber, String phone) {
        this.passengerId = "P-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        setName(name);
        setPassportNumber(passportNumber);
        setPhone(phone);
    }

    // Constructor for loading an EXISTING passenger from file
    public Passenger(String passengerId, String name, String passportNumber, String phone) {
        setPassengerId(passengerId);
        setName(name);
        setPassportNumber(passportNumber);
        setPhone(phone);
    }

    public String getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(String passengerId) {
        if (passengerId == null || passengerId.isBlank()) {
            throw new IllegalArgumentException("Passenger ID cannot be empty.");
        }
        this.passengerId = passengerId.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Passenger name cannot be empty.");
        }
        String trimmed = name.trim();
        // Requires at least two names (letters only, minimum 2 letters each) separated by space(s)
        if (!trimmed.matches("^[\\p{L}]{2,}(\\s+[\\p{L}]{2,})+$")) {
            throw new IllegalArgumentException("Full name must contain at least two names (letters only, e.g., Mohammed Bakr).");
        }
        this.name = trimmed;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        // Optional for domestic flights: store "N/A" if left blank
        if (passportNumber == null || passportNumber.isBlank()) {
            this.passportNumber = "N/A";
            return;
        }
        String trimmed = passportNumber.trim().toUpperCase();
        if (!trimmed.equals("N/A") && !trimmed.matches("^[A-Z0-9]{6,9}$")) {
            throw new IllegalArgumentException("Passport number must be 6 to 9 letters/digits only (e.g., A12345678).");
        }
        this.passportNumber = trimmed;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        String trimmed = phone.trim();
        // Requires leading '+' for international country code followed by 10 to 15 digits
        if (!trimmed.matches("^\\+[0-9]{10,15}$")) {
            throw new IllegalArgumentException("Phone number must start with '+' followed by 10 to 15 digits (e.g., +201012345678).");
        }
        this.phone = trimmed;
    }

    @Override
    public String toString() {
        return name + " (" + passengerId + ")";
    }
}