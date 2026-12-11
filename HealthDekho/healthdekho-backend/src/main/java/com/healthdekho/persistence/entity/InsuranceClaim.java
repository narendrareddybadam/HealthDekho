package com.healthdekho.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

/** Maps the trainer-provided insurance_claims table. */
@Entity
@Table(
    name = "insurance_claims",
    uniqueConstraints = @UniqueConstraint(
        name = "insurance_claims_claim_number_key",
        columnNames = "claim_number"
    )
)
public class InsuranceClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "claim_id")
    private Long claimId;

    @NotBlank
    @Column(name = "claim_number", nullable = false, length = 50)
    private String claimNumber;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private CustomerPolicy customerPolicy;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull
    @Column(name = "claim_date", nullable = false)
    private LocalDate claimDate;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(name = "claim_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal claimAmount;

    @NotBlank
    @Column(name = "claim_description", nullable = false, columnDefinition = "TEXT")
    private String claimDescription;

    @Column(name = "documents_attached")
    private Boolean documentsAttached = false;

    @Column(name = "document_status", length = 30)
    private String documentStatus = "PENDING";

    @Column(name = "premium_compliance_status", length = 30)
    private String premiumComplianceStatus = "PENDING";

    @Column(name = "ai_assessment_summary", columnDefinition = "TEXT")
    private String aiAssessmentSummary;

    @Column(name = "claim_status", length = 30)
    private String claimStatus = "SUBMITTED";

    @Column(name = "decision_reason", columnDefinition = "TEXT")
    private String decisionReason;

    @Column(name = "approver_id", length = 100)
    private String approverId;

    @Column(name = "decision_timestamp")
    private LocalDateTime decisionTimestamp;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    protected InsuranceClaim() {
        // Required by JPA.
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getClaimId() { return claimId; }
    public String getClaimNumber() { return claimNumber; }
    public CustomerPolicy getCustomerPolicy() { return customerPolicy; }
    public Customer getCustomer() { return customer; }
    public LocalDate getClaimDate() { return claimDate; }
    public BigDecimal getClaimAmount() { return claimAmount; }
    public String getClaimDescription() { return claimDescription; }
    public Boolean getDocumentsAttached() { return documentsAttached; }
    public String getDocumentStatus() { return documentStatus; }
    public String getPremiumComplianceStatus() { return premiumComplianceStatus; }
    public String getAiAssessmentSummary() { return aiAssessmentSummary; }
    public String getClaimStatus() { return claimStatus; }
    public String getDecisionReason() { return decisionReason; }
    public String getApproverId() { return approverId; }
    public LocalDateTime getDecisionTimestamp() { return decisionTimestamp; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
