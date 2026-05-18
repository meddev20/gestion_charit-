package com.charity.app.repository;

import com.charity.app.model.Donation;
import lombok.Data;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface DonationRepository extends MongoRepository<Donation, Long> {
    List<Donation> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Donation> findTop5ByCharityActionIdOrderByCreatedAtDesc(Long charityActionId);
    List<Donation> findTop5ByOrderByCreatedAtDesc();
    Optional<Donation> findByStripeSessionId(String stripeSessionId);

    long countByUserId(Long userId);

    @Data
    class SumResult {
        private BigDecimal total;
    }

    @Data
    class CountResult {
        private long count;
    }

    @Aggregation(pipeline = {
        "{ '$match': { 'user.$id': ?0 } }",
        "{ '$group': { '_id': null, 'total': { '$sum': '$amount' } } }"
    })
    SumResult sumAmountByUserId(Long userId);

    @Aggregation(pipeline = {
        "{ '$match': { 'user.$id': ?0 } }",
        "{ '$group': { '_id': '$charityAction.$id' } }",
        "{ '$count': 'count' }"
    })
    CountResult countDistinctActionsByUserId(Long userId);

    @Aggregation(pipeline = {
        "{ '$group': { '_id': null, 'total': { '$sum': '$amount' } } }"
    })
    SumResult sumAllDonations();

    @Aggregation(pipeline = {
        "{ '$lookup': { 'from': 'charity_actions', 'localField': 'charityAction.$id', 'foreignField': '_id', 'as': 'actionDetails' } }",
        "{ '$unwind': '$actionDetails' }",
        "{ '$match': { 'actionDetails.organisation.$id': ?0 } }",
        "{ '$group': { '_id': null, 'total': { '$sum': '$amount' } } }"
    })
    SumResult sumAmountByOrganisationId(Long orgId);

    @Aggregation(pipeline = {
        "{ '$lookup': { 'from': 'charity_actions', 'localField': 'charityAction.$id', 'foreignField': '_id', 'as': 'actionDetails' } }",
        "{ '$unwind': '$actionDetails' }",
        "{ '$match': { 'actionDetails.organisation.$id': ?0 } }",
        "{ '$group': { '_id': '$user.$id' } }",
        "{ '$count': 'count' }"
    })
    CountResult countDistinctDonorsByOrganisationId(Long orgId);
}
