package com.carrental;

import com.carrental.model.Booking;
import com.carrental.model.Car;
import com.carrental.model.Customer;
import com.carrental.service.BookingService;
import com.carrental.service.CarService;
import com.carrental.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class BookingServiceTest {

    @Autowired
    private CarService carService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private BookingService bookingService;

    private Car camry;
    private Customer alice;

    @BeforeEach
    void setUp() {
        camry = new Car("CAR-101", "Toyota", "Camry", "KA-01-AB-1234",
                new BigDecimal("2500.00"), new BigDecimal("5000.00"), true);
        carService.addCar(camry);
        alice = new Customer("CUST-01", "Alice Sharma", "alice@example.com", "9876543210");
        customerService.addCustomer(alice);
    }

    @Test
    void validBookingCreation() {
        LocalDate pickup = LocalDate.of(2026, 12, 20);
        LocalDate ret = LocalDate.of(2026, 12, 23);

        Booking booking = bookingService.createBooking("BKG-01", alice, camry, pickup, ret);

        assertEquals("BKG-01", booking.getBookingId());
        assertEquals(3L, booking.getRentalDays());
        assertEquals(Booking.Status.CONFIRMED, booking.getStatus());
        assertTrue(bookingService.findById("BKG-01").isPresent());
    }

    @Test
    void invalidRentalDatesThrowException() {
        LocalDate pickup = LocalDate.of(2026, 12, 20);
        LocalDate sameDay = LocalDate.of(2026, 12, 20);

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking("BKG-02", alice, camry, pickup, sameDay));
    }

    @Test
    void correctRentalCalculation() {
        LocalDate pickup = LocalDate.of(2026, 12, 20);
        LocalDate ret = LocalDate.of(2026, 12, 24);

        Booking booking = bookingService.createBooking("BKG-03", alice, camry, pickup, ret);

        assertEquals(new BigDecimal("10000.00"), bookingService.calculateTotalCost(booking));
        assertEquals(new BigDecimal("5000.00"), booking.getSecurityDeposit());
    }

    @Test
    void duplicateCarIdThrowsException() {
        Car duplicate = new Car("CAR-101", "Honda", "City", "KA-01-ZZ-9999",
                new BigDecimal("2000.00"), new BigDecimal("4000.00"), true);

        assertThrows(IllegalArgumentException.class, () -> carService.addCar(duplicate));
    }

    @Test
    void overlappingBookingsThrowException() {
        bookingService.createBooking("BKG-04", alice, camry,
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 25));

        Customer bob = new Customer("CUST-02", "Bob Verma", "bob@example.com", "9123456789");
        customerService.addCustomer(bob);

        assertThrows(IllegalStateException.class, () ->
                bookingService.createBooking("BKG-05", bob, camry,
                        LocalDate.of(2026, 12, 22), LocalDate.of(2026, 12, 27)));
    }

    @Test
    void bookingCancellationUpdatesStatusAndAllowsRebooking() {
        bookingService.createBooking("BKG-06", alice, camry,
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 25));

        bookingService.cancelBooking("BKG-06");
        assertEquals(Booking.Status.CANCELLED,
                bookingService.findById("BKG-06").orElseThrow().getStatus());

        // Same dates can now be booked again
        Booking rebooked = bookingService.createBooking("BKG-07", alice, camry,
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 25));
        assertEquals(Booking.Status.CONFIRMED, rebooked.getStatus());
    }

    @Test
    void invalidCustomerDetailsThrowException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer("CUST-03", " ", "valid@example.com", "9876543210"));
        assertThrows(IllegalArgumentException.class,
                () -> new Customer("CUST-03", "Charlie", "invalid-email", "9876543210"));
        assertThrows(IllegalArgumentException.class,
                () -> new Customer("CUST-03", "Charlie", "charlie@example.com", "123"));
    }

    @Test
    void completeBookingUpdatesStatusToCompleted() {
        bookingService.createBooking("BKG-08", alice, camry,
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22));

        bookingService.completeBooking("BKG-08");

        assertEquals(Booking.Status.COMPLETED,
                bookingService.findById("BKG-08").orElseThrow().getStatus());
    }

    @Test
    void completeUnknownBookingThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.completeBooking("BKG-UNKNOWN"));
    }

    @Test
    void completeNonConfirmedBookingThrowsException() {
        bookingService.createBooking("BKG-09", alice, camry,
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22));
        bookingService.cancelBooking("BKG-09");

        assertThrows(IllegalStateException.class,
                () -> bookingService.completeBooking("BKG-09"));
    }
}
