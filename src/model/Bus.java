package model;

public class Bus extends Vehicle {
    public Bus(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);
    }

    @Override
    public String getType() {
        return "Bus";
    }

    @Override
    public double calculateRentalFee(int days) {
        return (getDailyRate() * days) + 5000.0; // Includes Rs. 5,000 commercial passenger permit & insurance
    }
}