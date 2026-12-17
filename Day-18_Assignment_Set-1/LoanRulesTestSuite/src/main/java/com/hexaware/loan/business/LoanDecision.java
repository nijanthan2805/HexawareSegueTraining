package com.hexaware.loan.business;

import java.math.BigDecimal;

public class LoanDecision {
    private final boolean eligible;
    private final String message;
    private final String loanType;
    private final BigDecimal interestRate;

    public LoanDecision(boolean eligible, String message, String loanType,
                        BigDecimal interestRate) {
        this.eligible = eligible;
        this.message = message;
        this.loanType = loanType;
        this.interestRate = interestRate;
    }

    public boolean isEligible() { return eligible; }
    public String getMessage() { return message; }
    public String getLoanType() { return loanType; }
    public BigDecimal getInterestRate() { return interestRate; }
}
