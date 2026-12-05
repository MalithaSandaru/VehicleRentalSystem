package model;

public abstract class Vehicle implements Billable {
    // 'protected' allows direct access in child classes (Car, Van, SUV, etc.) and within package
    protected String regNo;
    protected String brand;
    protected double dailyRate;
    private String status;

    // 1. Default Constructor (Syllabus requirement)
    public Vehicle() {
        this.regNo = "UNKNOWN";
        this.brand = "Unassigned";
        this.dailyRate = 0.0;
        this.status = "Available";
    }

    // 2. Parameterized Constructor (Overloaded constructor)
    public Vehicle(String regNo, String brand, double dailyRate) {
        this.regNo = regNo;
        this.brand = brand;
        this.dailyRate = dailyRate;
        this.status = "Available";
    }

    public abstract String getType();

    @Override
    public abstract double calculateRentalFee(int days);

    // 3. Method Overloading: same method name, different parameter list
    @Override
    public double calculateRentalFee(int days, double discountPercent) {
        double baseTotal = calculateRentalFee(days);
        double discountAmount = baseTotal * (discountPercent / 100.0);
        return baseTotal - discountAmount;
    }

    public String getRegNo() { return regNo; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return regNo + " - " + brand + " (" + getType() + ")";
    }
}