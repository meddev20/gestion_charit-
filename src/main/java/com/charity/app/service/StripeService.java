package com.charity.app.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class StripeService {

    @Value("${stripe.api.key}")
    private String secretKey;

    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;
    }

    public Session createCheckoutSession(String actionTitle, Long actionId, Long userId, BigDecimal amount, String baseUrl, Long donationId) throws StripeException {
        return createSession(actionTitle, actionId, null, userId, amount, baseUrl, donationId);
    }

    public Session createOrgCheckoutSession(String orgName, Long orgId, Long userId, BigDecimal amount, String baseUrl, Long donationId) throws StripeException {
        return createSession(orgName, null, orgId, userId, amount, baseUrl, donationId);
    }

    private Session createSession(String title, Long actionId, Long orgId, Long userId, BigDecimal amount, String baseUrl, Long donationId) throws StripeException {
        // Convert amount to cents
        long amountInCents = amount.multiply(new BigDecimal(100)).longValue();

        SessionCreateParams.Builder builder = SessionCreateParams.builder()
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(baseUrl + "/donate/success?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(baseUrl + "/donate/cancel")
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("usd")
                                                .setUnitAmount(amountInCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Donation: " + title)
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .putMetadata("userId", userId.toString())
                .putMetadata("amount", amount.toString())
                .putMetadata("donationId", donationId.toString());

        if (actionId != null) builder.putMetadata("charityActionId", actionId.toString());
        if (orgId != null) builder.putMetadata("organisationId", orgId.toString());

        return Session.create(builder.build());
    }

    public Session getSession(String sessionId) throws StripeException {
        return Session.retrieve(sessionId);
    }
}
