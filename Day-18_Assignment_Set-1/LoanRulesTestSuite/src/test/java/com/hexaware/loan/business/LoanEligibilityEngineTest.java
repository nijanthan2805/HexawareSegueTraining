package com.hexaware.loan.business;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class LoanEligibilityEngineTest {
    private LoanEligibilityEngine engine;
    private Applicant validApplicant;

    @BeforeEach
    void setUp() {
        engine = new LoanEligibilityEngine();
        validApplicant = applicant(30, "50000", "20000", 750, "salaried", 1);
    }

    @AfterEach
    void tearDown() {
        engine = null;
        validApplicant = null;
    }

    private Applicant applicant(int age, String income, String emi, int score,
                                String employment, int loans) {
        return new Applicant("Arun Kumar", age, new BigDecimal(income),
                new BigDecimal(emi), score, employment, loans);
    }

    @Test
    @Tag("smoke")
    @DisplayName("Eligible applicant receives a premium loan")
    void eligibleApplicantGetsPremiumLoan() {
        LoanDecision result = engine.evaluate(validApplicant);
        assertAll(
                () -> assertTrue(result.isEligible()),
                () -> assertEquals("Premium Loan", result.getLoanType()),
                () -> assertEquals(new BigDecimal("9.00"), result.getInterestRate())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("Minimum allowed age is accepted")
    void minimumAgeIsAccepted() {
        assertTrue(engine.evaluate(applicant(21, "50000", "10000", 700,
                "salaried", 0)).isEligible());
    }

    @Test
    @Tag("regression")
    @DisplayName("Maximum allowed age is accepted")
    void maximumAgeIsAccepted() {
        assertTrue(engine.evaluate(applicant(60, "50000", "10000", 700,
                "salaried", 0)).isEligible());
    }

    @ParameterizedTest
    @ValueSource(ints = {20, 61, 65})
    @Tag("regression")
    @DisplayName("Age outside allowed range is rejected")
    void ageOutsideRangeIsRejected(int age) {
        assertFalse(engine.evaluate(applicant(age, "50000", "10000", 750,
                "salaried", 0)).isEligible());
    }

    @Test
    @Tag("regression")
    @DisplayName("EMI exactly equal to 40 percent is accepted")
    void emiAtFortyPercentIsAccepted() {
        assertTrue(engine.evaluate(applicant(30, "50000", "20000", 700,
                "salaried", 0)).isEligible());
    }

    @Test
    @Tag("regression")
    @DisplayName("EMI above 40 percent is rejected")
    void emiAboveFortyPercentIsRejected() {
        LoanDecision result = engine.evaluate(applicant(30, "50000", "20001",
                750, "salaried", 0));
        assertFalse(result.isEligible());
        assertTrue(result.getMessage().contains("40%"));
    }

    @Test
    @Tag("regression")
    @DisplayName("Credit score below 650 is not eligible")
    void scoreBelowMinimumIsRejected() {
        assertFalse(engine.evaluate(applicant(30, "50000", "10000", 649,
                "salaried", 0)).isEligible());
    }

    @ParameterizedTest
    @CsvSource({
            "650, Basic Loan, 13.00",
            "699, Basic Loan, 13.00",
            "700, Standard Loan, 11.00",
            "749, Standard Loan, 11.00",
            "750, Premium Loan, 9.00",
            "900, Premium Loan, 9.00"
    })
    @Tag("regression")
    @DisplayName("Credit score selects the correct loan band")
    void creditScoreSelectsLoanBand(int score, String loanType, String rate) {
        LoanDecision result = engine.evaluate(applicant(30, "50000", "10000",
                score, "salaried", 0));
        assertAll(
                () -> assertTrue(result.isEligible()),
                () -> assertEquals(loanType, result.getLoanType()),
                () -> assertEquals(new BigDecimal(rate), result.getInterestRate())
        );
    }

    @ParameterizedTest
    @MethodSource("validEmploymentTypes")
    @Tag("regression")
    @DisplayName("Both supported employment types are accepted")
    void supportedEmploymentIsAccepted(String employment) {
        assertTrue(engine.evaluate(applicant(30, "50000", "10000", 700,
                employment, 0)).isEligible());
    }

    static Stream<String> validEmploymentTypes() {
        return Stream.of("salaried", "self-employed");
    }

    @Test
    @Tag("regression")
    @DisplayName("Unsupported employment type is rejected")
    void unsupportedEmploymentIsRejected() {
        assertFalse(engine.evaluate(applicant(30, "50000", "10000", 700,
                "unemployed", 0)).isEligible());
    }

    @Test
    @Tag("regression")
    @DisplayName("Two existing loans are accepted")
    void twoExistingLoansAreAccepted() {
        assertTrue(engine.evaluate(applicant(30, "50000", "10000", 700,
                "salaried", 2)).isEligible());
    }

    @Test
    @Tag("regression")
    @DisplayName("More than two existing loans are rejected")
    void moreThanTwoLoansAreRejected() {
        assertFalse(engine.evaluate(applicant(30, "50000", "10000", 700,
                "salaried", 3)).isEligible());
    }

    @Test
    @Tag("regression")
    @DisplayName("Null applicant throws invalid input exception")
    void nullApplicantThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> engine.evaluate(null));
    }

    @ParameterizedTest
    @CsvSource({
            "'', 30, 50000, 10000, 750, salaried, 0",
            "Arun, 30, 0, 0, 750, salaried, 0",
            "Arun, 30, 50000, -1, 750, salaried, 0",
            "Arun, 30, 50000, 10000, 299, salaried, 0",
            "Arun, 30, 50000, 10000, 901, salaried, 0",
            "Arun, 30, 50000, 10000, 750, salaried, -1"
    })
    @Tag("regression")
    @DisplayName("Invalid applicant fields throw an exception")
    void invalidApplicantFieldsThrowException(String name, int age, int income,
                                              int emi, int score, String employment,
                                              int loans) {
        Applicant invalid = new Applicant(name, age, BigDecimal.valueOf(income),
                BigDecimal.valueOf(emi), score, employment, loans);
        assertThrows(IllegalArgumentException.class, () -> engine.evaluate(invalid));
    }

    @Test
    @Tag("smoke")
    @DisplayName("Zero existing EMI is accepted")
    void zeroEmiIsAccepted() {
        assertTrue(engine.evaluate(applicant(30, "50000", "0", 750,
                "salaried", 0)).isEligible());
    }

    @Test
    @Disabled("Demonstration of a disabled test; enable after the bank defines a new loan policy.")
    @DisplayName("Future policy test intentionally disabled")
    void futurePolicyTest() {
        assertTrue(false);
    }
}
