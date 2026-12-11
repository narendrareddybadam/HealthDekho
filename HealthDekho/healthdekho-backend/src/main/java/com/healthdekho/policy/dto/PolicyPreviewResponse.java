
package com.healthdekho.policy.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PolicyPreviewResponse(

        // Customer information
        String customerName,
        LocalDate dateOfBirth,
        String emailAddress,
        String contactNumber,

        // Selected insurance product
        String productCode,
        String policyName,
        String policyType,
        Integer policyTermMonths,

        // Policy dates
        LocalDate startDate,
        LocalDate maturityDate,

        // Financial information
        String premiumFrequency,
        BigDecimal premiumAmount,
        BigDecimal sumInsured,
        Integer installmentCount,
        BigDecimal totalPremiumPayable,

        // Complete installment schedule
        List<InstallmentPreviewResponse> installmentSchedule

) {
}
