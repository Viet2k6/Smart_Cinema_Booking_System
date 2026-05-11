package com.example.smart_cinema_booking_system.controller;

import com.example.smart_cinema_booking_system.repository.BookingRepository;
import com.example.smart_cinema_booking_system.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReportController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @GetMapping("/admin/statistics")
    public String showStatistics(Model model) {
        model.addAttribute("monthlyRevenue", bookingRepository.getRevenueByMonth());
        model.addAttribute("topMovies", ticketRepository.getTopMoviesByRevenue(PageRequest.of(0, 5)));

        return "admin_statistics";
    }
}
