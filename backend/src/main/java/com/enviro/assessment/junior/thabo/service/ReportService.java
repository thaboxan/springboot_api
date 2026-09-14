package com.enviro.assessment.junior.thabo.service;

import com.enviro.assessment.junior.thabo.dto.WithdrawalResponseDto;
import com.enviro.assessment.junior.thabo.entity.WithdrawalStatus;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {

    private final WithdrawalService withdrawalService;

    public ReportService(WithdrawalService withdrawalService) {
        this.withdrawalService = withdrawalService;
    }

    public byte[] exportWithdrawalsCsv(Long investorId, Long productId, WithdrawalStatus status,
                                        LocalDateTime from, LocalDateTime to) {
        List<WithdrawalResponseDto> withdrawals = withdrawalService.getWithdrawals(investorId, productId, status, from, to);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(out, true, StandardCharsets.UTF_8)) {
            writer.println("Withdrawal ID,Investor,Product,Amount,Balance Before,Balance After,Status,Request Date,Notes");
            for (WithdrawalResponseDto w : withdrawals) {
                writer.println(String.join(",",
                        String.valueOf(w.id()),
                        escape(w.investorName()),
                        escape(w.productName()),
                        w.amount().toPlainString(),
                        w.balanceBefore().toPlainString(),
                        w.balanceAfter().toPlainString(),
                        w.status().name(),
                        w.requestDate().toString(),
                        escape(w.notes())
                ));
            }
        }
        return out.toByteArray();
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
