package com.charity.app.controller;

import com.charity.app.dto.UserProfileDto;
import com.charity.app.model.Donation;
import com.charity.app.model.User;
import com.charity.app.repository.DonationRepository;
import com.charity.app.repository.UserRepository;
import com.charity.app.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class UserProfileController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final DonationRepository donationRepository;

    @GetMapping("/profile")
    public String showProfile(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserProfileDto profileDto = UserProfileDto.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();

        List<Donation> donations = donationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());

        model.addAttribute("user", profileDto);
        model.addAttribute("donations", donations);
        return "user/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("user") UserProfileDto dto,
                                BindingResult result,
                                Model model,
                                @AuthenticationPrincipal UserDetails userDetails) {
        if (result.hasErrors()) {
            // Need to reload donations if returning to form
            User user = userRepository.findByEmail(userDetails.getUsername()).get();
            model.addAttribute("donations", donationRepository.findByUserIdOrderByCreatedAtDesc(user.getId()));
            return "user/profile";
        }

        userService.updateProfile(userDetails.getUsername(), dto);
        return "redirect:/profile?success";
    }
}
