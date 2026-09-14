package com.enviro.assessment.junior.thabo.service;

import com.enviro.assessment.junior.thabo.dto.InvestorDto;
import com.enviro.assessment.junior.thabo.dto.PortfolioDto;
import com.enviro.assessment.junior.thabo.dto.ProductDto;
import com.enviro.assessment.junior.thabo.entity.Investor;
import com.enviro.assessment.junior.thabo.entity.Product;
import com.enviro.assessment.junior.thabo.exception.ResourceNotFoundException;
import com.enviro.assessment.junior.thabo.repository.InvestorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PortfolioService {

    private final InvestorRepository investorRepository;

    public PortfolioService(InvestorRepository investorRepository) {
        this.investorRepository = investorRepository;
    }

    public List<InvestorDto> getAllInvestors() {
        return investorRepository.findAll().stream()
                .map(this::toInvestorDto)
                .toList();
    }

    public PortfolioDto getPortfolio(Long investorId) {
        Investor investor = investorRepository.findById(investorId)
                .orElseThrow(() -> new ResourceNotFoundException("Investor not found with id: " + investorId));

        List<ProductDto> products = investor.getProducts().stream()
                .map(this::toProductDto)
                .toList();

        return new PortfolioDto(toInvestorDto(investor), products);
    }

    private InvestorDto toInvestorDto(Investor investor) {
        return new InvestorDto(
                investor.getId(),
                investor.getFullName(),
                investor.getEmail(),
                investor.getDateOfBirth(),
                investor.getAge()
        );
    }

    private ProductDto toProductDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getProductName(),
                product.getProductType(),
                product.getProductType().isRetirementProduct(),
                product.getBalance()
        );
    }
}
