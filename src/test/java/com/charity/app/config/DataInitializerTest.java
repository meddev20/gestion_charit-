package com.charity.app.config;

import com.charity.app.model.User;
import com.charity.app.model.enums.Role;
import com.charity.app.repository.CharityActionRepository;
import com.charity.app.repository.OrganisationRepository;
import com.charity.app.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock UserRepository users;
    @Mock OrganisationRepository organisations;
    @Mock PasswordEncoder encoder;
    @Mock CharityActionRepository actions;
    @InjectMocks DataInitializer initializer;

    private void configure(String password, boolean demo) {
        ReflectionTestUtils.setField(initializer, "adminEmail", "root@example.com");
        ReflectionTestUtils.setField(initializer, "adminPassword", password);
        ReflectionTestUtils.setField(initializer, "seedDemoData", demo);
    }

    @Test
    void createsNoAccountWithoutPasswordNorDemoData() throws Exception {
        configure("", false);

        initializer.run();

        verifyNoInteractions(users, organisations, actions);
    }

    @Test
    void createsOnlyTheConfiguredAdminInProduction() throws Exception {
        configure("secret", false);
        when(users.findByEmail("root@example.com")).thenReturn(Optional.empty());
        when(encoder.encode("secret")).thenReturn("hash");

        initializer.run();

        ArgumentCaptor<User> admin = ArgumentCaptor.forClass(User.class);
        verify(users).save(admin.capture());
        assertThat(admin.getValue().getRole()).isEqualTo(Role.SUPER_ADMIN);
        assertThat(admin.getValue().getPassword()).isEqualTo("hash");
        verifyNoInteractions(organisations, actions);
    }
}
