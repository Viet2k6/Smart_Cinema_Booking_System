package com.example.smart_cinema_booking_system.config;

import com.example.smart_cinema_booking_system.model.Role;
import com.example.smart_cinema_booking_system.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession();
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        String uri = request.getRequestURI();

        if (loggedInUser == null) {
            response.sendRedirect("/login");
            return false;
        }

        Role role = loggedInUser.getRole();

        if (uri.startsWith("/admin") && role != Role.ADMIN) {
            response.sendRedirect("/home");
            return false;
        }


        if (uri.startsWith("/staff") && role != Role.STAFF) {
            response.sendRedirect("/home");
            return false;
        }

        return true;
    }
}