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
        if (!trimmed.matches("^[\\p{L} ]{2,}$")) {
            throw new IllegalArgumentException("Full name must contain letters only (no numbers or symbols) and be at least 2 characters.");
        }
        this.name = trimmed;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        if (passportNumber == null || passportNumber.isBlank()) {
            throw new IllegalArgumentException("Passport number cannot be empty.");
        }
        String trimmed = passportNumber.trim().toUpperCase();
        if (!trimmed.matches("^[A-Z0-9]{6,9}$")) {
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
        if (!trimmed.matches("^\\+?[0-9]{10,15}$")) {
            throw new IllegalArgumentException("Phone number must contain 10 to 15 digits only (e.g., 01012345678).");
        }
        this.phone = trimmed;
    }

    @Override
    public String toString() {
        return name + " (" + passengerId + ")";
    }
}