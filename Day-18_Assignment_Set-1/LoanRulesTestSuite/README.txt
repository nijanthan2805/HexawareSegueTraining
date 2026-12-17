DAY 18 – LOAN RULES TEST SUITE

Requirements:
- JDK 21 or later
- Maven 3.9+
- Internet connection on first Maven build to download JUnit, Mockito and JaCoCo

Commands:
mvn test
mvn clean verify

The second command runs tests, creates the JaCoCo HTML report and checks that
the business package line coverage is at least 90%.

Open target/site/jacoco/index.html to view coverage.

Project package:
com.hexaware.loan.business

The implementation uses the Day 11 loan rules and their credit-score bands.
