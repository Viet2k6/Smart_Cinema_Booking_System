package com.example.smart_cinema_booking_system.repository;

import com.example.smart_cinema_booking_system.dto.RevenueByMovie;
import com.example.smart_cinema_booking_system.model.Ticket;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    List<Ticket> findByShowTimeShowId(Integer showId);
    List<Ticket> findByBookingBookingId(Integer bookingId);

    @Query("SELECT m.movieTitle AS movieTitle, SUM(t.ticketPrice) AS revenue " +
           "FROM Ticket t JOIN t.showTime st JOIN st.movie m JOIN t.booking b " +
           "WHERE b.status = com.example.smart_cinema_booking_system.model.BookingStatus.CONFIRMED " +
           "GROUP BY m.movieId, m.movieTitle " +
           "ORDER BY SUM(t.ticketPrice) DESC")
    List<RevenueByMovie> getTopMoviesByRevenue(Pageable pageable);
}
