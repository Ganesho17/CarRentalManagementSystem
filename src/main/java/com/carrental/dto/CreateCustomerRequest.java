package com.carrental.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for registering a new customer.
 */
public record CreateCustomerRequest(
        @NotBlank(message = "customerId is required") String customerId,
        @NotBlank(message = "fullName is required") String fullName,
        @NotBlank(message = "email is required")
        @Email(message = "email must be valid") String email,
        @NotBlank(message = "phoneNumber is required")
        @Size(min = 7, message = "phoneNumber must be at least 7 characters") String phoneNumber
) {
}
