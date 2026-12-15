package com.carrental.service;

import com.carrental.model.Booking;
import com.carrental.model.Car;
import com.carrental.model.Customer;
import com.carrental.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Database-backed service for creating, querying, completing, and cancelling car rental bookings.
 */
@Service
public class BookingService {

    private final BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository, "bookingRepository must not be null");
    }

    @Transactional
    public Booking createBooking(String bookingId,
                                 Customer customer,
                                 Car car,
                                 LocalDate pickupDate,
                                 LocalDate returnDate) {
        Objects.requireNonNull(customer, "customer must not be null");
        Objects.requireNonNull(car, "car must not be null");
        Objects.requireNonNull(pickupDate, "pickupDate must not be null");
        Objects.requireNonNull(returnDate, "returnDate must not be null");

        if (bookingRepository.existsById(bookingId)) {
            throw new IllegalArgumentException("Duplicate booking ID: " + bookingId);
        }

        List<Booking> overlapping = bookingRepository.findOverlappingBookingsForUpdate(
                car.getCarId(), Booking.Status.CONFIRMED, pickupDate, returnDate);

        if (!overlapping.isEmpty()) {
            throw new IllegalStateException(
                    "Car " + car.getCarId() + " already has a confirmed booking overlapping "
                            + pickupDate + " to " + returnDate);
        }

        Booking booking = new Booking(bookingId, customer, car, pickupDate, returnDate);
        return bookingRepository.save(booking);
    }

    public BigDecimal calculateTotalCost(Booking booking) {
        Objects.requireNonNull(booking, "booking must not be null");
        return booking.getRentalCost();
    }

    public Optional<Booking> findById(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            return Optional.empty();
        }
        return bookingRepository.findById(bookingId.trim());
    }

    public List<Booking> getCustomerBookingHistory(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return List.of();
        }
        return bookingRepository.findByCustomer_CustomerId(customerId.trim());
    }

    @Transactional
    public void cancelBooking(String bookingId) {
        Booking booking = findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));
        if (booking.getStatus() == Booking.Status.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled: " + bookingId);
        }
        booking.setStatus(Booking.Status.CANCELLED);
        bookingRepository.save(booking);
    }

    @Transactional
    public void completeBooking(String bookingId) {
        Booking booking = findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));
        if (booking.getStatus() != Booking.Status.CONFIRMED) {
            throw new IllegalStateException(
                    "Only CONFIRMED bookings can be completed. Current status: " + booking.getStatus());
        }
        booking.setStatus(Booking.Status.COMPLETED);
        bookingRepository.save(booking);
    }
}
