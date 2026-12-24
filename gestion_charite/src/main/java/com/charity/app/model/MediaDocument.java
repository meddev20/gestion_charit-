package com.charity.app.model;

import com.charity.app.model.enums.MediaType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "media")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaDocument {

    @Id
    private String id;

    private String charityActionId;

    private MediaType type;

    private String url;

    private LocalDateTime uploadedAt;
}
