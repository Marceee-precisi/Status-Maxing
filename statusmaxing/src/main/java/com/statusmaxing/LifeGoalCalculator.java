package com.statusmaxing;

/**
 * Calculates financial readiness for marriage
 * and raising children.
 */
public class LifeGoalCalculator {
    /** Creates the life milestone calculator. */
    public LifeGoalCalculator() {}


    /**
     * Calculates wedding savings progress as a percentage.
     
     * @param savings available savings
     * @param weddingCost estimated wedding cost
     * @return readiness percentage
     */
    public double calculateWeddingReadiness(double savings,
                                            double weddingCost) {
        return calculateReadiness(savings, weddingCost);
    }

    /**
     * Calculates the annual cost of raising a child.
     
     * @param monthlyCost monthly child-related cost
     * @return annual cost
     */
    public double calculateAnnualChildCost(double monthlyCost) {
        validateAmount(monthlyCost);
        return monthlyCost * 12;
    }

    /**
     * Calculates monthly child-related expenses.
     
     * @param annualCost annual child-related cost
     * @return monthly cost
     */
    public double calculateMonthlyChildCost(double annualCost) {
        validateAmount(annualCost);
        return annualCost / 12;
    }

    /**
     * Calculates savings progress toward a child expense goal.
     
     * @param savings available savings
     * @param annualCost annual child-related cost
     * @return readiness percentage
     */
    public double calculateChildReadiness(double savings,
                                          double annualCost) {
        return calculateReadiness(savings, annualCost);
    }

    /**
     * Calculates the remaining amount needed for a goal.
     
     * @param savings available savings
     * @param targetCost target monetary cost
     * @return remaining monetary cost
     */
    public double calculateRemainingCost(double savings,
                                         double targetCost) {
        validateAmount(savings);
        validateAmount(targetCost);

        return Math.max(0, targetCost - savings);
    }

    /**
     * Estimates the number of months required to fund a goal.
     
     * @param savings available savings
     * @param targetCost target monetary cost
     * @param monthlyContribution monthly savings contribution
     * @return months required, or positive infinity if no contribution is made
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
