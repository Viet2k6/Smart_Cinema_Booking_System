package com.example.smart_cinema_booking_system.repository;

import com.example.smart_cinema_booking_system.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Integer> {
    List<Seat> findByRoomRoomId(Integer roomId);
}
