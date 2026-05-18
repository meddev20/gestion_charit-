package com.charity.app.controller;

import com.charity.app.model.CharityAction;
import com.charity.app.model.Donation;
import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import com.charity.app.model.enums.PaymentStatus;
import com.charity.app.repository.CharityActionRepository;
import com.charity.app.repository.DonationRepository;
import com.charity.app.repository.OrganisationRepository;
import com.charity.app.repository.UserRepository;
import com.charity.app.service.CharityActionService;
import com.charity.app.service.NotificationService;
import com.charity.app.service.StripeService;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
public class DonationController {

    private final StripeService stripeService;
    private final CharityActionService charityActionService;
    private final CharityActionRepository charityActionRepository;
    private final UserRepository userRepository;
    private final DonationRepository donationRepository;
    private final OrganisationRepository organisationRepository;
    private final NotificationService notificationService;

    @GetMapping("/actions/{id}/donate")
    public String showDonationForm(@PathVariable Long id, Model model) {
        CharityAction action = charityActionService.findById(id);
        model.addAttribute("action", action);
        model.addAttribute("type", "ACTION");
        return "donation/donate";
    }

    @GetMapping("/organisations/{id}/donate")
    public String showOrgDonationForm(@PathVariable Long id, Model model) {
        Organisation org = organisationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation not found"));
        model.addAttribute("org", org);
        model.addAttribute("type", "ORG");
        return "donation/donate";
    }

    @PostMapping("/actions/{id}/donate/create-session")
    public String createSession(@PathVariable Long id, 
                                 @RequestParam BigDecimal amount, 
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 HttpServletRequest request) throws StripeException {
        
        CharityAction action = charityActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Action not found"));
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found: " + userDetails.getUsername()));
        
        String baseUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        Session session = stripeService.createCheckoutSession(action.getTitle(), action.getId(), user.getId(), amount, baseUrl);
        
        return "redirect:" + session.getUrl();
    }

    @PostMapping("/organisations/{id}/donate/create-session")
    public String createOrgSession(@PathVariable Long id, 
                                    @RequestParam BigDecimal amount, 
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    HttpServletRequest request) throws StripeException {
        
        Organisation org = organisationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation not found"));
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found: " + userDetails.getUsername()));
        
        String baseUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        Session session = stripeService.createOrgCheckoutSession(org.getName(), org.getId(), user.getId(), amount, baseUrl);
        
        return "redirect:" + session.getUrl();
    }

    @GetMapping("/donate/success")
    public String handleSuccess(@RequestParam("session_id") String sessionId, Model model) throws StripeException {
        Session session = stripeService.getSession(sessionId);
        
        String actionIdStr = session.getMetadata().get("charityActionId");
        String orgIdStr = session.getMetadata().get("organisationId");
        Long userId = Long.parseLong(session.getMetadata().get("userId"));
        BigDecimal amount = new BigDecimal(session.getMetadata().get("amount"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
                
        // Check if donation already processed for this session
        java.util.Optional<Donation> existingDonationOpt = donationRepository.findByStripeSessionId(sessionId);
        Donation donation;
        
        if (existingDonationOpt.isPresent()) {
            donation = existingDonationOpt.get();
        } else {
            // Create completed donation now!
            Donation.DonationBuilder donationBuilder = Donation.builder()
                    .amount(amount)
                    .user(user)
                    .paymentStatus(PaymentStatus.COMPLETED)
                    .stripeSessionId(sessionId);

            CharityAction action = null;
            Organisation org = null;

            if (actionIdStr != null) {
                Long actionId = Long.parseLong(actionIdStr);
                action = charityActionRepository.findById(actionId)
                        .orElseThrow(() -> new RuntimeException("Action not found"));
                donationBuilder.charityAction(action);
            } else if (orgIdStr != null) {
                Long orgId = Long.parseLong(orgIdStr);
                org = organisationRepository.findById(orgId)
                        .orElseThrow(() -> new RuntimeException("Organisation not found"));
                donationBuilder.organisation(org);
            }

            donation = donationBuilder.build();
            donation = donationRepository.save(donation);

            // Trigger post-processing if it was just completed
            if (action != null) {
                try {
                    charityActionService.incrementAmountRaised(action.getId(), amount);
                    notificationService.sendDonationConfirmation(user, action, donation);
                } catch (Exception e) {
                    System.err.println("Error in post-donation processing: " + e.getMessage());
                }
            }
        }

        if (donation.getCharityAction() != null) {
            model.addAttribute("actionTitle", donation.getCharityAction().getTitle());
        } else if (donation.getOrganisation() != null) {
            model.addAttribute("orgName", donation.getOrganisation().getName());
        }

        model.addAttribute("amount", amount);
        return "donation/success";
    }

    @GetMapping("/donate/cancel")
    public String handleCancel(@RequestParam(value = "session_id", required = false) String sessionId, Model model) throws StripeException {
        if (sessionId != null) {
            java.util.Optional<Donation> existingDonationOpt = donationRepository.findByStripeSessionId(sessionId);
            if (existingDonationOpt.isEmpty()) {
                Session session = stripeService.getSession(sessionId);
                String actionIdStr = session.getMetadata().get("charityActionId");
                String orgIdStr = session.getMetadata().get("organisationId");
                Long userId = Long.parseLong(session.getMetadata().get("userId"));
                BigDecimal amount = new BigDecimal(session.getMetadata().get("amount"));

                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found"));

                Donation.DonationBuilder donationBuilder = Donation.builder()
                        .amount(amount)
                        .user(user)
                        .paymentStatus(PaymentStatus.CANCELLED)
                        .stripeSessionId(sessionId);

                if (actionIdStr != null) {
                    Long actionId = Long.parseLong(actionIdStr);
                    CharityAction action = charityActionRepository.findById(actionId)
                            .orElseThrow(() -> new RuntimeException("Action not found"));
                    donationBuilder.charityAction(action);
                } else if (orgIdStr != null) {
                    Long orgId = Long.parseLong(orgIdStr);
                    Organisation org = organisationRepository.findById(orgId)
                            .orElseThrow(() -> new RuntimeException("Organisation not found"));
                    donationBuilder.organisation(org);
                }

                donationRepository.save(donationBuilder.build());
            }
        }
        return "donation/cancel";
    }
}
