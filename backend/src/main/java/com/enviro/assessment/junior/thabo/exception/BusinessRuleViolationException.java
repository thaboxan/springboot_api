package com.enviro.assessment.junior.thabo.exception;

/**
 * Raised when a withdrawal request violates a business rule
 * (age restriction, insufficient balance, or the 90% cap).
 */
public class BusinessRuleViolationException extends RuntimeException {
    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
