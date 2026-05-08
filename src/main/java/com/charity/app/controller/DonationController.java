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
        
        Donation pendingDonation = Donation.builder()
                .amount(amount)
                .user(user)
                .charityAction(action)
                .paymentStatus(PaymentStatus.PENDING)
                .build();
        pendingDonation = donationRepository.save(pendingDonation);

        String baseUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        Session session = stripeService.createCheckoutSession(action.getTitle(), action.getId(), user.getId(), amount, baseUrl, pendingDonation.getId());
        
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
        
        Donation pendingDonation = Donation.builder()
                .amount(amount)
                .user(user)
                .organisation(org)
                .paymentStatus(PaymentStatus.PENDING)
                .build();
        pendingDonation = donationRepository.save(pendingDonation);

        String baseUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        Session session = stripeService.createOrgCheckoutSession(org.getName(), org.getId(), user.getId(), amount, baseUrl, pendingDonation.getId());
        
        return "redirect:" + session.getUrl();
    }

    @GetMapping("/donate/success")
    public String handleSuccess(@RequestParam("session_id") String sessionId, Model model) throws StripeException {
        Session session = stripeService.getSession(sessionId);
        
        String actionIdStr = session.getMetadata().get("charityActionId");
        String orgIdStr = session.getMetadata().get("organisationId");
        Long userId = Long.parseLong(session.getMetadata().get("userId"));
        BigDecimal amount = new BigDecimal(session.getMetadata().get("amount"));
        Long donationId = Long.parseLong(session.getMetadata().get("donationId"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
                
        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new RuntimeException("Donation not found"));
        
        // Only update if it's pending to prevent double processing
        if (donation.getPaymentStatus() == PaymentStatus.PENDING) {
            donation.setPaymentStatus(PaymentStatus.COMPLETED);
            donationRepository.save(donation);

            if (actionIdStr != null) {
                Long actionId = Long.parseLong(actionIdStr);
                CharityAction action = charityActionRepository.findById(actionId)
                        .orElseThrow(() -> new RuntimeException("Action not found"));
                try {
                    charityActionService.incrementAmountRaised(actionId, amount);
                    notificationService.sendDonationConfirmation(user, action, donation);
                } catch (Exception e) {
                    System.err.println("Error in post-donation processing: " + e.getMessage());
                }
                model.addAttribute("actionTitle", action.getTitle());
            } else if (orgIdStr != null) {
                Long orgId = Long.parseLong(orgIdStr);
                Organisation org = organisationRepository.findById(orgId)
                        .orElseThrow(() -> new RuntimeException("Organisation not found"));
                model.addAttribute("orgName", org.getName());
            }
        } else {
            // Already processed
            if (actionIdStr != null) {
                model.addAttribute("actionTitle", donation.getCharityAction().getTitle());
            } else if (orgIdStr != null) {
                model.addAttribute("orgName", donation.getOrganisation().getName());
            }
        }

        model.addAttribute("amount", amount);
        return "donation/success";
    }

    @GetMapping("/donate/cancel")
    public String handleCancel() {
        return "donation/cancel";
    }
}
