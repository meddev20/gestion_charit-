package com.charity.app.service;

import com.charity.app.dto.OrganisationDto;
import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import com.charity.app.repository.OrganisationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganisationService {

    private final OrganisationRepository organisationRepository;

    @Transactional
    public Organisation register(OrganisationDto dto, User owner) {
        Organisation org = Organisation.builder()
                .name(dto.getName())
                .legalAddress(dto.getLegalAddress())
                .taxId(dto.getTaxId())
                .primaryContact(dto.getPrimaryContact())
                .logoUrl(dto.getLogoUrl())
                .description(dto.getDescription())
                .isApproved(false)
                .owner(owner)
                .build();
        
        return organisationRepository.save(org);
    }

    @Transactional
    public void updateProfile(Long id, OrganisationDto dto) {
        Organisation org = organisationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation not found"));
        
        org.setName(dto.getName());
        org.setLegalAddress(dto.getLegalAddress());
        org.setTaxId(dto.getTaxId());
        org.setPrimaryContact(dto.getPrimaryContact());
        org.setLogoUrl(dto.getLogoUrl());
        org.setDescription(dto.getDescription());
        
        organisationRepository.save(org);
    }

    @Transactional
    public Organisation approveOrganisation(Long id) {
        Organisation org = organisationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organisation not found"));
        org.setApproved(true);
        return organisationRepository.save(org);
    }

    @Transactional
    public void rejectOrganisation(Long id) {
        if (!organisationRepository.existsById(id)) {
            throw new RuntimeException("Organisation not found");
        }
        organisationRepository.deleteById(id);
    }

    public List<Organisation> getAllOrganisations() {
        return organisationRepository.findAll();
    }

    public List<Organisation> getPendingOrganisations() {
        return organisationRepository.findByIsApproved(false);
    }
}
