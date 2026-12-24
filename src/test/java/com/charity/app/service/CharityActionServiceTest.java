package com.charity.app.service;

import com.charity.app.dto.CharityActionDto;
import com.charity.app.model.CharityAction;
import com.charity.app.model.MediaDocument;
import com.charity.app.model.Organisation;
import com.charity.app.model.enums.ActionStatus;
import com.charity.app.repository.CharityActionRepository;
import com.charity.app.repository.MediaDocumentRepository;
import com.charity.app.repository.OrganisationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CharityActionServiceTest {

    @Mock CharityActionRepository actions;
    @Mock OrganisationRepository organisations;
    @Mock MediaDocumentRepository media;
    @Mock MongoTemplate mongoTemplate;
    @InjectMocks CharityActionService service;

    @Test
    void createsActiveActionWithNothingRaised() {
        Organisation org = Organisation.builder().id(7L).build();
        when(organisations.findById(7L)).thenReturn(Optional.of(org));
        when(actions.save(any(CharityAction.class))).thenAnswer(i -> i.getArgument(0));

        CharityAction action = service.create(CharityActionDto.builder().title("Eau").build(), 7L);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.ACTIVE);
        assertThat(action.getAmountRaised()).isEqualByComparingTo("0");
        assertThat(action.getOrganisation()).isSameAs(org);
    }

    @Test
    void addsDonationToAmountRaised() {
        CharityAction action = CharityAction.builder().id(1L).amountRaised(new BigDecimal("100.50")).build();
        when(actions.findById(1L)).thenReturn(Optional.of(action));

        service.incrementAmountRaised(1L, new BigDecimal("49.50"));

        assertThat(action.getAmountRaised()).isEqualByComparingTo("150");
        verify(actions).save(action);
    }

    @Test
    void treatsMissingAmountRaisedAsZero() {
        CharityAction action = CharityAction.builder().id(1L).amountRaised(null).build();
        when(actions.findById(1L)).thenReturn(Optional.of(action));

        service.incrementAmountRaised(1L, BigDecimal.TEN);

        assertThat(action.getAmountRaised()).isEqualByComparingTo("10");
    }

    @Test
    void archivesAction() {
        CharityAction action = CharityAction.builder().id(1L).status(ActionStatus.ACTIVE).build();
        when(actions.findById(1L)).thenReturn(Optional.of(action));

        service.archive(1L);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.ARCHIVED);
    }

    @Test
    void attachesFirstMediaWhenReadingAction() {
        MediaDocument first = MediaDocument.builder().url("a.png").build();
        when(actions.findById(1L)).thenReturn(Optional.of(CharityAction.builder().id(1L).build()));
        when(media.findByCharityActionId("1")).thenReturn(List.of(first, new MediaDocument()));

        assertThat(service.findById(1L).getFirstMedia()).isSameAs(first);
    }

    @Test
    void failsOnUnknownAction() {
        when(actions.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L)).hasMessage("Action not found");
    }
}
