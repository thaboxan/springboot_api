package com.enviro.assessment.junior.thabo.service;

import com.enviro.assessment.junior.thabo.dto.PortfolioDto;
import com.enviro.assessment.junior.thabo.entity.Investor;
import com.enviro.assessment.junior.thabo.entity.Product;
import com.enviro.assessment.junior.thabo.entity.ProductType;
import com.enviro.assessment.junior.thabo.exception.ResourceNotFoundException;
import com.enviro.assessment.junior.thabo.repository.InvestorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {

    @Mock
    private InvestorRepository investorRepository;

    @Test
    void getPortfolio_returnsInvestorAndProducts() {
        PortfolioService portfolioService = new PortfolioService(investorRepository);

        Investor investor = new Investor();
        investor.setId(1L);
        investor.setFullName("John Retiree");
        investor.setEmail("john@example.com");
        investor.setDateOfBirth(LocalDate.of(1955, 3, 15));

        Product product = new Product();
        product.setId(10L);
        product.setInvestor(investor);
        product.setProductName("Retirement Annuity Fund");
        product.setProductType(ProductType.RETIREMENT_ANNUITY);
        product.setBalance(new BigDecimal("750000.00"));
        investor.setProducts(List.of(product));

        when(investorRepository.findById(1L)).thenReturn(Optional.of(investor));

        PortfolioDto portfolio = portfolioService.getPortfolio(1L);

        assertThat(portfolio.investor().fullName()).isEqualTo("John Retiree");
        assertThat(portfolio.products()).hasSize(1);
        assertThat(portfolio.products().get(0).retirementProduct()).isTrue();
    }

    @Test
    void getPortfolio_throwsWhenInvestorNotFound() {
        PortfolioService portfolioService = new PortfolioService(investorRepository);
        when(investorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> portfolioService.getPortfolio(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
