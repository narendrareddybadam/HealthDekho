package com.healthdekho.policy.service;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Generates a policy number without relying on a database sequence.
 * The trainer-provided RDS schema defines identity columns for primary keys
 * but does not define policy_number_seq or any other sequence object.
 */
@Component
public class PolicyNumberGenerator {

    public String generatePolicyNumber() {
        int currentYear = LocalDate.now().getYear();
        String uniqueSuffix = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase(java.util.Locale.ROOT);

        // Fits the trainer's customer_policies.policy_number VARCHAR(40).
        return String.format("HDP-%d-%s", currentYear, uniqueSuffix);
    }
}
