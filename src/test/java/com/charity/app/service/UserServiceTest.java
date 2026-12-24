package com.charity.app.service;

import com.charity.app.dto.UserProfileDto;
import com.charity.app.dto.UserRegistrationDto;
import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import com.charity.app.model.enums.Role;
import com.charity.app.repository.OrganisationRepository;
import com.charity.app.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock OrganisationRepository organisationRepository;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks UserService userService;

    private UserRegistrationDto.UserRegistrationDtoBuilder registration() {
        return UserRegistrationDto.builder()
                .firstName("Sara").lastName("Alami").email("sara@example.com").password("motdepasse");
    }

    @Test
    void registersDonorWithEncodedPasswordAndUserRole() {
        when(userRepository.findByEmail("sara@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("motdepasse")).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User user = userService.register(registration().build());

        assertThat(user.getRole()).isEqualTo(Role.USER);
        assertThat(user.getPassword()).isEqualTo("hash");
        verify(organisationRepository, never()).save(any());
    }

    @Test
    void registersOrganisationAsPendingApproval() {
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User user = userService.register(registration().accountType("organisation").orgName("Espoir").build());

        ArgumentCaptor<Organisation> org = ArgumentCaptor.forClass(Organisation.class);
        verify(organisationRepository).save(org.capture());
        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
        assertThat(org.getValue().getName()).isEqualTo("Espoir");
        assertThat(org.getValue().isApproved()).isFalse();
        assertThat(org.getValue().getOwner()).isSameAs(user);
    }

    @Test
    void refusesEmailAlreadyInUse() {
        when(userRepository.findByEmail("sara@example.com")).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> userService.register(registration().build()))
                .hasMessage("Email already in use");
        verify(userRepository, never()).save(any());
    }

    @Test
    void keepsCurrentPasswordWhenProfilePasswordIsBlank() {
        User user = User.builder().email("sara@example.com").password("ancien").build();
        when(userRepository.findByEmail("sara@example.com")).thenReturn(Optional.of(user));

        userService.updateProfile("sara@example.com",
                UserProfileDto.builder().firstName("Salma").lastName("Alami").password(" ").build());

        assertThat(user.getFirstName()).isEqualTo("Salma");
        assertThat(user.getPassword()).isEqualTo("ancien");
        verify(userRepository).save(user);
    }
}
