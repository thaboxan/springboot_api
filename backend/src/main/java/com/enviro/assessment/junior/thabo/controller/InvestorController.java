package com.enviro.assessment.junior.thabo.controller;

import com.enviro.assessment.junior.thabo.dto.InvestorDto;
import com.enviro.assessment.junior.thabo.dto.PortfolioDto;
import com.enviro.assessment.junior.thabo.service.PortfolioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/investors")
public class InvestorController {

    private final PortfolioService portfolioService;

    public InvestorController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping
    public List<InvestorDto> getAllInvestors() {
        return portfolioService.getAllInvestors();
    }

    @GetMapping("/{id}/portfolio")
    public PortfolioDto getPortfolio(@PathVariable Long id) {
        return portfolioService.getPortfolio(id);
    }
}
