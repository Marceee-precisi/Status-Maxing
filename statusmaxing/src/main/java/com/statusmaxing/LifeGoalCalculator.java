package com.statusmaxing;

/**
 * Calculates financial readiness for marriage
 * and raising children.
 */
public class LifeGoalCalculator {

    /**
     * Calculates wedding savings progress as a percentage.
     */
    public double calculateWeddingReadiness(double savings,
                                            double weddingCost) {
        return calculateReadiness(savings, weddingCost);
    }

    /**
     * Calculates the annual cost of raising a child.
     */
    public double calculateAnnualChildCost(double monthlyCost) {
        validateAmount(monthlyCost);
        return monthlyCost * 12;
    }

    /**
     * Calculates monthly child-related expenses.
     */
    public double calculateMonthlyChildCost(double annualCost) {
        validateAmount(annualCost);
        return annualCost / 12;
    }

    /**
     * Calculates savings progress toward a child expense goal.
     */
    public double calculateChildReadiness(double savings,
                                          double annualCost) {
        return calculateReadiness(savings, annualCost);
    }

    /**
     * Calculates the remaining amount needed for a goal.
     */
    public double calculateRemainingCost(double savings,
                                         double targetCost) {
        validateAmount(savings);
        validateAmount(targetCost);

        return Math.max(0, targetCost - savings);
    }

    /**
     * Estimates the number of months required to fund a goal.
     */
    public double calculateMonthsToGoal(double savings,
                                        double targetCost,
                                        double monthlyContribution) {
        validateAmount(monthlyContribution);

        double remaining = calculateRemainingCost(
                savings, targetCost);

        if (remaining == 0) {
            return 0;
        }

        if (monthlyContribution == 0) {
            return Double.POSITIVE_INFINITY;
        }

        return Math.ceil(remaining / monthlyContribution);
    }

    private double calculateReadiness(double savings,
                                      double targetCost) {
        validateAmount(savings);
        validateAmount(targetCost);

        if (targetCost == 0) {
            return 100;
        }

        return Math.min(100, savings / targetCost * 100);
    }

    private void validateAmount(double amount) {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException(
                    "Amount must be finite and non-negative");
        }
    }
}
