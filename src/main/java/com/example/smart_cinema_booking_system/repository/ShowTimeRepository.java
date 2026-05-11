package com.example.smart_cinema_booking_system.repository;

import com.example.smart_cinema_booking_system.model.ShowTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

import java.util.List;

@Repository
public interface ShowTimeRepository extends JpaRepository<ShowTime, Integer> {

    @Query("SELECT COUNT(s) FROM ShowTime s WHERE s.room.roomId = :roomId AND s.startAt < :endTime AND s.endedAt > :startTime")
    long countOverlappingShowTimes(@Param("roomId") Integer roomId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    List<ShowTime> findByStartAtAfterOrderByStartAtAsc(LocalDateTime dateTime);
}