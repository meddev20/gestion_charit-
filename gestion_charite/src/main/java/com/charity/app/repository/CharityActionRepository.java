package com.charity.app.repository;

import com.charity.app.model.CharityAction;
import com.charity.app.model.enums.ActionStatus;
import com.charity.app.model.enums.Category;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CharityActionRepository extends MongoRepository<CharityAction, Long> {
    List<CharityAction> findByCategoryAndStatus(Category category, ActionStatus status);
    List<CharityAction> findByOrganisationId(Long organisationId);
    List<CharityAction> findTop5ByOrderByAmountRaisedDesc();
    long countByOrganisationId(Long organisationId);
}
