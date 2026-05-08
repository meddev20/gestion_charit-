package com.charity.app.repository;

import com.charity.app.model.Organisation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganisationRepository extends MongoRepository<Organisation, Long> {
    List<Organisation> findByIsApproved(boolean isApproved);
    List<Organisation> findByIsApprovedOrderByCreatedAtDesc(boolean isApproved);
    List<Organisation> findByOwnerId(Long ownerId);
}
