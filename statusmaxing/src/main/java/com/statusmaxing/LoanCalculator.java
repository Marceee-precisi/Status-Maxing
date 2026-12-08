package com.statusmaxing;

/**
 * Calculates financing costs and savings progress
 * for house and car purchases.
 */
public class LoanCalculator {
    /** Creates the loan financing calculator. */
    public LoanCalculator() {}


    /**
     * Calculates the required down payment.
     
     * @param price purchase price
     * @param percent down payment percentage
     * @return down payment amount
     */
    public double calculateDownPayment(double price, double percent) {
        if (!Double.isFinite(price) || !Double.isFinite(percent)
                || price < 0 || percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Invalid price or percentage");
        }

        return price * percent / 100.0;
    }

    /**
     * Calculates the amount that needs to be financed.
     
     * @param price purchase price
     * @param percent down payment percentage
     * @return loan principal
     */
    public double calculateLoanAmount(double price, double percent) {
        return price - calculateDownPayment(price, percent);
    }

    /**
     * Calculates the monthly payment for a fixed-rate loan.
     
     * @param principal outstanding loan principal
     * @param annualRate annual interest rate as a percentage
     * @param months duration in months
     * @return monthly loan payment
     */
    public double calculateMonthlyPayment(double principal,
                                          double annualRate,
                                          int months) {
        if (!Double.isFinite(principal) || !Double.isFinite(annualRate)
                || principal < 0 || annualRate < 0 || months <= 0) {
            throw new IllegalArgumentException("Invalid loan parameters");
        }

        if (annualRate == 0) {
            return principal / months;
        }

        double monthlyRate = annualRate / 1200.0;

        return principal * monthlyRate /
                (1 - Math.pow(1 + monthlyRate, -months));
    }

    /**
     * Calculates the total interest paid over the loan.
     
     * @param principal outstanding loan principal
     * @param annualRate annual interest rate as a percentage
     * @param months duration in months
     * @return total interest amount
     */
    public double calculateTotalInterest(double principal,
                                         double annualRate,
                                         int months) {
        double payment = calculateMonthlyPayment(
                principal, annualRate, months);

        return Math.max(0, payment * months - principal);
    }

    /**
     * Calculates savings progress as a percentage.
     
     * @param savings available savings
     * @param target target savings amount
     * @return progress percentage from zero to 100
     */
    public double calculateSavingsProgress(double savings,
                                           double target) {
        if (!Double.isFinite(savings) || !Double.isFinite(target)
                || savings < 0 || target < 0) {
            throw new IllegalArgumentException("Invalid savings or target");
        }

        if (target == 0) {
            return 100;
        }

        return Math.min(100, savings / target * 100);
    }
}
