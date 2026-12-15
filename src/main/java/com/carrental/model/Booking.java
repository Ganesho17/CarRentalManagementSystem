package com.carrental.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Represents a car rental booking linking a Customer and a Car for a date range.
 */
@Entity
@Table(name = "bookings")
public class Booking {

    public enum Status {
        CONFIRMED,
        CANCELLED,
        COMPLETED
    }

    @Id
    @Column(name = "booking_id", nullable = false, length = 64)
    private String bookingId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @Column(name = "pickup_date", nullable = false)
    private LocalDate pickupDate;

    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    @Column(name = "rental_days", nullable = false)
    private long rentalDays;

    @Column(name = "rental_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal rentalCost;

    @Column(name = "security_deposit", nullable = false, precision = 12, scale = 2)
    private BigDecimal securityDeposit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    protected Booking() {
        // Required by JPA
    }

    public Booking(String bookingId,
                   Customer customer,
                   Car car,
                   LocalDate pickupDate,
                   LocalDate returnDate) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("bookingId must not be null or blank");
        }
        this.bookingId = bookingId.trim();
        this.customer = Objects.requireNonNull(customer, "customer must not be null");
        this.car = Objects.requireNonNull(car, "car must not be null");
        this.pickupDate = Objects.requireNonNull(pickupDate, "pickupDate must not be null");
        this.returnDate = Objects.requireNonNull(returnDate, "returnDate must not be null");

        if (!returnDate.isAfter(pickupDate)) {
            throw new IllegalArgumentException("returnDate must be after pickupDate");
        }

        this.rentalDays = ChronoUnit.DAYS.between(pickupDate, returnDate);
        this.rentalCost = car.calculateRentalCost((int) this.rentalDays);
        this.securityDeposit = car.getSecurityDeposit();
        this.status = Status.CONFIRMED;
    }

    public String getBookingId() {
        return bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Car getCar() {
        return car;
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public long getRentalDays() {
        return rentalDays;
    }

    public BigDecimal getRentalCost() {
        return rentalCost;
    }

    public BigDecimal getSecurityDeposit() {
        return securityDeposit;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    /**
     * Checks whether this booking's date range overlaps with [otherPickup, otherReturn).
     * Two ranges [aStart, aEnd) and [bStart, bEnd) overlap iff aStart < bEnd && bStart < aEnd.
     */
    public boolean overlapsWith(LocalDate otherPickup, LocalDate otherReturn) {
        return pickupDate.isBefore(otherReturn) && otherPickup.isBefore(returnDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking other)) return false;
        return Objects.equals(bookingId, other.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId);
    }

    @Override
    public String toString() {
        return "Booking{" +
                "bookingId='" + bookingId + '\'' +
                ", customer=" + customer.getFullName() +
                ", car=" + car.getCarId() +
                ", pickupDate=" + pickupDate +
                ", returnDate=" + returnDate +
                ", rentalDays=" + rentalDays +
                ", rentalCost=" + rentalCost +
                ", securityDeposit=" + securityDeposit +
                ", status=" + status +
                '}';
    }
}
