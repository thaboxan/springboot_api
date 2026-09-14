package com.enviro.assessment.junior.thabo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    @GetMapping
    public Map<String, Object> getApiIndex() {
        return Map.of(
                "name", "Enviro365 Withdrawals API",
                "endpoints", List.of(
                        "GET /api/investors",
                        "GET /api/investors/{id}/portfolio",
                        "GET /api/withdrawals",
                        "POST /api/withdrawals",
                        "GET /api/reports/withdrawals/csv"
                )
        );
    }
}