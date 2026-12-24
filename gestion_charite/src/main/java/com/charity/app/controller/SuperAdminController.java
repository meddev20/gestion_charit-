package com.charity.app.controller;

import com.charity.app.model.Donation;
import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import com.charity.app.model.enums.Role;
import com.charity.app.repository.CharityActionRepository;
import com.charity.app.repository.DonationRepository;
import com.charity.app.repository.OrganisationRepository;
import com.charity.app.repository.UserRepository;
import com.charity.app.service.NotificationService;
import com.charity.app.service.OrganisationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class SuperAdminController {

    private final OrganisationService organisationService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;
    private final DonationRepository donationRepository;
    private final CharityActionRepository charityActionRepository;

    // ===== Dashboard =====
    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        List<Donation> allDonations = donationRepository.findAll();
        
        java.math.BigDecimal totalRevenue = allDonations.stream()
                .filter(d -> d.getPaymentStatus() == com.charity.app.model.enums.PaymentStatus.COMPLETED)
                .map(Donation::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        List<Donation> recentDonations = allDonations.stream()
                .filter(d -> d.getPaymentStatus() == com.charity.app.model.enums.PaymentStatus.COMPLETED)
                .sorted((d1, d2) -> {
                    if (d1.getCreatedAt() == null && d2.getCreatedAt() == null) return 0;
                    if (d1.getCreatedAt() == null) return 1;
                    if (d2.getCreatedAt() == null) return -1;
                    return d2.getCreatedAt().compareTo(d1.getCreatedAt());
                })
                .limit(5)
                .toList();

        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalOrgs", organisationRepository.count());
        model.addAttribute("totalDonations", totalRevenue);
        model.addAttribute("totalActions", charityActionRepository.count());
        model.addAttribute("donationCount", allDonations.stream().filter(d -> d.getPaymentStatus() == com.charity.app.model.enums.PaymentStatus.COMPLETED).count());

        model.addAttribute("recentDonations", recentDonations);

        List<Organisation> pendingOrgs = organisationService.getPendingOrganisations();
        model.addAttribute("pendingOrgs", pendingOrgs);

        return "admin/dashboard";
    }

    // ===== Organisation Management =====
    @GetMapping("/organisations")
    public String listOrganisations(Model model) {
        model.addAttribute("organisations", organisationService.getAllOrganisations());
        return "admin/organisations";
    }

    @PostMapping("/organisations/{id}/approve")
    public String approveOrganisation(@PathVariable Long id) {
        Organisation org = organisationService.approveOrganisation(id);
        notificationService.sendOrgApprovedEmail(org);
        return "redirect:/admin/organisations?approved";
    }

    @PostMapping("/organisations/{id}/reject")
    public String rejectOrganisation(@PathVariable Long id) {
        organisationService.rejectOrganisation(id);
        return "redirect:/admin/organisations?rejected";
    }

    // ===== User Management =====
    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeUserRole(@PathVariable Long id,
                                 @RequestParam Role role,
                                 RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole(role);
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("roleChanged", true);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("userDeleted", true);
        return "redirect:/admin/users";
    }

    // ===== Platform Statistics =====
    @GetMapping("/stats")
    public String stats(Model model) {
        List<Donation> allDonations = donationRepository.findAll();
        
        java.math.BigDecimal totalRevenue = allDonations.stream()
                .filter(d -> d.getPaymentStatus() == com.charity.app.model.enums.PaymentStatus.COMPLETED)
                .map(Donation::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        long totalDonors = allDonations.stream()
                .filter(d -> d.getPaymentStatus() == com.charity.app.model.enums.PaymentStatus.COMPLETED)
                .map(d -> d.getUser().getId())
                .distinct()
                .count();

        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("totalDonors", totalDonors);
        model.addAttribute("totalActions", charityActionRepository.count());
        model.addAttribute("totalOrgs", organisationRepository.count());
        model.addAttribute("totalUsers", userRepository.count());

        // Top actions by amount raised
        model.addAttribute("topActions", charityActionRepository.findTop5ByOrderByAmountRaisedDesc());

        return "admin/stats";
    }
}
