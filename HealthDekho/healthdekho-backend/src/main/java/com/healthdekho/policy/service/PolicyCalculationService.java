
package com.healthdekho.policy.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.healthdekho.persistence.entity.InsuranceProduct;

import org.springframework.stereotype.Service;

@Service
public class PolicyCalculationService {

    /**
     * Calculates all policy details required during registration.
     */
    public PolicyCalculationResult calculatePolicy(
            InsuranceProduct product,
            LocalDate policyStartDate) {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Insurance product is required");
        }

        if (policyStartDate == null) {
            throw new IllegalArgumentException(
                    "Policy start date is required");
        }

        Integer termMonths = product.getTermMonths();

        if (termMonths == null || termMonths <= 0) {
            throw new IllegalArgumentException(
                    "Policy term must be positive");
        }

        BigDecimal premiumAmount = product.getPremiumAmount();

        if (premiumAmount == null
                || premiumAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Premium amount must be positive");
        }

        int frequencyInterval = getFrequencyInterval(
                product.getPremiumFrequency());

        // Term must be exactly divisible by the payment interval.
        if (termMonths % frequencyInterval != 0) {
            throw new IllegalArgumentException(
                    "Policy term must be divisible by the premium frequency");
        }

        // Calculate total number of installments.
        int installmentCount = termMonths / frequencyInterval;

        // Calculate maturity date.
        LocalDate maturityDate = policyStartDate
                .plusMonths(termMonths)
                .minusDays(1);

        // Calculate total premium payable.
        BigDecimal totalPremiumPayable = premiumAmount.multiply(
                BigDecimal.valueOf(installmentCount));

        // Generate installment due dates.
        List<LocalDate> installmentDueDates =
                generateInstallmentDueDates(
                        policyStartDate,
                        frequencyInterval,
                        installmentCount);

        return new PolicyCalculationResult(
                maturityDate,
                installmentCount,
                totalPremiumPayable,
                installmentDueDates
        );
    }

    /**
     * Returns the number of months between premium installments.
     */
    private int getFrequencyInterval(String premiumFrequency) {

        if (premiumFrequency == null
                || premiumFrequency.isBlank()) {
            throw new IllegalArgumentException(
                    "Premium frequency is required");
        }

        return switch (premiumFrequency.trim().toUpperCase()) {
            case "MONTHLY" -> 1;
            case "QUARTERLY" -> 3;
            case "HALF_YEARLY" -> 6;
            case "YEARLY" -> 12;
            default -> throw new IllegalArgumentException(
                    "Unsupported premium frequency: "
                            + premiumFrequency);
        };
    }

    /**
     * Generates installment dates using the original policy start date
     * as the anchor to avoid calendar month-end date drift.
     */
    private List<LocalDate> generateInstallmentDueDates(
            LocalDate policyStartDate,
            int frequencyInterval,
            int installmentCount) {

        List<LocalDate> dueDates = new ArrayList<>();

        for (int i = 0; i < installmentCount; i++) {

            LocalDate dueDate = policyStartDate.plusMonths(
                    (long) i * frequencyInterval);

            dueDates.add(dueDate);
        }

        return List.copyOf(dueDates);
    }

    /**
     * Holds the calculated policy information.
     */
    public record PolicyCalculationResult(
            LocalDate maturityDate,
            int installmentCount,
            BigDecimal totalPremiumPayable,
            List<LocalDate> installmentDueDates) {
    }
}
