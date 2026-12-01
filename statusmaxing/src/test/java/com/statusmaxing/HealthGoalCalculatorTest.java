package com.statusmaxing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HealthGoalCalculatorTest {

    private final HealthGoalCalculator calculator =
            new HealthGoalCalculator();

    @Test
    void testMinimumHealthyWeight() {
        assertEquals(128.95,
            calculator.calculateMinimumHealthyWeight(70), 0.01);
    }

    @Test
    void testMaximumHealthyWeight() {
        assertEquals(173.56,
            calculator.calculateMaximumHealthyWeight(70), 0.01);
    }

    @Test
    void testHealthyBMI() {
        assertTrue(calculator.isHealthyBMI(22));
    }

    @Test
    void testUnderweightBMI() {
        assertFalse(calculator.isHealthyBMI(17));
    }

    @Test
    void testOverweightBMI() {
        assertFalse(calculator.isHealthyBMI(28));
    }

    @Test
    void testHealthyBMILowerBoundary() {
        assertTrue(calculator.isHealthyBMI(18.5));
    }

    @Test
    void testHealthyBMIUpperBoundary() {
        assertTrue(calculator.isHealthyBMI(24.9));
    }

    @Test
    void testHealthyBMIScore() {
        assertEquals(100,
            calculator.calculateHealthScore(22), 0.01);
    }

    @Test
    void testUnderweightScore() {
        assertEquals(85,
            calculator.calculateHealthScore(17), 0.01);
    }

    @Test
    void testOverweightScore() {
        assertEquals(69,
            calculator.calculateHealthScore(28), 0.01);
    }

    @Test
    void testMinimumScore() {
        assertEquals(0,
            calculator.calculateHealthScore(40), 0.01);
    }

    @Test
    void testDistanceFromHealthyBMI() {
        assertEquals(3.1,
            calculator.calculateBMIDistance(28), 0.01);
    }

    @Test
    void testInvalidHeight() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateMinimumHealthyWeight(0));
    }

    @Test
    void testInvalidBMI() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateHealthScore(-5));
    }

    @Test
    void testAdultUserHealthScore() {
        User user = new User("Player", 24, "Male", 170, 70);

        assertEquals(100,
            calculator.calculateHealthScore(user), 0.01);
    }

    @Test
    void testUnsupportedAge() {
        User user = new User("Player", 17, "Male", 150, 70);

        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateHealthScore(user));
    }
}
