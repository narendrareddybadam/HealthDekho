
package com.healthdekho.policy.validation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.InsuranceProduct;

import org.springframework.stereotype.Component;

@Component
public class PolicyRegistrationValidator {

    /**
     * Validates customer information and insurance product details.
     */
    public void validateCustomerAndProduct(
            Customer customer,
            InsuranceProduct product) {

        // Customer validation
        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer information is required");
        }

        if (customer.getDateOfBirth() == null) {
            throw new IllegalArgumentException(
                    "Customer date of birth is required");
        }

        if (customer.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Customer date of birth cannot be in the future");
        }

        // Product validation
        if (product == null) {
            throw new IllegalArgumentException(
                    "Insurance product is required");
        }

        if (product.getTermMonths() == null
                || product.getTermMonths() <= 0) {
            throw new IllegalArgumentException(
                    "Policy term must be positive");
        }

        if (!isPositive(product.getPremiumAmount())) {
            throw new IllegalArgumentException(
                    "Premium amount must be positive");
        }

        if (!isPositive(product.getSumInsured())) {
            throw new IllegalArgumentException(
                    "Sum insured must be positive");
        }

        // Product entry-age configuration validation
        if (product.getMinEntryAge() == null
                || product.getMaxEntryAge() == null) {
            throw new IllegalArgumentException(
                    "Product entry age limits are required");
        }

        if (product.getMinEntryAge() < 0
                || product.getMaxEntryAge() < product.getMinEntryAge()) {
            throw new IllegalArgumentException(
                    "Product entry age limits are invalid");
        }
    }

    /**
     * Validates policy start and maturity dates.
     */
    public void validatePolicyDates(
            LocalDate startDate,
            LocalDate maturityDate) {

        if (startDate == null) {
            throw new IllegalArgumentException(
                    "Policy start date is required");
        }

        if (maturityDate == null) {
            throw new IllegalArgumentException(
                    "Policy maturity date is required");
        }

        if (!maturityDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "Policy maturity date must be after the start date");
        }
    }

    /**
     * Validates customer age using the policy start date.
     *
     * Minimum and maximum entry ages are inclusive.
     */
    public void validateAgeEligibility(
            Customer customer,
            InsuranceProduct product,
            LocalDate policyStartDate) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer information is required");
        }

        if (product == null) {
            throw new IllegalArgumentException(
                    "Insurance product is required");
        }

        if (customer.getDateOfBirth() == null) {
            throw new IllegalArgumentException(
                    "Customer date of birth is required");
        }

        if (policyStartDate == null) {
            throw new IllegalArgumentException(
                    "Policy start date is required for age validation");
        }

        if (customer.getDateOfBirth().isAfter(policyStartDate)) {
            throw new IllegalArgumentException(
                    "Customer date of birth cannot be after the policy start date");
        }

        int customerAge = Period.between(
                customer.getDateOfBirth(),
                policyStartDate
        ).getYears();

        if (customerAge < product.getMinEntryAge()
                || customerAge > product.getMaxEntryAge()) {

            throw new IllegalArgumentException(
                    "Customer age " + customerAge
                    + " is not eligible for this insurance product. "
                    + "Eligible age range is "
                    + product.getMinEntryAge() + " to "
                    + product.getMaxEntryAge() + " years.");
        }
    }

    /**
     * Checks whether a monetary amount is greater than zero.
     */
    private boolean isPositive(BigDecimal amount) {
        return amount != null
                && amount.compareTo(BigDecimal.ZERO) > 0;
    }
}
