package com.charity.app.config;

import com.charity.app.model.*;
import com.charity.app.service.SequenceGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserModelListener extends AbstractMongoEventListener<Object> {

    private final SequenceGeneratorService sequenceGeneratorService;

    @Override
    public void onBeforeConvert(BeforeConvertEvent<Object> event) {
        Object source = event.getSource();
        if (source instanceof User) {
            User user = (User) source;
            if (user.getId() == null || user.getId() < 1) {
                user.setId(sequenceGeneratorService.generateSequence(User.SEQUENCE_NAME));
            }
        } else if (source instanceof Organisation) {
            Organisation org = (Organisation) source;
            if (org.getId() == null || org.getId() < 1) {
                org.setId(sequenceGeneratorService.generateSequence(Organisation.SEQUENCE_NAME));
            }
        } else if (source instanceof CharityAction) {
            CharityAction action = (CharityAction) source;
            if (action.getId() == null || action.getId() < 1) {
                action.setId(sequenceGeneratorService.generateSequence(CharityAction.SEQUENCE_NAME));
            }
        } else if (source instanceof Donation) {
            Donation donation = (Donation) source;
            if (donation.getId() == null || donation.getId() < 1) {
                donation.setId(sequenceGeneratorService.generateSequence(Donation.SEQUENCE_NAME));
            }
        } else if (source instanceof ActionLog) {
            ActionLog log = (ActionLog) source;
            if (log.getId() == null || log.getId() < 1) {
                log.setId(sequenceGeneratorService.generateSequence(ActionLog.SEQUENCE_NAME));
            }
        }
    }
}
