package com.example.smart_cinema_booking_system.controller;

import com.example.smart_cinema_booking_system.dto.ShowTimeDTO;
import com.example.smart_cinema_booking_system.repository.MovieRepository;
import com.example.smart_cinema_booking_system.repository.RoomRepository;
import com.example.smart_cinema_booking_system.service.ShowTimeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/showtimes")
public class AdminShowTimeController {

    @Autowired
    private ShowTimeService showTimeService;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RoomRepository roomRepository;

    @GetMapping
    public String listShowTimes(Model model) {
        model.addAttribute("showTimes", showTimeService.getAllShowTimes());
        return "showtime_list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("showTimeDTO", new ShowTimeDTO());
        model.addAttribute("movies", movieRepository.findAll());
        model.addAttribute("rooms", roomRepository.findAll());
        return "showtime_add";
    }

    @PostMapping("/add")
    public String addShowTime(@Valid @ModelAttribute("showTimeDTO") ShowTimeDTO showTimeDTO, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("movies", movieRepository.findAll());
            model.addAttribute("rooms", roomRepository.findAll());
            return "showtime_add";
        }

        try {
            showTimeService.createShowTime(showTimeDTO);
            return "redirect:/admin/showtimes?success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("movies", movieRepository.findAll());
            model.addAttribute("rooms", roomRepository.findAll());
            return "showtime_add";
        }
    }
}