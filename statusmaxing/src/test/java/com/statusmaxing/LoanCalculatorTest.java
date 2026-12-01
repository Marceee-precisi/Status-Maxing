package com.statusmaxing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoanCalculatorTest {

    private final LoanCalculator calculator = new LoanCalculator();

    @Test
    void testHouseDownPayment() {
        assertEquals(80000,
            calculator.calculateDownPayment(400000, 20), 0.01);
    }

    @Test
    void testCarDownPayment() {
        assertEquals(6000,
            calculator.calculateDownPayment(30000, 20), 0.01);
    }

    @Test
    void testLoanAmount() {
        assertEquals(320000,
            calculator.calculateLoanAmount(400000, 20), 0.01);
    }

    @Test
    void testMortgageMonthlyPayment() {
        assertEquals(2022.62,
            calculator.calculateMonthlyPayment(320000, 6.5, 360), 0.01);
    }

    @Test
    void testCarMonthlyPayment() {
        assertEquals(475.23,
            calculator.calculateMonthlyPayment(24000, 7, 60), 0.01);
    }

    @Test
    void testZeroInterestLoan() {
        assertEquals(500,
            calculator.calculateMonthlyPayment(12000, 0, 24), 0.01);
    }

    @Test
    void testTotalInterest() {
        assertEquals(0,
            calculator.calculateTotalInterest(12000, 0, 24), 0.01);
    }

    @Test
    void testSavingsProgress() {
        assertEquals(50,
            calculator.calculateSavingsProgress(40000, 80000), 0.01);
    }

    @Test
    void testSavingsProgressCappedAt100() {
        assertEquals(100,
            calculator.calculateSavingsProgress(90000, 80000), 0.01);
    }

    @Test
    void testInvalidLoanDuration() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateMonthlyPayment(24000, 7, 0));
    }

    @Test
    void testInvalidDownPayment() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateDownPayment(30000, 110));
    }
}
