package com.charity.app.service;

import com.charity.app.dto.OrganisationDto;
import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import com.charity.app.repository.OrganisationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganisationServiceTest {

    @Mock OrganisationRepository repository;
    @InjectMocks OrganisationService service;

    @Test
    void newOrganisationWaitsForApproval() {
        when(repository.save(any(Organisation.class))).thenAnswer(i -> i.getArgument(0));
        User owner = new User();

        Organisation org = service.register(OrganisationDto.builder().name("Espoir").build(), owner);

        assertThat(org.isApproved()).isFalse();
        assertThat(org.getOwner()).isSameAs(owner);
    }

    @Test
    void approvesOrganisation() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Organisation()));
        when(repository.save(any(Organisation.class))).thenAnswer(i -> i.getArgument(0));

        assertThat(service.approveOrganisation(1L).isApproved()).isTrue();
    }

    @Test
    void doesNotDeleteUnknownOrganisation() {
        when(repository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> service.rejectOrganisation(5L)).hasMessage("Organisation not found");
        verify(repository, never()).deleteById(anyLong());
    }
}
