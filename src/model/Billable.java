package model;

// Covers Syllabus Topic: Interface & Method Overloading
public interface Billable {
    double calculateRentalFee(int days);
    double calculateRentalFee(int days, double discountPercent); // Overloaded method signature
}