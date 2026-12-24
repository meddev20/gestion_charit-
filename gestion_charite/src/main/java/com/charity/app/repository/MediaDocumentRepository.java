package com.charity.app.repository;

import com.charity.app.model.MediaDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MediaDocumentRepository extends MongoRepository<MediaDocument, String> {
    List<MediaDocument> findByCharityActionId(String charityActionId);
}
