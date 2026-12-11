
package com.healthdekho.policy.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InstallmentPreviewResponse(
        Integer installmentNumber,
        LocalDate dueDate,
        LocalDate gracePeriodEndDate,
        BigDecimal scheduledAmount
) {
}
