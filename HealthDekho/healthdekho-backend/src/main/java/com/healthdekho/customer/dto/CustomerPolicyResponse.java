
package com.healthdekho.customer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CustomerPolicyResponse(

        String policyNumber,

        String policyName,

        String policyType,

        Integer policyTermMonths,

        LocalDate startDate,

        LocalDate maturityDate,

        String premiumFrequency,

        BigDecimal premiumAmount,

        BigDecimal sumInsured,

        String policyStatus

) {
}
