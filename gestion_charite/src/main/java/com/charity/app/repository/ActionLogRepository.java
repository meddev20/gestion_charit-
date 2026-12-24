package com.charity.app.repository;

import com.charity.app.model.ActionLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActionLogRepository extends MongoRepository<ActionLog, Long> {
    List<ActionLog> findByCharityActionId(Long charityActionId);
}
