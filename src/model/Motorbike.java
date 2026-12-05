package model;

public class Motorbike extends Vehicle {
    public Motorbike(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);
    }

    @Override
    public String getType() {
        return "Motorbike";
    }

    @Override
    public double calculateRentalFee(int days) {
        return (getDailyRate() * days) + 500.0; // Includes Rs. 500 helmet & rider insurance
    }
}