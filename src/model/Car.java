package model;

public class Car extends Vehicle {
    public Car(String regNo, String brand, double dailyRate) {
        super(regNo, brand, dailyRate);
    }

    @Override
    public String getType() {
        return "Car";
    }

    @Override
    public double calculateRentalFee(int days) {
        return (getDailyRate() * days) + 1000.0; // Includes Rs. 1,000 standard insurance
    }
}