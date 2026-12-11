
package com.healthdekho.persistence.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(
    name = "customer_policies",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_customer_policy_product",
            columnNames = {"customer_id", "product_id"}
        )
    }
)
public class CustomerPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    private Long policyId;

    @NotBlank
    @Column(name = "policy_number", nullable = false, unique = true, length = 40)
    private String policyNumber;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private InsuranceProduct insuranceProduct;

    @NotNull
    @Column(name = "policy_start_date", nullable = false)
    private LocalDate startDate;

    @NotNull
    @Column(name = "policy_maturity_date", nullable = false)
    private LocalDate maturityDate;

    @NotNull
    @Column(name = "policy_term_years", nullable = false)
    private Integer policyTermYears;

    @NotBlank
    @Column(name = "premium_frequency", nullable = false, length = 20)
    private String premiumFrequency;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Column(name = "premium_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal premiumAmount;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Column(name = "sum_insured", nullable = false, precision = 15, scale = 2)
    private BigDecimal sumInsured;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Column(name = "total_premium_payable", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalPremiumPayable;

    @NotBlank
    @Column(name = "policy_status", length = 20)
    private String status = "ACTIVE";

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Required by JPA
    protected CustomerPolicy() {
    }

    // Constructor used by the policy registration service
    public CustomerPolicy(
            String policyNumber,
            Customer customer,
            InsuranceProduct insuranceProduct,
            LocalDate startDate,
            LocalDate maturityDate,
            Integer policyTermYears,
            String premiumFrequency,
            BigDecimal premiumAmount,
            BigDecimal sumInsured,
            BigDecimal totalPremiumPayable) {

        this.policyNumber = policyNumber;
        this.customer = customer;
        this.insuranceProduct = insuranceProduct;
        this.startDate = startDate;
        this.maturityDate = maturityDate;
        this.policyTermYears = policyTermYears;
        this.premiumFrequency = premiumFrequency;
        this.premiumAmount = premiumAmount;
        this.sumInsured = sumInsured;
        this.totalPremiumPayable = totalPremiumPayable;
        this.status = "ACTIVE";
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getPolicyId() {
        return policyId;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public InsuranceProduct getInsuranceProduct() {
        return insuranceProduct;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public Integer getPolicyTermYears() {
        return policyTermYears;
    }

    public String getPremiumFrequency() {
        return premiumFrequency;
    }

    public BigDecimal getPremiumAmount() {
        return premiumAmount;
    }

    public BigDecimal getSumInsured() {
        return sumInsured;
    }

    public BigDecimal getTotalPremiumPayable() {
        return totalPremiumPayable;
    }

    public String getStatus() {
        return status;
    }

    /**
     * Retained for source compatibility. The trainer schema does not define
     * FULLY_PAID as a policy_status; payment completion is derived from installments.
     */
    @Deprecated
    public void markFullyPaid() {
        // Deliberately do not change policy_status.
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
