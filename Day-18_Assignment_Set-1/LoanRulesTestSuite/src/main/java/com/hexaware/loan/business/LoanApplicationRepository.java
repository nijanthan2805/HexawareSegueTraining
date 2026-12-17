package com.hexaware.loan.business;

public interface LoanApplicationRepository {
    void saveDecision(Applicant applicant, LoanDecision decision);
}
