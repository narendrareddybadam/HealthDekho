
package com.healthdekho;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BCryptHashGeneratorTest {

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    @Test
    void generateAndVerifyCustomerPasswords() {

        // Customer 1001
        String aaravPassword = "Aarav@HD2026";
        String aaravHash = encoder.encode(aaravPassword);

        System.out.println("\n========== AARAV ==========");
        System.out.println("Generated BCrypt Hash: " + aaravHash);
        System.out.println("Password Match: "
                + encoder.matches(aaravPassword, aaravHash));

        assertTrue(encoder.matches(aaravPassword, aaravHash));

        // Customer 1002
        String meeraPassword = "Meera@HD2026";
        String meeraHash = encoder.encode(meeraPassword);

        System.out.println("\n========== MEERA ==========");
        System.out.println("Generated BCrypt Hash: " + meeraHash);
        System.out.println("Password Match: "
                + encoder.matches(meeraPassword, meeraHash));

        assertTrue(encoder.matches(meeraPassword, meeraHash));

        // Customer 1003
        String rohanPassword = "Rohan@HD2026";
        String rohanHash = encoder.encode(rohanPassword);

        System.out.println("\n========== ROHAN ==========");
        System.out.println("Generated BCrypt Hash: " + rohanHash);
        System.out.println("Password Match: "
                + encoder.matches(rohanPassword, rohanHash));

        assertTrue(encoder.matches(rohanPassword, rohanHash));

        System.out.println("\nAll BCrypt generation tests passed!");
    }

    @Test
    void verifyAaravPasswordAgainstDatabaseHash() {

        String password = "Aarav@HD2026";

        // Paste the exact hash currently stored for customer 1001.
        String storedHash =
                "$2a$10$WRXvR8lTQ54hx9H2UvRhbe/nRbltv6dkjWicX827RSY7dOknjyWJC";

        boolean result = encoder.matches(password, storedHash);

        System.out.println("\n========== DATABASE HASH VERIFICATION ==========");
        System.out.println("Customer: aarav.sharma@example.com");
        System.out.println("Password Match: " + result);

        assertTrue(result,
                "The password does not match the stored database hash.");
    }
}
