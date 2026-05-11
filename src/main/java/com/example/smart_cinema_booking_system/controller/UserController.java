package com.example.smart_cinema_booking_system.controller;

import com.example.smart_cinema_booking_system.dto.UserProfileDTO;
import com.example.smart_cinema_booking_system.dto.UserRegisterDTO;
import com.example.smart_cinema_booking_system.model.Role;
import com.example.smart_cinema_booking_system.model.User;
import com.example.smart_cinema_booking_system.model.Booking;
import com.example.smart_cinema_booking_system.service.BookingService;
import com.example.smart_cinema_booking_system.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private BookingService bookingService;

    @GetMapping("/user/history")
    public String showBookingHistory(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        List<Booking> bookingHistory = bookingService.getBookingHistory(loggedInUser.getUserId());
        model.addAttribute("bookingHistory", bookingHistory);
        return "history";
    }

    @PostMapping("/user/booking/cancel")
    public String cancelBooking(@RequestParam("bookingId") Integer bookingId, HttpSession session, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        try {
            bookingService.cancelBooking(bookingId, loggedInUser.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Hủy vé thành công! Các ghế đã được giải phóng.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi hủy vé: " + e.getMessage());
        }

        return "redirect:/user/history";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("userDTO", new UserRegisterDTO());
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(
            @Valid @ModelAttribute("userDTO") UserRegisterDTO userDTO,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.registerUser(userDTO);
            return "redirect:/login?success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "register";
        }
    }



    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        UserProfileDTO profileDTO = new UserProfileDTO();
        profileDTO.setUsername(loggedInUser.getUsername());
        profileDTO.setFullName(loggedInUser.getFullName());
        profileDTO.setEmail(loggedInUser.getEmail());
        profileDTO.setPhone(loggedInUser.getPhone());

        model.addAttribute("profileDTO", profileDTO);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(
            @Valid @ModelAttribute("profileDTO") UserProfileDTO profileDTO,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "profile";
        }

        try {
            User loggedInUser = (User) session.getAttribute("loggedInUser");
            userService.updateUserProfile(loggedInUser.getUserId(), profileDTO);
            User updatedUser = userService.getUserById(loggedInUser.getUserId());
            session.setAttribute("loggedInUser", updatedUser);
            return "redirect:/profile?success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "profile";
        }
    }
}