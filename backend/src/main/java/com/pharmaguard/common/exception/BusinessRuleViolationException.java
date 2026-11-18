package com.pharmaguard.common.exception;

/**
 * Thrown when an operation violates critical pharmacy business rules or regulatory compliance
 * (e.g., attempting to dispense a recalled batch, expired stock, or dispensing without verified prescription).
 */
public class BusinessRuleViolationException extends RuntimeException {

    private final String ruleCode;

    public BusinessRuleViolationException(String message) {
        super(message);
        this.ruleCode = "BUSINESS_RULE_VIOLATION";
    }

    public BusinessRuleViolationException(String ruleCode, String message) {
        super(message);
        this.ruleCode = ruleCode;
    }

    public String getRuleCode() {
        return ruleCode;
    }
}
