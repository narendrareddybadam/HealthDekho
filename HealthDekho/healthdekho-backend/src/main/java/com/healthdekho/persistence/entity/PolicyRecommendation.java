package com.healthdekho.persistence.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "policy_recommendations")
public class PolicyRecommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recommendation_id")
    private Long recommendationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private InsuranceProduct insuranceProduct;

    @Column(name = "customer_goal", length = 500)
    private String customerGoal;

    @NotNull
    @Min(0)
    @Column(name = "customer_age", nullable = false)
    private Integer customerAge;

    @NotBlank
    @Column(name = "recommendation_reason", nullable = false, columnDefinition = "TEXT")
    private String recommendationReason;

    @Column(name = "suitability_description", columnDefinition = "TEXT")
    private String suitabilityDescription;

    @Column(name = "ai_model", length = 100)
    private String aiModel;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    protected PolicyRecommendation() { }

    private PolicyRecommendation(Customer customer, InsuranceProduct product,
            String customerGoal, Integer customerAge, String reason,
            String suitabilityDescription, String aiModel) {
        this.customer = customer;
        this.insuranceProduct = product;
        this.customerGoal = customerGoal;
        this.customerAge = customerAge;
        this.recommendationReason = reason;
        this.suitabilityDescription = suitabilityDescription;
        this.aiModel = aiModel;
    }

    public static PolicyRecommendation create(Customer customer, InsuranceProduct product,
            String customerGoal, Integer customerAge, String reason,
            String suitabilityDescription, String aiModel) {
        return new PolicyRecommendation(customer, product, customerGoal, customerAge,
                reason, suitabilityDescription, aiModel);
    }

    public Long getRecommendationId() { return recommendationId; }
    public Customer getCustomer() { return customer; }
    public InsuranceProduct getInsuranceProduct() { return insuranceProduct; }
    public String getCustomerGoal() { return customerGoal; }
    public Integer getCustomerAge() { return customerAge; }
    public String getRecommendationReason() { return recommendationReason; }
    public String getSuitabilityDescription() { return suitabilityDescription; }
    public String getAiModel() { return aiModel; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
