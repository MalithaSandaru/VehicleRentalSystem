package model;

public class ThreeWheeler extends Vehicle {
    public ThreeWheeler(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);
    }

    @Override
    public String getType() {
        return "ThreeWheeler";
    }

    @Override
    public double calculateRentalFee(int days) {
        return (getDailyRate() * days) + 750.0; // Includes Rs. 750 commercial three-wheeler insurance
    }
}