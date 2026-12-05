package model;

public class Van extends Vehicle {
    public Van(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);
    }

    @Override
    public String getType() {
        return "Van";
    }

    @Override
    public double calculateRentalFee(int days) {
        return (getDailyRate() * days) + 2500.0; // Includes Rs. 2,500 commercial surcharge
    }
}