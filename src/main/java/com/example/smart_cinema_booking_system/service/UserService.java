package com.example.smart_cinema_booking_system.service;

import com.example.smart_cinema_booking_system.dto.UserProfileDTO;
import com.example.smart_cinema_booking_system.dto.UserRegisterDTO;
import com.example.smart_cinema_booking_system.model.Role;
import com.example.smart_cinema_booking_system.model.User;
import com.example.smart_cinema_booking_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void registerUser(UserRegisterDTO dto) throws Exception {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new Exception("Tên đăng nhập đã tồn tại!");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new Exception("Email đã được sử dụng!");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(Role.CUSTOMER);
        user.setStatus(true);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        userRepository.save(user);
    }


    public User authenticate(String username, String password) throws Exception {
        User user = userRepository.findByUsername(username);

        if (user == null) {
            throw new Exception("Tài khoản không tồn tại!");
        }
        if (!user.getStatus()) {
            throw new Exception("Tài khoản đã bị khóa!");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new Exception("Sai mật khẩu!");
        }

        return user;
    }

    public User getUserById(Integer id) {
        return userRepository.findById(id).orElse(null);
    }

    public void updateUserProfile(Integer userId, UserProfileDTO dto) throws Exception {
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new Exception("Không tìm thấy người dùng!"));

        if (!existingUser.getEmail().equals(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new Exception("Email này đã được tài khoản khác sử dụng!");
        }

        existingUser.setFullName(dto.getFullName());
        existingUser.setEmail(dto.getEmail());
        existingUser.setPhone(dto.getPhone());

        userRepository.save(existingUser);
    }

    public void createStaffAccount(com.example.smart_cinema_booking_system.dto.UserRegisterDTO dto) throws Exception {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new Exception("Tên đăng nhập này đã có người sử dụng!");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new Exception("Email này đã được đăng ký!");
        }

        User staff = new User();
        staff.setUsername(dto.getUsername());
        staff.setPassword(passwordEncoder.encode(dto.getPassword()));
        staff.setFullName(dto.getFullName());
        staff.setEmail(dto.getEmail());
        staff.setPhone(dto.getPhone());
        staff.setRole(com.example.smart_cinema_booking_system.model.Role.STAFF);
        staff.setStatus(true);

        userRepository.save(staff);
    }
}