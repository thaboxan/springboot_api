package com.enviro.assessment.junior.thabo.dto;

import java.util.List;

public record PortfolioDto(
        InvestorDto investor,
        List<ProductDto> products
) {
}
