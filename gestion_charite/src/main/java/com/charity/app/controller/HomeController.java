package com.charity.app.controller;

import com.charity.app.model.CharityAction;
import com.charity.app.model.Donation;
import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import com.charity.app.model.enums.ActionStatus;
import com.charity.app.repository.CharityActionRepository;
import com.charity.app.repository.DonationRepository;
import com.charity.app.repository.OrganisationRepository;
import com.charity.app.repository.UserRepository;
import com.charity.app.service.CharityActionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CharityActionService charityActionService;
    private final DonationRepository donationRepository;
    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;
    private final CharityActionRepository charityActionRepository;

    @GetMapping("/")
    public String home(Model model) {
        List<CharityAction> featuredActions = charityActionService
                .searchActions(null, null, PageRequest.of(0, 3))
                .getContent();
        model.addAttribute("featuredActions", featuredActions);
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String role = userDetails.getAuthorities().iterator().next().getAuthority();

        if (role.equals("ROLE_SUPER_ADMIN")) {
            return "redirect:/admin/dashboard";
        } else if (role.equals("ROLE_ADMIN")) {
            return "redirect:/org/dashboard";
        }

        String email = userDetails.getUsername();
        User user = userRepository.findByEmail(email).orElse(null);

        List<Donation> userDonations = donationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        
        BigDecimal totalDonated = userDonations.stream()
                .filter(d -> d.getPaymentStatus() == com.charity.app.model.enums.PaymentStatus.COMPLETED)
                .map(Donation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        long actionsSupported = userDonations.stream()
                .filter(d -> d.getPaymentStatus() == com.charity.app.model.enums.PaymentStatus.COMPLETED)
                .filter(d -> d.getCharityAction() != null)
                .map(d -> d.getCharityAction().getId())
                .distinct()
                .count();

        model.addAttribute("user", user);
        model.addAttribute("totalDonated", totalDonated);
        model.addAttribute("actionsSupported", actionsSupported);
        model.addAttribute("donationCount", userDonations.size());

        List<Donation> recentDonations = donationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        model.addAttribute("donations", recentDonations.size() > 5 ? recentDonations.subList(0, 5) : recentDonations);

        List<CharityAction> recommended = charityActionService
                .searchActions(null, null, PageRequest.of(0, 3))
                .getContent();
        model.addAttribute("recommendedActions", recommended);

        return "user/dashboard";
    }

    @GetMapping("/about")
    public String about() {
        return "public/about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "public/contact";
    }

    @PostMapping("/contact")
    public String submitContact(@RequestParam String name,
                                @RequestParam String email,
                                @RequestParam String subject,
                                @RequestParam String message,
                                RedirectAttributes redirectAttributes) {
        System.out.println("Contact form submitted: " + name + " <" + email + "> - " + subject);
        redirectAttributes.addFlashAttribute("contactSuccess", true);
        return "redirect:/contact";
    }

    // ─────────────── PUBLIC ORGANISATIONS ───────────────

    @GetMapping("/organisations")
    public String listOrganisations(Model model) {
        List<Organisation> orgs = organisationRepository.findByIsApprovedOrderByCreatedAtDesc(true);
        List<com.charity.app.model.Donation> allDonations = donationRepository.findAll();
        
        orgs.forEach(org -> {
            BigDecimal totalRaised = allDonations.stream()
                .filter(d -> d.getPaymentStatus() == com.charity.app.model.enums.PaymentStatus.COMPLETED)
                .filter(d -> (d.getOrganisation() != null && d.getOrganisation().getId().equals(org.getId()))
                        || (d.getCharityAction() != null && d.getCharityAction().getOrganisation().getId().equals(org.getId())))
                .map(com.charity.app.model.Donation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
            org.setTotalRaised(totalRaised);
            org.setActionCount(charityActionRepository.countByOrganisationId(org.getId()));
        });
        model.addAttribute("orgs", orgs);
        return "public/organisations";
    }

    @GetMapping("/organisations/{id}")
    public String organisationDetail(@PathVariable Long id, Model model) {
        Organisation org = organisationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation not found"));

        List<CharityAction> actions = charityActionRepository.findByOrganisationId(org.getId());
        List<Long> actionIds = actions.stream().map(CharityAction::getId).toList();

        List<com.charity.app.model.Donation> orgDonations = donationRepository.findAll().stream()
                .filter(d -> d.getPaymentStatus() == com.charity.app.model.enums.PaymentStatus.COMPLETED)
                .filter(d -> (d.getOrganisation() != null && d.getOrganisation().getId().equals(org.getId()))
                        || (d.getCharityAction() != null && actionIds.contains(d.getCharityAction().getId())))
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
        return "public/organisation_detail";
    }
}
