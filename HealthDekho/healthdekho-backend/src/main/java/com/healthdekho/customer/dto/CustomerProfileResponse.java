
package com.healthdekho.customer.dto;

import java.time.LocalDate;

public record CustomerProfileResponse(
        String fullName,
        String email,
        LocalDate dateOfBirth,
        String phone
) {
}
