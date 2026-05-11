package com.example.smart_cinema_booking_system.repository;

import com.example.smart_cinema_booking_system.dto.RevenueByMonth;
import com.example.smart_cinema_booking_system.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {
    List<Booking> findByUserUserIdOrderByBookedAtDesc(Integer userId);

    @Query("SELECT MONTH(b.bookedAt) AS month, SUM(b.totalAmount) AS revenue " +
            "FROM Booking b WHERE b.status = com.example.smart_cinema_booking_system.model.BookingStatus.CONFIRMED " +
            "GROUP BY MONTH(b.bookedAt) " +
            "ORDER BY MONTH(b.bookedAt)")
    List<RevenueByMonth> getRevenueByMonth();
}
