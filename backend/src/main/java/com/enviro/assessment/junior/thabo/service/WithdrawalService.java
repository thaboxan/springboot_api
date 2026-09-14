package com.enviro.assessment.junior.thabo.service;

import com.enviro.assessment.junior.thabo.dto.WithdrawalRequestDto;
import com.enviro.assessment.junior.thabo.dto.WithdrawalResponseDto;
import com.enviro.assessment.junior.thabo.entity.Investor;
import com.enviro.assessment.junior.thabo.entity.Product;
import com.enviro.assessment.junior.thabo.entity.Withdrawal;
import com.enviro.assessment.junior.thabo.entity.WithdrawalStatus;
import com.enviro.assessment.junior.thabo.exception.BusinessRuleViolationException;
import com.enviro.assessment.junior.thabo.exception.ResourceNotFoundException;
import com.enviro.assessment.junior.thabo.repository.ProductRepository;
import com.enviro.assessment.junior.thabo.repository.WithdrawalRepository;
import com.enviro.assessment.junior.thabo.repository.WithdrawalSpecifications;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class WithdrawalService {

    private static final int MINIMUM_RETIREMENT_AGE = 65;
    private static final BigDecimal MAX_WITHDRAWAL_RATIO = new BigDecimal("0.90");

    private final WithdrawalRepository withdrawalRepository;
    private final ProductRepository productRepository;

    public WithdrawalService(WithdrawalRepository withdrawalRepository, ProductRepository productRepository) {
        this.withdrawalRepository = withdrawalRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public WithdrawalResponseDto createWithdrawal(WithdrawalRequestDto request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.productId()));

        Investor investor = product.getInvestor();
        BigDecimal amount = request.amount();
        BigDecimal balance = product.getBalance();

        // Rule 1: retirement withdrawals only allowed if investor age > 65
        if (product.getProductType().isRetirementProduct() && investor.getAge() <= MINIMUM_RETIREMENT_AGE) {
            throw new BusinessRuleViolationException(
                    "Retirement withdrawals are only allowed for investors older than " + MINIMUM_RETIREMENT_AGE +
                            ". Investor age is " + investor.getAge() + ".");
        }

        // Rule 2: withdrawal must not exceed available balance
        if (amount.compareTo(balance) > 0) {
            throw new BusinessRuleViolationException(
                    "Withdrawal amount (" + amount + ") exceeds available balance (" + balance + ").");
        }

        // Rule 3: withdrawal must not exceed 90% of balance
        BigDecimal maxAllowed = balance.multiply(MAX_WITHDRAWAL_RATIO).setScale(2, RoundingMode.HALF_UP);
        if (amount.compareTo(maxAllowed) > 0) {
            throw new BusinessRuleViolationException(
                    "Withdrawal amount (" + amount + ") exceeds the maximum allowed of 90% of balance (" + maxAllowed + ").");
        }

        BigDecimal balanceAfter = balance.subtract(amount);
        product.setBalance(balanceAfter);
        productRepository.save(product);

        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setProduct(product);
        withdrawal.setAmount(amount);
        withdrawal.setBalanceBefore(balance);
        withdrawal.setBalanceAfter(balanceAfter);
        withdrawal.setStatus(WithdrawalStatus.APPROVED);
        withdrawal.setRequestDate(LocalDateTime.now());
        withdrawal.setNotes(request.notes());

        Withdrawal saved = withdrawalRepository.save(withdrawal);
        return toResponseDto(saved);
    }

    @Transactional(readOnly = true)
    public List<WithdrawalResponseDto> getWithdrawals(Long investorId, Long productId, WithdrawalStatus status,
                                                        LocalDateTime from, LocalDateTime to) {
        Specification<Withdrawal> spec = Specification
                .where(WithdrawalSpecifications.investorIdEquals(investorId))
                .and(WithdrawalSpecifications.productIdEquals(productId))
                .and(WithdrawalSpecifications.statusEquals(status))
                .and(WithdrawalSpecifications.requestDateFrom(from))
                .and(WithdrawalSpecifications.requestDateTo(to));

        return withdrawalRepository.findAll(spec).stream()
                .map(this::toResponseDto)
                .toList();
    }

    private WithdrawalResponseDto toResponseDto(Withdrawal withdrawal) {
        Product product = withdrawal.getProduct();
        Investor investor = product.getInvestor();
        return new WithdrawalResponseDto(
                withdrawal.getId(),
                investor.getId(),
                investor.getFullName(),
                product.getId(),
                product.getProductName(),
                withdrawal.getAmount(),
                withdrawal.getBalanceBefore(),
                withdrawal.getBalanceAfter(),
                withdrawal.getStatus(),
                withdrawal.getRequestDate(),
                withdrawal.getNotes()
        );
    }
}
