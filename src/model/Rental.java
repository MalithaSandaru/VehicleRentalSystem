package model;

public class Rental {
    private String rentalId;
    private Customer customer;
    private Vehicle vehicle;
    private int days;
    private double totalFee;
    private String status;

    // Constructor for creating a NEW rental
    public Rental(String rentalId, Customer customer, Vehicle vehicle, int days) {
        this.rentalId = rentalId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.days = days;
        this.totalFee = vehicle.calculateRentalFee(days);
        this.status = "Active";
        this.vehicle.setStatus("Rented");
    }

    // Overloaded constructor for loading EXISTING rentals from SQLite
    public Rental(String rentalId, Customer customer, Vehicle vehicle, int days, double totalFee, String status) {
        this.rentalId = rentalId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.days = days;
        this.totalFee = totalFee;
        this.status = status;
    }

    public void returnVehicle() {
        this.status = "Returned";
        this.vehicle.setStatus("Available");
    }

    public String getRentalId() { return rentalId; }
    public Customer getCustomer() { return customer; }
    public Vehicle getVehicle() { return vehicle; }
    public int getDays() { return days; }
    public double getTotalFee() { return totalFee; }
    public String getStatus() { return status; }
}