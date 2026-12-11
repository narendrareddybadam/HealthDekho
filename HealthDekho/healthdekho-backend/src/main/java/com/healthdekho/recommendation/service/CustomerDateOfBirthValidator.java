
package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Objects;

@Component
public class CustomerDateOfBirthValidator {

    public LocalDate resolveDateOfBirth(
            Customer customer,
            InsuranceRecommendationRequest request) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null"
            );
        }

        if (request == null) {
            throw new IllegalArgumentException(
                    "Recommendation request cannot be null"
            );
        }

        LocalDate registeredDateOfBirth = customer.getDateOfBirth();

        if (registeredDateOfBirth == null) {
            throw new IllegalArgumentException(
                    "Registered customer date of birth is missing"
            );
        }

        LocalDate submittedDateOfBirth = request.dateOfBirth();

        // If the customer does not submit DOB, use the registered DOB.
        if (submittedDateOfBirth == null) {
            return registeredDateOfBirth;
        }

        // Reject a future date of birth.
        if (submittedDateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Date of birth cannot be in the future"
            );
        }

        // Submitted DOB must match the registered customer DOB.
        if (!Objects.equals(
                registeredDateOfBirth,
                submittedDateOfBirth)) {

            throw new IllegalArgumentException(
                    "Submitted date of birth does not match registered customer details"
            );
        }

        return registeredDateOfBirth;
    }
}
