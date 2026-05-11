package com.example.smart_cinema_booking_system.controller;

import com.example.smart_cinema_booking_system.model.*;
import com.example.smart_cinema_booking_system.service.BookingService;
import com.example.smart_cinema_booking_system.service.ShowTimeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ShowTimeService showTimeService;

    @GetMapping("/seats")
    public String showSeatSelection(@RequestParam("showId") Integer showId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || user.getRole() != Role.CUSTOMER) {
            return "redirect:/home";
        }

        ShowTime showTime = showTimeService.getShowTimeById(showId);
        if (showTime == null) {
            return "redirect:/home";
        }

        List<Seat> allSeats = bookingService.getSeatsByRoom(showTime.getRoom().getRoomId());
        List<Ticket> soldTickets = bookingService.getTicketsByShowTime(showId);
        Set<Integer> soldSeatIds = soldTickets.stream()
                .map(ticket -> ticket.getSeat().getSeatId())
                .collect(Collectors.toSet());

        model.addAttribute("showTime", showTime);
        model.addAttribute("allSeats", allSeats);
        model.addAttribute("soldSeatIds", soldSeatIds);
        return "booking_seats";
    }

    @PostMapping("/confirm")
    public String confirmBooking(@RequestParam("showId") Integer showId, @RequestParam("seatIds") List<Integer> seatIds, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            bookingService.createBooking(user.getUserId(), showId, seatIds);
            redirectAttributes.addFlashAttribute("successMessage", "Đặt vé thành công!");
            return "redirect:/user/history"; 
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đặt vé thất bại: " + e.getMessage());
            return "redirect:/booking/seats?showId=" + showId;
        }
    }

    @GetMapping("/staff/search")
    public String searchBooking(@RequestParam("bookingId") Integer bookingId, Model model, RedirectAttributes redirectAttributes) {
        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy đơn hàng với mã: " + bookingId);
            return "redirect:/staff/dashboard";
        }
        model.addAttribute("booking", booking);
        return "staff_booking_detail";
    }

    @PostMapping("/staff/confirm-payment")
    public String staffConfirmPayment(@RequestParam("bookingId") Integer bookingId, RedirectAttributes redirectAttributes) {
        try {
            bookingService.confirmPayment(bookingId);
            redirectAttributes.addFlashAttribute("successMessage", "Xác nhận thanh toán thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi xác nhận: " + e.getMessage());
        }
        return "redirect:/booking/staff/search?bookingId=" + bookingId;
    }
}
