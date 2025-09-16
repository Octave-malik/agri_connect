package com.agri.controller;

import com.agri.model.User;
import com.agri.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginPage(Model model, @RequestParam(value = "success", required = false) String success) {
        if (success != null) {
            model.addAttribute("success", success);
        }
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerFarmer(@ModelAttribute User user, Model model, RedirectAttributes redirectAttributes) {
        if (user.getEmail() == null || user.getPassword() == null || user.getUsername() == null) {
            model.addAttribute("error", "All fields are required.");
            return "register";
        }

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Email already registered.");
            return "register";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(User.Role.FARMER);
        userRepository.save(user);

        redirectAttributes.addAttribute("success", "Registration successful! Welcome, " + user.getUsername() + ". Please log in.");
        return "redirect:/login";
    }
}
