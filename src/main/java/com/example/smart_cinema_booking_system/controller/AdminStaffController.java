package com.example.smart_cinema_booking_system.controller;

import com.example.smart_cinema_booking_system.dto.UserRegisterDTO;
import com.example.smart_cinema_booking_system.service.UserService;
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
@RequestMapping("/admin/staff")
public class AdminStaffController {

    @Autowired
    private UserService userService;

    @GetMapping("/add")
    public String showAddStaffForm(Model model) {
        model.addAttribute("staffDTO", new UserRegisterDTO());
        return "staff_add";
    }

    @PostMapping("/add")
    public String processAddStaff(
            @Valid @ModelAttribute("staffDTO") UserRegisterDTO staffDTO,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "staff_add";
        }

        try {
            userService.createStaffAccount(staffDTO);
            return "redirect:/admin/staff/add?success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "staff_add";
        }
    }
}