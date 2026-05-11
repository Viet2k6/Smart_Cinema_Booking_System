package com.example.smart_cinema_booking_system.controller;

import com.example.smart_cinema_booking_system.model.User;
import com.example.smart_cinema_booking_system.model.Role;
import com.example.smart_cinema_booking_system.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        try {
            User user = userService.authenticate(username, password);

            if (user.getStatus() == null || !user.getStatus()) {
                model.addAttribute("errorMessage", "Tài khoản đang bị khóa hoặc chưa kích hoạt!");
                return "login";
            }

            session.setAttribute("loggedInUser", user);
            return "redirect:/home";

        } catch (Exception e) {
            model.addAttribute("errorMessage", "Sai tên đăng nhập hoặc mật khẩu!");
            return "login";
        }
    }


    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }
}