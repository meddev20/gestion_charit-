package com.charity.app.controller;

import com.charity.app.dto.UserRegistrationDto;
import com.charity.app.model.User;
import com.charity.app.service.NotificationService;
import com.charity.app.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class RegistrationController {

    private final UserService userService;
    private final NotificationService notificationService;

    @GetMapping("/login")
    public String showLoginForm() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model, jakarta.servlet.http.HttpSession session) {
        // Force session creation for CSRF to avoid issue when response is committed early
        session.setAttribute("forceSession", true);
        model.addAttribute("user", new UserRegistrationDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto dto, 
                               BindingResult result, 
                               Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            User user = userService.register(dto);
            notificationService.sendWelcomeEmail(user);
        } catch (RuntimeException e) {
            model.addAttribute("registrationError", e.getMessage());
            return "auth/register";
        }

        return "redirect:/login?success";
    }
}
