package com.charity.app.model;

import com.charity.app.model.enums.PaymentStatus;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "donations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Donation {

    @Transient
    public static final String SEQUENCE_NAME = "donations_sequence";

    @Id
    private Long id;

    private BigDecimal amount;

    @DBRef
    private User user;

    @DBRef
    private CharityAction charityAction;

    @DBRef
    private Organisation organisation;

    @CreatedDate
    private LocalDateTime createdAt;

    private PaymentStatus paymentStatus;

    private String stripeSessionId;
}
