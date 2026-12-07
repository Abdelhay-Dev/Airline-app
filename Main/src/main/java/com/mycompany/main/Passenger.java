/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author fjhfy
 */
public class Passenger {
    
    private String passengerId;
    private String name;
    private String passportNumber;
    private String phone;

    // Constructor
    public Passenger(String passengerId, String name,
                     String passportNumber, String phone) {

        setPassengerId(passengerId);
        setName(name);
        setPassportNumber(passportNumber);
        setPhone(phone);
    }

    // Getters and Setters

    public String getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(String passengerId) {
        if (passengerId == null || passengerId.isBlank())
            throw new IllegalArgumentException("Passenger id cannot be empty");

        this.passengerId = passengerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Passenger name cannot be empty");

        this.name = name;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        if (passportNumber == null || passportNumber.isBlank())
            throw new IllegalArgumentException("Passport number cannot be empty");

        this.passportNumber = passportNumber;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.isBlank())
            throw new IllegalArgumentException("Phone cannot be empty");

        this.phone = phone;
    }

    // toString
    @Override
    public String toString() {
        return name + " (" + passengerId + ")";
    }
}


