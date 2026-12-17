package com.hexaware.loan.business;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoanApplicationServiceTest {
    private LoanEligibilityEngine engine;
    private LoanApplicationRepository repository;
    private LoanApplicationService service;

    @BeforeEach
    void setUp() {
        engine = new LoanEligibilityEngine();
        repository = mock(LoanApplicationRepository.class);
        service = new LoanApplicationService(engine, repository);
    }

    @Test
    @DisplayName("Eligible decision is saved through repository")
    void eligibleDecisionIsSaved() {
        Applicant applicant = new Applicant("Priya", 29, new BigDecimal("60000"),
                new BigDecimal("10000"), 760, "salaried", 1);

        LoanDecision decision = service.process(applicant);

        assertTrue(decision.isEligible());
        verify(repository, times(1)).saveDecision(eq(applicant), any(LoanDecision.class));
    }

    @Test
    @DisplayName("Rejected decision is not saved")
    void rejectedDecisionIsNotSaved() {
        Applicant applicant = new Applicant("Kumar", 19, new BigDecimal("60000"),
                new BigDecimal("10000"), 760, "salaried", 1);

        LoanDecision decision = service.process(applicant);

        assertFalse(decision.isEligible());
        verify(repository, never()).saveDecision(any(), any());
    }

    @Test
    @DisplayName("Service returns the engine decision")
    void serviceReturnsEngineDecision() {
        LoanApplicationRepository repo = mock(LoanApplicationRepository.class);
        LoanEligibilityEngine mockedEngine = mock(LoanEligibilityEngine.class);
        LoanDecision expected = new LoanDecision(false, "Rejected", "No loan", BigDecimal.ZERO);
        Applicant applicant = new Applicant("Meena", 30, new BigDecimal("40000"),
                new BigDecimal("5000"), 620, "salaried", 0);
        when(mockedEngine.evaluate(applicant)).thenReturn(expected);

        LoanApplicationService testService = new LoanApplicationService(mockedEngine, repo);

        assertSame(expected, testService.process(applicant));
        verify(mockedEngine).evaluate(applicant);
        verifyNoInteractions(repo);
    }
}
