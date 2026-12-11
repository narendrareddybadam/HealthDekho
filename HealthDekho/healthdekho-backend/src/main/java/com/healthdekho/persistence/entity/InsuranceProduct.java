
package com.healthdekho.persistence.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Entity
@Table(name = "insurance_products")
public class InsuranceProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @NotBlank
    @Column(name = "product_code", nullable = false, unique = true, length = 30)
    private String productCode;

    @NotBlank
    @Column(name = "policy_name", nullable = false, length = 150)
    private String policyName;

    @NotBlank
    @Column(name = "policy_type", nullable = false, length = 50)
    private String policyType;

    @NotNull
    @Min(1)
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

    @Min(0)
    @Column(name = "min_entry_age")
    private Integer minEntryAge = 18;

    @Min(0)
    @Max(150)
    @Column(name = "max_entry_age")
    private Integer maxEntryAge = 65;

    @Column(name = "active")
    private Boolean active = true;

    protected InsuranceProduct() {
        // Required by JPA
    }

    // Getters

    public Long getProductId() {
        return productId;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getPolicyName() {
        return policyName;
    }

    public String getPolicyType() {
        return policyType;
    }

    /** Trainer schema stores policy duration in years. Kept for existing API compatibility. */
    public Integer getTermMonths() {
        return policyTermYears == null ? null : Math.multiplyExact(policyTermYears, 12);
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

    public Integer getMinEntryAge() {
        return minEntryAge;
    }

    public Integer getMaxEntryAge() {
        return maxEntryAge;
    }

    public Boolean getActive() {
        return active;
    }
}
