package com.healthdekho.policy.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PolicyNumberGeneratorTest {

    private final PolicyNumberGenerator generator = new PolicyNumberGenerator();

    @Test
    void shouldGeneratePolicyNumberWithinTrainerColumnLength() {
        String result = generator.generatePolicyNumber();

        assertTrue(result.matches("HDP-\\d{4}-[A-F0-9]{12}"));
        assertTrue(result.length() <= 40);
    }

    @Test
    void shouldGenerateDifferentNumbersForSeparatePolicies() {
        String first = generator.generatePolicyNumber();
        String second = generator.generatePolicyNumber();

        assertNotEquals(first, second);
    }
}
