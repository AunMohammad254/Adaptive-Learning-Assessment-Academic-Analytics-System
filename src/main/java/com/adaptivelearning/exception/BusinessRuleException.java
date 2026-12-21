package com.adaptivelearning.exception;

public class BusinessRuleException extends AppException {
    private final String ruleId;

    public BusinessRuleException(String ruleId, String message) {
        super(message);
        this.ruleId = ruleId;
    }

    public BusinessRuleException(String message) {
        this("BR", message);
    }

    public String getRuleId() {
        return ruleId;
    }
}
