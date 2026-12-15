package com.carrental.repository;

import com.carrental.model.Booking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, String> {

    List<Booking> findByCustomer_CustomerId(String customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b FROM Booking b
            WHERE b.car.carId = :carId
              AND b.status = :status
              AND b.pickupDate < :returnDate
              AND :pickupDate < b.returnDate
            """)
    List<Booking> findOverlappingBookingsForUpdate(
            @Param("carId") String carId,
            @Param("status") Booking.Status status,
            @Param("pickupDate") LocalDate pickupDate,
            @Param("returnDate") LocalDate returnDate
    );
}
