package com.enviro.assessment.junior.thabo.dto;

import java.time.LocalDate;

public record InvestorDto(
        Long id,
        String fullName,
        String email,
        LocalDate dateOfBirth,
        int age
) {
}
