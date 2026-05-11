package com.example.smart_cinema_booking_system.service;

import com.example.smart_cinema_booking_system.model.*;
import com.example.smart_cinema_booking_system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ShowTimeRepository showTimeRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Transactional(rollbackFor = Exception.class)
    public Booking createBooking(Integer userId, Integer showId, List<Integer> seatIds) throws Exception {
        if (seatIds == null || seatIds.isEmpty()) {
            throw new Exception("Vui lòng chọn ít nhất một ghế!");
        }

        ShowTime showTime = showTimeRepository.findById(showId)
                .orElseThrow(() -> new Exception("Suất chiếu không tồn tại!"));

        User user = new User();
        user.setUserId(userId);
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setStatus(BookingStatus.PENDING); 
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<Ticket> tickets = new ArrayList<>();

        for (Integer seatId : seatIds) {
            Seat seat = seatRepository.findById(seatId)
                    .orElseThrow(() -> new Exception("Ghế không tồn tại!"));

            if (!seat.getRoom().getRoomId().equals(showTime.getRoom().getRoomId())) {
                throw new Exception("Ghế " + seat.getSeatName() + " không thuộc phòng chiếu này!");
            }

            BigDecimal ticketPrice = showTime.getBasePrice();
            if (seat.getSeatLevel() == SeatLevel.VIP) {
                ticketPrice = ticketPrice.multiply(new BigDecimal("1.5"));
            }
            totalAmount = totalAmount.add(ticketPrice);

            Ticket ticket = new Ticket();
            ticket.setBooking(booking);
            ticket.setShowTime(showTime);
            ticket.setSeat(seat);
            ticket.setTicketPrice(ticketPrice);
            tickets.add(ticket);
        }

        booking.setTotalAmount(totalAmount);

        Booking savedBooking = bookingRepository.save(booking);
        ticketRepository.saveAll(tickets);

        return savedBooking;
    }

    public List<Ticket> getTicketsByShowTime(Integer showId) {
        return ticketRepository.findByShowTimeShowId(showId);
    }

    public List<Seat> getSeatsByRoom(Integer roomId) {
        return seatRepository.findByRoomRoomId(roomId);
    }

    public List<Booking> getBookingHistory(Integer userId) {
        return bookingRepository.findByUserUserIdOrderByBookedAtDesc(userId);
    }

    public List<Ticket> getTicketsByBookingId(Integer bookingId) {
        return ticketRepository.findByBookingBookingId(bookingId);
    }

    public Booking getBookingById(Integer id) {
        return bookingRepository.findById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelBooking(Integer bookingId, Integer userId) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new Exception("Đơn hàng không tồn tại!"));

        if (!booking.getUser().getUserId().equals(userId)) {
            throw new Exception("Bạn không có quyền hủy đơn hàng này!");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new Exception("Đơn hàng đã được hủy trước đó!");
        }

        if (booking.getTickets() == null || booking.getTickets().isEmpty()) {
            throw new Exception("Lỗi dữ liệu vé!");
        }

        ShowTime showTime = booking.getTickets().get(0).getShowTime();
        LocalDateTime cancelDeadline = showTime.getStartAt().minusHours(24);

        if (LocalDateTime.now().isAfter(cancelDeadline)) {
            throw new Exception("Chỉ được hủy vé trước giờ chiếu ít nhất 24 tiếng!");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        ticketRepository.deleteAll(booking.getTickets());
        booking.getTickets().clear();

        bookingRepository.save(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmPayment(Integer bookingId) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new Exception("Đơn hàng không tồn tại!"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new Exception("Không thể xác nhận đơn hàng đã bị hủy!");
        }

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            throw new Exception("Đơn hàng này đã được xác nhận thanh toán rồi!");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);
    }
}
