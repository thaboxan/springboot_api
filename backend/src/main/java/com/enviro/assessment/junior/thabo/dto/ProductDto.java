package com.enviro.assessment.junior.thabo.dto;

import com.enviro.assessment.junior.thabo.entity.ProductType;

import java.math.BigDecimal;

public record ProductDto(
        Long id,
        String productName,
        ProductType productType,
        boolean retirementProduct,
        BigDecimal balance
) {
}
