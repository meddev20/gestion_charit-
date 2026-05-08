package com.charity.app.model;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "organisations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organisation {

    @Transient
    public static final String SEQUENCE_NAME = "organisations_sequence";

    @Id
    private Long id;

    private String name;

    private String legalAddress;

    @Indexed(unique = true)
    private String taxId;

    private String primaryContact;

    private String logoUrl;

    private String description;

    @Builder.Default
    private boolean isApproved = false;

    @DBRef
    private User owner;

    @CreatedDate
    private LocalDateTime createdAt;

    @DBRef
    @Builder.Default
    private List<CharityAction> actions = new ArrayList<>();

    @Transient
    private BigDecimal totalRaised;

    @Transient
    private long actionCount;
}
