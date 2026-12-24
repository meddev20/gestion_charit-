package com.charity.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganisationDto {

    @NotBlank(message = "Organisation name is required")
    private String name;

    @NotBlank(message = "Legal address is required")
    private String legalAddress;

    @NotBlank(message = "Tax ID is required")
    private String taxId;

    @NotBlank(message = "Primary contact is required")
    private String primaryContact;

    private String logoUrl;

    private String description;
}
