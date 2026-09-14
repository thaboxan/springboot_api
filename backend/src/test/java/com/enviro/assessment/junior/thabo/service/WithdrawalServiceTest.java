package com.enviro.assessment.junior.thabo.service;

import com.enviro.assessment.junior.thabo.dto.WithdrawalRequestDto;
import com.enviro.assessment.junior.thabo.dto.WithdrawalResponseDto;
import com.enviro.assessment.junior.thabo.entity.Investor;
import com.enviro.assessment.junior.thabo.entity.Product;
import com.enviro.assessment.junior.thabo.entity.ProductType;
import com.enviro.assessment.junior.thabo.exception.BusinessRuleViolationException;
import com.enviro.assessment.junior.thabo.exception.ResourceNotFoundException;
import com.enviro.assessment.junior.thabo.repository.ProductRepository;
import com.enviro.assessment.junior.thabo.repository.WithdrawalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WithdrawalServiceTest {

    @Mock
    private WithdrawalRepository withdrawalRepository;

    @Mock
    private ProductRepository productRepository;

    private WithdrawalService withdrawalService;

    @BeforeEach
    void setUp() {
        withdrawalService = new WithdrawalService(withdrawalRepository, productRepository);
    }

    private Investor investorWithAge(int age) {
        Investor investor = new Investor();
        investor.setId(1L);
        investor.setFullName("Test Investor");
        investor.setEmail("test@example.com");
        investor.setDateOfBirth(LocalDate.now().minus(Period.ofYears(age)).minusDays(1));
        return investor;
    }

    private Product productFor(Investor investor, ProductType type, BigDecimal balance) {
        Product product = new Product();
        product.setId(10L);
        product.setInvestor(investor);
        product.setProductName("Test Product");
        product.setProductType(type);
        product.setBalance(balance);
        return product;
    }

    @Test
    void createWithdrawal_succeedsWhenWithinLimitsAndAgeRuleSatisfied() {
        Investor investor = investorWithAge(70);
        Product product = productFor(investor, ProductType.RETIREMENT_ANNUITY, new BigDecimal("100000.00"));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(withdrawalRepository.save(any())).thenAnswer(invocation -> {
            var w = invocation.getArgument(0, com.enviro.assessment.junior.thabo.entity.Withdrawal.class);
            w.setId(99L);
            return w;
        });

        WithdrawalResponseDto response = withdrawalService.createWithdrawal(
                new WithdrawalRequestDto(10L, new BigDecimal("50000.00"), "planned withdrawal"));

        assertThat(response.id()).isEqualTo(99L);
        assertThat(response.balanceAfter()).isEqualByComparingTo("50000.00");
        verify(productRepository).save(product);
        assertThat(product.getBalance()).isEqualByComparingTo("50000.00");
    }

    @Test
    void createWithdrawal_rejectsRetirementWithdrawalWhenAgeNotAbove65() {
        Investor investor = investorWithAge(40);
        Product product = productFor(investor, ProductType.RETIREMENT_ANNUITY, new BigDecimal("100000.00"));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> withdrawalService.createWithdrawal(
                new WithdrawalRequestDto(10L, new BigDecimal("1000.00"), null)))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("65");

        verify(withdrawalRepository, never()).save(any());
    }

    @Test
    void createWithdrawal_rejectsWhenAmountExceedsBalance() {
        Investor investor = investorWithAge(70);
        Product product = productFor(investor, ProductType.UNIT_TRUST, new BigDecimal("1000.00"));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> withdrawalService.createWithdrawal(
                new WithdrawalRequestDto(10L, new BigDecimal("1500.00"), null)))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("exceeds available balance");
    }

    @Test
    void createWithdrawal_rejectsWhenAmountExceedsNinetyPercentOfBalance() {
        Investor investor = investorWithAge(70);
        Product product = productFor(investor, ProductType.UNIT_TRUST, new BigDecimal("1000.00"));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> withdrawalService.createWithdrawal(
                new WithdrawalRequestDto(10L, new BigDecimal("950.00"), null)))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("90%");
    }

    @Test
    void createWithdrawal_throwsWhenProductNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> withdrawalService.createWithdrawal(
                new WithdrawalRequestDto(99L, new BigDecimal("100.00"), null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
