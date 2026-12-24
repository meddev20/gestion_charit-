package com.charity.app.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "action_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActionLog {

    @Transient
    public static final String SEQUENCE_NAME = "action_logs_sequence";

    @Id
    private Long id;

    private Long charityActionId;

    private String eventType;

    private String description;

    private LocalDateTime timestamp;
}
