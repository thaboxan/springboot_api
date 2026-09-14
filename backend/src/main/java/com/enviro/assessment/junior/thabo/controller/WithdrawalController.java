package com.enviro.assessment.junior.thabo.controller;

import com.enviro.assessment.junior.thabo.dto.WithdrawalRequestDto;
import com.enviro.assessment.junior.thabo.dto.WithdrawalResponseDto;
import com.enviro.assessment.junior.thabo.entity.WithdrawalStatus;
import com.enviro.assessment.junior.thabo.service.WithdrawalService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/withdrawals")
public class WithdrawalController {

    private final WithdrawalService withdrawalService;

    public WithdrawalController(WithdrawalService withdrawalService) {
        this.withdrawalService = withdrawalService;
    }

    @PostMapping
    public ResponseEntity<WithdrawalResponseDto> createWithdrawal(@Valid @RequestBody WithdrawalRequestDto request) {
        WithdrawalResponseDto response = withdrawalService.createWithdrawal(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<WithdrawalResponseDto> getWithdrawals(
            @RequestParam(required = false) Long investorId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) WithdrawalStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return withdrawalService.getWithdrawals(investorId, productId, status, from, to);
    }
}
