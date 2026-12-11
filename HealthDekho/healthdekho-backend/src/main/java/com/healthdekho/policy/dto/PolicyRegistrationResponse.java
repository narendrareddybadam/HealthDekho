
package com.healthdekho.policy.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyRegistrationResponse(
        String policyNumber,
        String policyName,
        String policyType,
        Integer policyTermMonths,
        LocalDate startDate,
        LocalDate maturityDate,
        String premiumFrequency,
        BigDecimal premiumAmount,
        BigDecimal sumInsured,
        BigDecimal totalPremiumPayable,
        Integer installmentCount,
        String policyStatus
) {
}
