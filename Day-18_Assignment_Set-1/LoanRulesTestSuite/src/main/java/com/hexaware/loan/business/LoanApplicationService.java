package com.hexaware.loan.business;

public class LoanApplicationService {
    private final LoanEligibilityEngine engine;
    private final LoanApplicationRepository repository;

    public LoanApplicationService(LoanEligibilityEngine engine,
                                  LoanApplicationRepository repository) {
        this.engine = engine;
        this.repository = repository;
    }

    public LoanDecision process(Applicant applicant) {
        LoanDecision decision = engine.evaluate(applicant);
        if (decision.isEligible()) {
            repository.saveDecision(applicant, decision);
        }
        return decision;
    }
}
