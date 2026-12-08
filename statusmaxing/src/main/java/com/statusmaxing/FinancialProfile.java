package com.statusmaxing;

/**
 * Stores a player's income, savings, and outstanding debt.
 */
public class FinancialProfile {
    private double monthlyIncome;
    private double savings;
    private double totalDebt;

    /**
     * Creates a financial profile with nonnegative monetary values.
     
     * @param monthlyIncome monthly income
     * @param savings available savings
     * @param totalDebt outstanding debt
     */
    public FinancialProfile(double monthlyIncome, double savings, double totalDebt) {
        if (monthlyIncome < 0 || savings < 0 || totalDebt < 0) {
            throw new IllegalArgumentException("Money values cannot be negative.");
        }
        this.monthlyIncome = monthlyIncome;
        this.savings = savings;
        this.totalDebt = totalDebt;
    }

    /**
     * Calculates savings minus outstanding debt.
     * @return current net worth
     */
    public double calculateNetWorth() {
        return savings - totalDebt;
    }

    /**
     * Determines the player's financial tier based on net worth.
     * @return financial tier
     */
    public String evaluateFinancialStanding() {
        double netWorth = calculateNetWorth();
        if (netWorth < 0) {
            return "BROKE NPC";
        }
        if (netWorth < 10000) {
            return "SIDE QUEST";
        }
        if (netWorth < 50000) {
            return "GRINDING";
        }
        if (netWorth < 250000) {
            return "HIGH ROLLER";
        }
        return "FINAL BOSS";
    }

    /**
     * Checks whether savings can cover a milestone cost.
     * @param cost milestone cost
     * @return true if sufficient savings are available
     */
    public boolean canAffordMilestone(double cost) {
        if (cost < 0) {
            throw new IllegalArgumentException("Cost cannot be negative.");
        }
        return savings >= cost;
    }

    /**
     * Returns the monthly income.
     * @return monthly income
     */
    public double getMonthlyIncome() {
        return monthlyIncome;
    }

    /**
     * Updates the monthly income.
     * @param monthlyIncome monthly income
     */
    public void setMonthlyIncome(double monthlyIncome) {
        if (monthlyIncome < 0) {
            throw new IllegalArgumentException("Monthly income cannot be negative.");
        }
        this.monthlyIncome = monthlyIncome;
    }

    /**
     * Returns the savings.
     * @return savings
     */
    public double getSavings() {
        return savings;
    }

    /**
     * Updates the savings.
     * @param savings available savings
     */
    public void setSavings(double savings) {
        if (savings < 0) {
            throw new IllegalArgumentException("Savings cannot be negative.");
        }
        this.savings = savings;
    }

    /**
     * Returns the total debt.
     * @return total debt
     */
    public double getTotalDebt() {
        return totalDebt;
    }

    /**
     * Updates the total debt.
     * @param totalDebt outstanding debt
     */
    public void setTotalDebt(double totalDebt) {
        if (totalDebt < 0) {
            throw new IllegalArgumentException("Total debt cannot be negative.");
        }
        this.totalDebt = totalDebt;
    }
}
