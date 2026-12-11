
package com.healthdekho.recommendation.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerAgeCalculatorTest {

    private CustomerAgeCalculator ageCalculator;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(
                Instant.parse("2026-11-25T00:00:00Z"),
                ZoneOffset.UTC
        );

        ageCalculator = new CustomerAgeCalculator(fixedClock);
    }

    @Test
    void shouldCalculateAgeCorrectly() {

        LocalDate dob = LocalDate.of(2000, 11, 15);

        int age = ageCalculator.calculateAge(dob);

        assertEquals(26, age);
    }

    @Test
    void shouldNotIncreaseAgeBeforeBirthday() {

        LocalDate dob = LocalDate.of(2000, 12, 15);

        int age = ageCalculator.calculateAge(dob);

        assertEquals(25, age);
    }

    @Test
    void shouldCalculateAgeWhenBirthdayIsToday() {

        LocalDate dob = LocalDate.of(2000, 11, 25);

        int age = ageCalculator.calculateAge(dob);

        assertEquals(26, age);
    }

    @Test
    void shouldRejectFutureDateOfBirth() {

        LocalDate futureDob = LocalDate.of(2027, 1, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> ageCalculator.calculateAge(futureDob)
        );
    }

    @Test
    void shouldRejectNullDateOfBirth() {

        assertThrows(
                NullPointerException.class,
                () -> ageCalculator.calculateAge(null)
        );
    }
}
