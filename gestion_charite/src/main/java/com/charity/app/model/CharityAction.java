package com.charity.app.model;

import com.charity.app.model.enums.ActionStatus;
import com.charity.app.model.enums.Category;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "charity_actions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CharityAction {

    @Transient
    public static final String SEQUENCE_NAME = "actions_sequence";

    @Id
    private Long id;

    @Transient
    private MediaDocument firstMedia;

    private String title;

    private String description;

    private LocalDateTime date;

    private String location;

    private BigDecimal fundingGoal;

    @Builder.Default
    private BigDecimal amountRaised = BigDecimal.ZERO;

    private Category category;

    private ActionStatus status;
    private com.charity.app.model.enums.MediaType mediaType;
    @DBRef
    private Organisation organisation;

    @CreatedDate
    private LocalDateTime createdAt;

    @DBRef
    @Builder.Default
    private List<Donation> donations = new ArrayList<>();
}
