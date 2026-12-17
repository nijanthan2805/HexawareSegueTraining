package com.hexaware.loan.business;

import java.math.BigDecimal;

public class Applicant {
    private final String name;
    private final int age;
    private final BigDecimal monthlyIncome;
    private final BigDecimal existingEmi;
    private final int creditScore;
    private final String employmentType;
    private final int existingLoans;

    public Applicant(String name, int age, BigDecimal monthlyIncome,
                     BigDecimal existingEmi, int creditScore,
                     String employmentType, int existingLoans) {
        this.name = name;
        this.age = age;
        this.monthlyIncome = monthlyIncome;
        this.existingEmi = existingEmi;
        this.creditScore = creditScore;
        this.employmentType = employmentType;
        this.existingLoans = existingLoans;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public BigDecimal getMonthlyIncome() { return monthlyIncome; }
    public BigDecimal getExistingEmi() { return existingEmi; }
    public int getCreditScore() { return creditScore; }
    public String getEmploymentType() { return employmentType; }
    public int getExistingLoans() { return existingLoans; }
}
