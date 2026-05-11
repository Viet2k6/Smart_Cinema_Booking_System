package com.example.smart_cinema_booking_system.controller;

import com.example.smart_cinema_booking_system.model.User;
import com.example.smart_cinema_booking_system.service.MovieService;
import com.example.smart_cinema_booking_system.service.ShowTimeService;
import com.example.smart_cinema_booking_system.service.BookingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.smart_cinema_booking_system.model.ShowTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired
    private ShowTimeService showTimeService;

    @Autowired
    private MovieService movieService;

    @Autowired
    private BookingService bookingService;

    @GetMapping("/")
    public String index() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String showHomePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("fullName", user.getFullName());
        }
        
        model.addAttribute("hotMovies", movieService.getAllMovies());
        return "home";
    }

    @GetMapping("/movies")
    public String showMovieList(Model model) {
        model.addAttribute("allMovies", movieService.getAllMovies());
        
        List<ShowTime> activeShowTimes = showTimeService.getActiveShowTimes();
        Map<Integer, List<ShowTime>> showTimesByMovieId = activeShowTimes.stream()
                .collect(Collectors.groupingBy(st -> st.getMovie().getMovieId()));
        
        Map<Integer, Boolean> soldOutMap = new HashMap<>();
        for (ShowTime st : activeShowTimes) {
            int soldTickets = bookingService.getTicketsByShowTime(st.getShowId()).size();
            boolean isSoldOut = soldTickets >= st.getRoom().getTotalSeat();
            soldOutMap.put(st.getShowId(), isSoldOut);
        }

        model.addAttribute("showTimesByMovieId", showTimesByMovieId);
        model.addAttribute("soldOutMap", soldOutMap);
        return "movies";
    }

    @GetMapping("/staff/dashboard")
    public String showStaffDashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("fullName", user.getFullName());
        }
        return "staff_dashboard";
    }
}