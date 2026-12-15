package com.carrental;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CarRentalApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void carLifecycleAndValidation() throws Exception {
        String carJson = """
                {
                  "carId": "CAR-201",
                  "brand": "Toyota",
                  "model": "Innova",
                  "registrationNumber": "KA-01-XY-1111",
                  "dailyRate": 3000.00,
                  "securityDeposit": 5000.00,
                  "available": true
                }
                """;

        mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(carJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.carId").value("CAR-201"));

        // Duplicate car -> 409 Conflict
        mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(carJson))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/cars"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].carId").value("CAR-201"));

        mockMvc.perform(get("/api/cars/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].available").value(true));

        mockMvc.perform(get("/api/cars/CAR-201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Toyota"));

        mockMvc.perform(get("/api/cars/UNKNOWN"))
                .andExpect(status().isNotFound());
    }

    @Test
    void customerAndBookingLifecycle() throws Exception {
        String carJson = """
                {
                  "carId": "CAR-301",
                  "brand": "Hyundai",
                  "model": "i20",
                  "registrationNumber": "KA-02-AB-2222",
                  "dailyRate": 1800.00,
                  "securityDeposit": 3000.00
                }
                """;
        mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(carJson))
                .andExpect(status().isCreated());

        String customerJson = """
                {
                  "customerId": "CUST-301",
                  "fullName": "Priya Nair",
                  "email": "priya@example.com",
                  "phoneNumber": "9876543210"
                }
                """;
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value("CUST-301"));

        mockMvc.perform(get("/api/customers/CUST-301"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Priya Nair"));

        String bookingJson = """
                {
                  "bookingId": "BKG-301",
                  "customerId": "CUST-301",
                  "carId": "CAR-301",
                  "pickupDate": "2026-12-20",
                  "returnDate": "2026-12-23"
                }
                """;
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rentalDays").value(3))
                .andExpect(jsonPath("$.rentalCost").value(5400.00))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // Overlapping booking -> 409 Conflict
        String overlapJson = """
                {
                  "bookingId": "BKG-302",
                  "customerId": "CUST-301",
                  "carId": "CAR-301",
                  "pickupDate": "2026-12-21",
                  "returnDate": "2026-12-24"
                }
                """;
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(overlapJson))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/bookings/customer/CUST-301"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookingId").value("BKG-301"));

        mockMvc.perform(patch("/api/bookings/BKG-301/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // Cannot cancel a COMPLETED booking -> 409 Conflict (or cancel on already completed)
        mockMvc.perform(patch("/api/bookings/BKG-301/complete"))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidRequestReturnsBadRequest() throws Exception {
        String invalidCar = """
                {
                  "carId": "",
                  "brand": "Toyota",
                  "model": "Camry",
                  "registrationNumber": "KA-01",
                  "dailyRate": -100,
                  "securityDeposit": 1000
                }
                """;
        mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidCar))
                .andExpect(status().isBadRequest());
    }
}
