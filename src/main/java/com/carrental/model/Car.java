package com.carrental.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents a rental vehicle in the Car Rental Management System.
 */
@Entity
@Table(name = "cars")
public class Car {

    @Id
    @Column(name = "car_id", nullable = false, length = 64)
    private String carId;

    @Column(nullable = false, length = 100)
    private String brand;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(name = "registration_number", nullable = false, length = 50)
    private String registrationNumber;

    @Column(name = "daily_rate", nullable = false, precision = 12, scale = 2)
    private BigDecimal dailyRate;

    @Column(name = "security_deposit", nullable = false, precision = 12, scale = 2)
    private BigDecimal securityDeposit;

    @Column(nullable = false)
    private boolean available;

    protected Car() {
        // Required by JPA
    }

    public Car(String carId,
               String brand,
               String model,
               String registrationNumber,
               BigDecimal dailyRate,
               BigDecimal securityDeposit,
               boolean available) {
        this.carId = requireNonBlank(carId, "carId");
        setBrand(brand);
        setModel(model);
        setRegistrationNumber(registrationNumber);
        setDailyRate(dailyRate);
        setSecurityDeposit(securityDeposit);
        this.available = available;
    }

    public String getCarId() {
        return carId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = requireNonBlank(brand, "brand");
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = requireNonBlank(model, "model");
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = requireNonBlank(registrationNumber, "registrationNumber");
    }

    public BigDecimal getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(BigDecimal dailyRate) {
        this.dailyRate = requirePositive(dailyRate, "dailyRate");
    }

    public BigDecimal getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(BigDecimal securityDeposit) {
        this.securityDeposit = requireNonNegative(securityDeposit, "securityDeposit");
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Calculates the total rental cost for the given number of days.
     */
    public BigDecimal calculateRentalCost(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Rental days must be greater than zero");
        }
        return dailyRate.multiply(BigDecimal.valueOf(days));
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    private static BigDecimal requirePositive(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
        return value;
    }

    private static BigDecimal requireNonNegative(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Car other)) return false;
        return Objects.equals(carId, other.carId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(carId);
    }

    @Override
    public String toString() {
        return "Car{" +
                "carId='" + carId + '\'' +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", registrationNumber='" + registrationNumber + '\'' +
                ", dailyRate=" + dailyRate +
                ", securityDeposit=" + securityDeposit +
                ", available=" + available +
                '}';
    }
}
