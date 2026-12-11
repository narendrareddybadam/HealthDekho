package com.healthdekho.persistence.repository.recommendation;

import com.healthdekho.persistence.entity.PolicyRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PolicyRecommendationRepository extends JpaRepository<PolicyRecommendation, Long> {
    List<PolicyRecommendation> findByCustomer_CustomerIdOrderByCreatedAtDesc(Long customerId);
}
