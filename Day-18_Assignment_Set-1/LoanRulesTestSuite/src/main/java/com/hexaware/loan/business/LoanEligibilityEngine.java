package com.hexaware.loan.business;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;

public class LoanEligibilityEngine {
    private static final BigDecimal MAX_EMI_RATIO = new BigDecimal("0.40");
    private static final Set<String> ALLOWED_EMPLOYMENT =
            Set.of("SALARIED", "SELF-EMPLOYED");

    public LoanDecision evaluate(Applicant applicant) {
        validateApplicant(applicant);

        if (applicant.getAge() < 21 || applicant.getAge() > 60) {
            return rejected("Age must be between 21 and 60");
        }

        BigDecimal emiLimit = applicant.getMonthlyIncome().multiply(MAX_EMI_RATIO);
        if (applicant.getExistingEmi().compareTo(emiLimit) > 0) {
            return rejected("Existing EMI must not exceed 40% of monthly income");
        }

        if (applicant.getCreditScore() < 650) {
            return rejected("Credit score must be at least 650");
        }

        String employment = applicant.getEmploymentType().trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_EMPLOYMENT.contains(employment)) {
            return rejected("Employment must be salaried or self-employed");
        }

        if (applicant.getExistingLoans() > 2) {
            return rejected("Applicant cannot have more than 2 existing loans");
        }

        return approvedForCreditScore(applicant.getCreditScore());
    }

    private void validateApplicant(Applicant applicant) {
        if (applicant == null) {
            throw new IllegalArgumentException("Applicant cannot be null");
        }
        if (applicant.getName() == null || applicant.getName().isBlank()) {
            throw new IllegalArgumentException("Applicant name is required");
        }
        if (applicant.getAge() <= 0) {
            throw new IllegalArgumentException("Age must be positive");
        }
        if (applicant.getMonthlyIncome() == null
                || applicant.getMonthlyIncome().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Monthly income must be greater than zero");
        }
        if (applicant.getExistingEmi() == null
                || applicant.getExistingEmi().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Existing EMI cannot be negative");
        }
        if (applicant.getCreditScore() < 300 || applicant.getCreditScore() > 900) {
            throw new IllegalArgumentException("Credit score must be between 300 and 900");
        }
        if (applicant.getEmploymentType() == null
                || applicant.getEmploymentType().isBlank()) {
            throw new IllegalArgumentException("Employment type is required");
        }
        if (applicant.getExistingLoans() < 0) {
            throw new IllegalArgumentException("Existing loan count cannot be negative");
        }
    }

    private LoanDecision approvedForCreditScore(int score) {
        if (score >= 750) {
            return new LoanDecision(true, "Eligible", "Premium Loan",
                    new BigDecimal("9.00"));
        }
        if (score >= 700) {
            return new LoanDecision(true, "Eligible", "Standard Loan",
                    new BigDecimal("11.00"));
        }
        return new LoanDecision(true, "Eligible", "Basic Loan",
                new BigDecimal("13.00"));
    }

    private LoanDecision rejected(String reason) {
        return new LoanDecision(false, reason, "No loan", BigDecimal.ZERO);
    }
}
