
package com.healthdekho.product.dto;

import java.math.BigDecimal;

public record AvailableProductResponse(

        String productCode,

        String policyName,

        String policyType,

        Integer policyTermMonths,

        BigDecimal sumInsured,

        String premiumFrequency,

        BigDecimal premiumAmount

) {
}
