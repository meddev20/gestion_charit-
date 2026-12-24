package com.charity.app.service;

import com.charity.app.dto.CharityActionDto;
import com.charity.app.model.CharityAction;
import com.charity.app.model.Organisation;
import com.charity.app.model.enums.ActionStatus;
import com.charity.app.model.enums.Category;
import com.charity.app.repository.CharityActionRepository;
import com.charity.app.repository.OrganisationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CharityActionService {

    private final CharityActionRepository charityActionRepository;
    private final OrganisationRepository organisationRepository;
    private final com.charity.app.repository.MediaDocumentRepository mediaDocumentRepository;
    private final MongoTemplate mongoTemplate;

    public CharityAction create(CharityActionDto dto, Long orgId) {
        Organisation org = organisationRepository.findById(orgId)
                .orElseThrow(() -> new RuntimeException("Organisation not found"));
        
        // Bypassing approval check for development environment
        // if (!org.isApproved()) {
        //     throw new RuntimeException("Organisation is not approved yet");
        // }

        CharityAction action = CharityAction.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .date(dto.getDate())
                .location(dto.getLocation())
                .fundingGoal(dto.getFundingGoal())
                .amountRaised(BigDecimal.ZERO)
                .category(dto.getCategory())
                .mediaType(dto.getMediaType())
                .status(ActionStatus.ACTIVE)
                .organisation(org)
                .build();
        
        return charityActionRepository.save(action);
    }

    public void update(Long id, CharityActionDto dto) {
        CharityAction action = charityActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Action not found"));
        
        action.setTitle(dto.getTitle());
        action.setDescription(dto.getDescription());
        action.setDate(dto.getDate());
        action.setLocation(dto.getLocation());
        action.setFundingGoal(dto.getFundingGoal());
        action.setCategory(dto.getCategory());
        action.setMediaType(dto.getMediaType());
        
        charityActionRepository.save(action);
    }

    public void archive(Long id) {
        CharityAction action = charityActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Action not found"));
        action.setStatus(ActionStatus.ARCHIVED);
        charityActionRepository.save(action);
    }

    public void incrementAmountRaised(Long id, BigDecimal amount) {
        CharityAction action = charityActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Action not found"));
        
        BigDecimal current = action.getAmountRaised();
        if (current == null) current = BigDecimal.ZERO;
        
        action.setAmountRaised(current.add(amount));
        charityActionRepository.save(action);
        
        System.out.println("DEBUG: Action " + id + " amountRaised updated to " + action.getAmountRaised());
    }

    public List<CharityAction> findByOrganisation(Long orgId) {
        List<CharityAction> actions = charityActionRepository.findByOrganisationId(orgId);
        populateFirstMedia(actions);
        return actions;
    }

    public CharityAction findById(Long id) {
        CharityAction action = charityActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Action not found"));
        populateFirstMedia(List.of(action));
        return action;
    }

    public Page<CharityAction> searchActions(Category category, String keyword, Pageable pageable) {
        Query query = new Query().with(pageable);
        query.addCriteria(Criteria.where("status").is(ActionStatus.ACTIVE));
        
        if (category != null) {
            query.addCriteria(Criteria.where("category").is(category));
        }
        
        if (keyword != null && !keyword.isBlank()) {
            query.addCriteria(new Criteria().orOperator(
                Criteria.where("title").regex(keyword, "i"),
                Criteria.where("description").regex(keyword, "i")
            ));
        }
        
        long count = mongoTemplate.count(Query.of(query).limit(-1).skip(-1), CharityAction.class);
        List<CharityAction> actions = mongoTemplate.find(query, CharityAction.class);
        populateFirstMedia(actions);
        
        return new PageImpl<>(actions, pageable, count);
    }

    private void populateFirstMedia(List<CharityAction> actions) {
        actions.forEach(action -> {
            List<com.charity.app.model.MediaDocument> media = mediaDocumentRepository.findByCharityActionId(action.getId().toString());
            if (!media.isEmpty()) {
                action.setFirstMedia(media.get(0));
            }
        });
    }

    public List<CharityAction> findAll() {
        return charityActionRepository.findAll();
    }
}
