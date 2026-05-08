package com.charity.app.dto;

import com.charity.app.model.enums.Category;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CharityActionDto {

    @NotBlank(message = "Title is required")
    @Size(max = 100)
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Date is required")
    @Future(message = "Date must be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime date;

    @NotBlank(message = "Location is required")
    private String location;

    @NotNull(message = "Funding goal is required")
    @Positive(message = "Funding goal must be a positive number")
    private BigDecimal fundingGoal;

    @NotNull(message = "Category is required")
    private Category category;

    @NotNull(message = "Media type is required")
    private com.charity.app.model.enums.MediaType mediaType;
}
