package com.charity.app.service;

import com.charity.app.model.CharityAction;
import com.charity.app.model.Donation;
import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Async
    public void sendWelcomeEmail(User user) {
        Context context = new Context();
        context.setVariable("name", user.getFirstName());
        String process = templateEngine.process("mail/welcome", context);
        sendHtmlEmail(user.getEmail(), "Welcome to CharityApp!", process);
    }

    @Async
    public void sendOrgApprovedEmail(Organisation org) {
        Context context = new Context();
        context.setVariable("orgName", org.getName());
        String process = templateEngine.process("mail/org_approved", context);
        sendHtmlEmail(org.getOwner().getEmail(), "Organisation Approved!", process);
    }

    @Async
    public void sendDonationConfirmation(User user, CharityAction action, Donation donation) {
        Context context = new Context();
        context.setVariable("userName", user.getFirstName());
        context.setVariable("actionTitle", action.getTitle());
        context.setVariable("amount", donation.getAmount());
        context.setVariable("date", donation.getCreatedAt());
        String process = templateEngine.process("mail/donation_confirmation", context);
        sendHtmlEmail(user.getEmail(), "Donation Confirmation", process);
    }

    public void sendActionUpdateAlert(List<User> subscribers, CharityAction action) {
        // Implementation for batch alerts if needed
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("no-reply@charityapp.com");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            // Do not throw exception, just log it so the main flow continues
        }
    }
}
