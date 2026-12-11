
package com.healthdekho.search.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CustomerPolicySearchResponse(
        String policyIdentifier,
        String customerName,
        LocalDate dateOfBirth,
        String policyName,
        String policyType,
        LocalDate policyStartDate,
        LocalDate policyMaturityDate,
        BigDecimal totalPremiumPayable,
        String premiumPaymentStatus,
        BigDecimal totalPremiumPaid,
        BigDecimal remainingPremium
) {
}
