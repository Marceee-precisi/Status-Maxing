package com.statusmaxing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LifeGoalCalculatorTest {

    private final LifeGoalCalculator calculator =
            new LifeGoalCalculator();

    @Test
    void testWeddingReadiness() {
        assertEquals(50,
            calculator.calculateWeddingReadiness(17100, 34200), 0.01);
    }

    @Test
    void testWeddingFullyFunded() {
        assertEquals(100,
            calculator.calculateWeddingReadiness(40000, 34200), 0.01);
    }

    @Test
    void testChildAnnualCost() {
        assertEquals(18000,
            calculator.calculateAnnualChildCost(1500), 0.01);
    }

    @Test
    void testChildMonthlyCost() {
        assertEquals(2443.75,
            calculator.calculateMonthlyChildCost(29325), 0.01);
    }

    @Test
    void testChildReadiness() {
        assertEquals(50,
            calculator.calculateChildReadiness(9000, 18000), 0.01);
    }

    @Test
    void testRemainingCost() {
        assertEquals(17700,
            calculator.calculateRemainingCost(16500, 34200), 0.01);
    }

    @Test
    void testRemainingCostFullyFunded() {
        assertEquals(0,
            calculator.calculateRemainingCost(40000, 34200), 0.01);
    }

    @Test
    void testMonthsToGoal() {
        assertEquals(20,
            calculator.calculateMonthsToGoal(10000, 20000, 500), 0.01);
    }

    @Test
    void testAlreadyFundedGoal() {
        assertEquals(0,
            calculator.calculateMonthsToGoal(30000, 20000, 500), 0.01);
    }

    @Test
    void testZeroSavingsContribution() {
        assertEquals(Double.POSITIVE_INFINITY,
            calculator.calculateMonthsToGoal(10000, 20000, 0));
    }

    @Test
    void testNegativeWeddingBudget() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateWeddingReadiness(10000, -1));
    }

    @Test
    void testNegativeChildCost() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateAnnualChildCost(-500));
    }
}
