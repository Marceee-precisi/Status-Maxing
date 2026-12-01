package com.statusmaxing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FinancialProfileTest {

    @Test
    void calculatesNetWorth() {
        FinancialProfile profile =
            new FinancialProfile(3800, 16500, 2000);

        assertEquals(14500, profile.calculateNetWorth(), 0.01);
    }

    @Test
    void evaluatesAllFinancialTiers() {
        assertEquals("BROKE NPC",
            new FinancialProfile(3000, 0, 1000)
                .evaluateFinancialStanding());

        assertEquals("SIDE QUEST",
            new FinancialProfile(3000, 5000, 0)
                .evaluateFinancialStanding());

        assertEquals("GRINDING",
            new FinancialProfile(3000, 10000, 0)
                .evaluateFinancialStanding());

        assertEquals("HIGH ROLLER",
            new FinancialProfile(3000, 50000, 0)
                .evaluateFinancialStanding());

        assertEquals("FINAL BOSS",
            new FinancialProfile(3000, 250000, 0)
                .evaluateFinancialStanding());
    }

    @Test
    void checksMilestoneAffordability() {
        FinancialProfile profile =
            new FinancialProfile(3000, 5000, 0);

        assertTrue(profile.canAffordMilestone(5000));
        assertFalse(profile.canAffordMilestone(6000));

        assertThrows(IllegalArgumentException.class,
            () -> profile.canAffordMilestone(-1));
    }

    @Test
    void updatesFinancialInformation() {
        FinancialProfile profile =
            new FinancialProfile(3000, 5000, 1000);

        profile.setMonthlyIncome(4000);
        profile.setSavings(8000);
        profile.setTotalDebt(500);

        assertEquals(4000, profile.getMonthlyIncome(), 0.01);
        assertEquals(8000, profile.getSavings(), 0.01);
        assertEquals(500, profile.getTotalDebt(), 0.01);
    }

    @Test
    void rejectsNegativeValues() {
        assertThrows(IllegalArgumentException.class,
            () -> new FinancialProfile(-1, 0, 0));
        assertThrows(IllegalArgumentException.class,
            () -> new FinancialProfile(0, -1, 0));
        assertThrows(IllegalArgumentException.class,
            () -> new FinancialProfile(0, 0, -1));

        FinancialProfile profile =
            new FinancialProfile(3000, 5000, 1000);

        assertThrows(IllegalArgumentException.class,
            () -> profile.setMonthlyIncome(-1));
        assertThrows(IllegalArgumentException.class,
            () -> profile.setSavings(-1));
        assertThrows(IllegalArgumentException.class,
            () -> profile.setTotalDebt(-1));
    }
}
