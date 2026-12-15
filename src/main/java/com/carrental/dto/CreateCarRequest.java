package com.carrental.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Request DTO for registering a new car.
 */
public record CreateCarRequest(
        @NotBlank(message = "carId is required") String carId,
        @NotBlank(message = "brand is required") String brand,
        @NotBlank(message = "model is required") String model,
        @NotBlank(message = "registrationNumber is required") String registrationNumber,
        @NotNull(message = "dailyRate is required")
        @Positive(message = "dailyRate must be greater than zero") BigDecimal dailyRate,
        @NotNull(message = "securityDeposit is required")
        @DecimalMin(value = "0.0", message = "securityDeposit must not be negative") BigDecimal securityDeposit,
        Boolean available
) {
}
