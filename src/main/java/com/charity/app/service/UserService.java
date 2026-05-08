package com.charity.app.service;

import com.charity.app.dto.UserProfileDto;
import com.charity.app.dto.UserRegistrationDto;
import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import com.charity.app.model.enums.Provider;
import com.charity.app.model.enums.Role;
import com.charity.app.repository.OrganisationRepository;
import com.charity.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(UserRegistrationDto dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use");
        }

        boolean isOrg = "ORGANISATION".equalsIgnoreCase(dto.getAccountType());

        User user = User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(isOrg ? Role.ADMIN : Role.USER)
                .provider(Provider.LOCAL)
                .build();

        user = userRepository.save(user);

        if (isOrg) {
            Organisation org = Organisation.builder()
                    .name(dto.getOrgName() != null ? dto.getOrgName() : "My Organisation")
                    .taxId(dto.getOrgTaxId() != null ? dto.getOrgTaxId() : "PENDING")
                    .legalAddress(dto.getOrgLegalAddress() != null ? dto.getOrgLegalAddress() : "")
                    .primaryContact(dto.getOrgPrimaryContact() != null ? dto.getOrgPrimaryContact() : "")
                    .description(dto.getOrgDescription())
                    .isApproved(false)
                    .owner(user)
                    .build();
            organisationRepository.save(org);
        }

        return user;
    }

    @Transactional
    public void updateProfile(String email, UserProfileDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        userRepository.save(user);
    }
}

