package model;

public class SUV extends Vehicle {
    public SUV(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);
    }

    @Override
    public String getType() {
        return "SUV";
    }

    @Override
    public double calculateRentalFee(int days) {
        return (getDailyRate() * days) + 3500.0; // Includes Rs. 3,500 full-coverage & off-road insurance
    }
}