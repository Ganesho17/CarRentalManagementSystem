package com.carrental.controller;

import com.carrental.dto.CreateBookingRequest;
import com.carrental.exception.ConflictException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.model.Booking;
import com.carrental.model.Car;
import com.carrental.model.Customer;
import com.carrental.service.BookingService;
import com.carrental.service.CarService;
import com.carrental.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final CustomerService customerService;
    private final CarService carService;

    public BookingController(BookingService bookingService,
                             CustomerService customerService,
                             CarService carService) {
        this.bookingService = bookingService;
        this.customerService = customerService;
        this.carService = carService;
    }

    @PostMapping
    public ResponseEntity<Booking> createBooking(@Valid @RequestBody CreateBookingRequest request) {
        Customer customer = customerService.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));
        Car car = carService.findById(request.carId())
                .orElseThrow(() -> new ResourceNotFoundException("Car not found: " + request.carId()));

        try {
            Booking booking = bookingService.createBooking(
                    request.bookingId(),
                    customer,
                    car,
                    request.pickupDate(),
                    request.returnDate()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(booking);
        } catch (IllegalStateException ex) {
            throw new ConflictException(ex.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Booking getBookingById(@PathVariable String id) {
        return bookingService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
    }

    @GetMapping("/customer/{customerId}")
    public List<Booking> getBookingsByCustomer(@PathVariable String customerId) {
        if (customerService.findById(customerId).isEmpty()) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        return bookingService.getCustomerBookingHistory(customerId);
    }

    @PatchMapping("/{id}/cancel")
    public Booking cancelBooking(@PathVariable String id) {
        if (bookingService.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("Booking not found: " + id);
        }
        bookingService.cancelBooking(id);
        return bookingService.findById(id).orElseThrow();
    }

    @PatchMapping("/{id}/complete")
    public Booking completeBooking(@PathVariable String id) {
        if (bookingService.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("Booking not found: " + id);
        }
        bookingService.completeBooking(id);
        return bookingService.findById(id).orElseThrow();
    }
}
