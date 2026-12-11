
package com.healthdekho.policy.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicySearchResponse(

        String policyIdentifier,

        String customerName,

        String policyName,

        Integer policyTerm,

        LocalDate policyStartDate,

        LocalDate policyMaturityDate,

        BigDecimal totalPremiumPayable,

        BigDecimal totalPremiumPaid,

        BigDecimal totalRemainingPremiumAmount

) {
}
