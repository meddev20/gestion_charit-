package com.charity.app.controller;

import com.charity.app.dto.OrganisationDto;
import com.charity.app.model.CharityAction;
import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import com.charity.app.model.enums.Role;
import com.charity.app.repository.CharityActionRepository;
import com.charity.app.repository.DonationRepository;
import com.charity.app.repository.OrganisationRepository;
import com.charity.app.repository.UserRepository;
import com.charity.app.service.OrganisationService;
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
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/org")
@RequiredArgsConstructor
public class OrganisationController {

    private final OrganisationService organisationService;
    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;
    private final CharityActionRepository charityActionRepository;
    private final DonationRepository donationRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Organisation> orgs = organisationRepository.findByOwnerId(user.getId());
        if (orgs.isEmpty()) {
            return "redirect:/org/register";
        }

        Organisation org = orgs.get(0);
        List<CharityAction> actions = charityActionRepository.findByOrganisationId(org.getId());
        List<Long> actionIds = actions.stream().map(CharityAction::getId).toList();
        List<com.charity.app.model.Donation> orgDonations = donationRepository.findAll().stream()
                .filter(d -> d.getPaymentStatus() == com.charity.app.model.enums.PaymentStatus.COMPLETED)
                .filter(d -> (d.getOrganisation() != null && d.getOrganisation().getId().equals(org.getId()))
                        || (d.getCharityAction() != null && actionIds.contains(d.getCharityAction().getId())))
                .sorted((d1, d2) -> {
                    if (d1.getCreatedAt() == null && d2.getCreatedAt() == null) return 0;
                    if (d1.getCreatedAt() == null) return 1;
                    if (d2.getCreatedAt() == null) return -1;
                    return d2.getCreatedAt().compareTo(d1.getCreatedAt());
                })
                .toList();

        BigDecimal totalRaised = orgDonations.stream()
                .map(com.charity.app.model.Donation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalDonors = orgDonations.stream()
                .map(d -> d.getUser().getId())
                .distinct()
                .count();

        model.addAttribute("org", org);
        model.addAttribute("actions", actions);
        model.addAttribute("totalRaised", totalRaised);
        model.addAttribute("totalDonors", totalDonors);
        model.addAttribute("totalActions", actions.size());
        model.addAttribute("recentDonations", orgDonations.size() > 10 ? orgDonations.subList(0, 10) : orgDonations);

        return "org/dashboard";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!organisationRepository.findByOwnerId(user.getId()).isEmpty()) {
            return "redirect:/org/dashboard";
        }
        model.addAttribute("org", new OrganisationDto());
        return "org/register";
    }

    @PostMapping("/register")
    public String registerOrganisation(@Valid @ModelAttribute("org") OrganisationDto dto,
                                       BindingResult result,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        if (result.hasErrors()) {
            return "org/register";
        }

        User owner = userRepository.findByEmail(userDetails.getUsername()).get();
        organisationService.register(dto, owner);

        if (owner.getRole() == Role.USER) {
            owner.setRole(Role.ADMIN);
            userRepository.save(owner);
        }

        return "redirect:/org/dashboard";
    }

    @GetMapping("/profile")
    public String showProfile(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Organisation org = organisationRepository.findByOwnerId(user.getId())
                .stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No organisation found for this user"));

        OrganisationDto dto = OrganisationDto.builder()
                .name(org.getName())
                .legalAddress(org.getLegalAddress())
                .taxId(org.getTaxId())
                .primaryContact(org.getPrimaryContact())
                .logoUrl(org.getLogoUrl())
                .description(org.getDescription())
                .build();

        model.addAttribute("org", dto);
        model.addAttribute("isApproved", org.isApproved());
        return "org/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@Valid @ModelAttribute("org") OrganisationDto dto,
                                BindingResult result,
                                @AuthenticationPrincipal UserDetails userDetails) {
        if (result.hasErrors()) {
            return "org/profile";
        }

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Organisation org = organisationRepository.findByOwnerId(user.getId())
                .stream().findFirst().get();
        organisationService.updateProfile(org.getId(), dto);

        return "redirect:/org/profile?success";
    }
}
