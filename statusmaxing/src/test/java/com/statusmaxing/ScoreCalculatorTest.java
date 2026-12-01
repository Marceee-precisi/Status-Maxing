package com.statusmaxing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ScoreCalculatorTest {

    private final ScoreCalculator calculator =
        new ScoreCalculator();

    @Test
    void calculatesExampleStatusScore() {
        User user = new User("Alex", 24, "Male", 170, 70);
        FinancialProfile profile =
            new FinancialProfile(3800, 16500, 2000);

        assertEquals(716,
            calculator.computeStatusScore(user, profile));
    }

    @Test
    void calculatesMaximumScore() {
        User user = new User("Alex", 24, "Male", 160, 70);
        FinancialProfile profile =
            new FinancialProfile(5000, 100000, 0);

        assertEquals(1000,
            calculator.computeStatusScore(user, profile));
    }

    @Test
    void handlesBMIOutsideReferenceRange() {
        FinancialProfile profile =
            new FinancialProfile(5000, 50000, 0);

        User lower = new User("Alex", 24, "Male", 110, 70);
        User higher = new User("Alex", 24, "Male", 250, 70);

        assertTrue(calculator.computeStatusScore(lower, profile)
            < 1000);
        assertTrue(calculator.computeStatusScore(higher, profile)
            < 1000);
    }

    @Test
    void handlesDebtWithoutIncome() {
        User user = new User("Alex", 24, "Male", 160, 70);

        assertEquals(250, calculator.computeStatusScore(
            user, new FinancialProfile(0, 0, 10000)));

        assertEquals(600, calculator.computeStatusScore(
            user, new FinancialProfile(0, 0, 0)));
    }

    @Test
    void calculatesGoalReadiness() {
        FinancialProfile profile =
            new FinancialProfile(3800, 16500, 2000);

        GoalItem goal = new GoalItem("House", 60000, 60);

        assertEquals(68.97,
            calculator.calculateGoalProbability(profile, goal, 500),
            0.01);
    }

    @Test
    void handlesFullyFundedGoal() {
        FinancialProfile profile =
            new FinancialProfile(3000, 10000, 0);

        GoalItem goal = new GoalItem("Car", 5000, 12);

        assertEquals(100,
            calculator.calculateGoalProbability(profile, goal, 0),
            0.01);
    }

    @Test
    void handlesNoMonthlySavings() {
        FinancialProfile profile =
            new FinancialProfile(3000, 0, 0);

        GoalItem goal = new GoalItem("Car", 5000, 12);

        assertEquals(0,
            calculator.calculateGoalProbability(profile, goal, 0),
            0.01);
    }

    @Test
    void appliesHighDebtPenalty() {
        FinancialProfile profile =
            new FinancialProfile(1000, 0, 10000);

        GoalItem goal = new GoalItem("Car", 12000, 12);

        assertEquals(90,
            calculator.calculateGoalProbability(profile, goal, 1000),
            0.01);
    }
}
