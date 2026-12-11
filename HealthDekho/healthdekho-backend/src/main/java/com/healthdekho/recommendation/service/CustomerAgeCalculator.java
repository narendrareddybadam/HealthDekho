
package com.healthdekho.recommendation.service;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

@Component
public class CustomerAgeCalculator {

    private final Clock clock;

    public CustomerAgeCalculator() {
        this(Clock.systemDefaultZone());
    }

    // Constructor also allows a fixed Clock in unit tests.
    CustomerAgeCalculator(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    public int calculateAge(LocalDate dateOfBirth) {

        Objects.requireNonNull(dateOfBirth, "Date of birth is required");

        LocalDate today = LocalDate.now(clock);

        if (dateOfBirth.isAfter(today)) {
            throw new IllegalArgumentException(
                    "Date of birth cannot be in the future"
            );
        }

        return Period.between(dateOfBirth, today).getYears();
    }
}
