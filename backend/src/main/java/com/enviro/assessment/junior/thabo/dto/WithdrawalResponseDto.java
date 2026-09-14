package com.enviro.assessment.junior.thabo.dto;

import com.enviro.assessment.junior.thabo.entity.WithdrawalStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WithdrawalResponseDto(
        Long id,
        Long investorId,
        String investorName,
        Long productId,
        String productName,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        WithdrawalStatus status,
        LocalDateTime requestDate,
        String notes
) {
}
