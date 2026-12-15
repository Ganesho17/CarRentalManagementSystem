package com.carrental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Request DTO for creating a new booking.
 */
public record CreateBookingRequest(
        @NotBlank(message = "bookingId is required") String bookingId,
        @NotBlank(message = "customerId is required") String customerId,
        @NotBlank(message = "carId is required") String carId,
        @NotNull(message = "pickupDate is required") LocalDate pickupDate,
        @NotNull(message = "returnDate is required") LocalDate returnDate
) {
}
