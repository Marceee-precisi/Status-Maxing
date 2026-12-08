package com.statusmaxing;

/**
 * Calculates adult BMI reference ranges and
 * BMI-based game scores.
 */
public class HealthGoalCalculator {
    /** Creates the BMI-based game health calculator. */
    public HealthGoalCalculator() {}


    private static final double MIN_BMI = 18.5;
    private static final double MAX_BMI = 24.9;
    private static final double BMI_FACTOR = 703.0;

    /**
     * Calculates the lower reference weight in pounds.
     
     * @param heightInches height in inches
     * @return reference weight in pounds
     */
    public double calculateMinimumHealthyWeight(double heightInches) {
        validateHeight(heightInches);

        return MIN_BMI * heightInches * heightInches / BMI_FACTOR;
    }

    /**
     * Calculates the upper reference weight in pounds.
     
     * @param heightInches height in inches
     * @return reference weight in pounds
     */
    public double calculateMaximumHealthyWeight(double heightInches) {
        validateHeight(heightInches);

        return MAX_BMI * heightInches * heightInches / BMI_FACTOR;
    }

    /**
     * Checks whether BMI is within the reference range.
     
     * @param bmi body mass index
     * @return true if BMI is within the reference range
     */
    public boolean isHealthyBMI(double bmi) {
        validateBMI(bmi);

        return bmi >= MIN_BMI && bmi <= MAX_BMI;
    }

    /**
     * Calculates the distance from the reference BMI range.
     
     * @param bmi body mass index
     * @return nonnegative BMI distance
     */
    public double calculateBMIDistance(double bmi) {
        validateBMI(bmi);

        if (bmi < MIN_BMI) {
            return MIN_BMI - bmi;
        }

        if (bmi > MAX_BMI) {
            return bmi - MAX_BMI;
        }

        return 0;
    }

    /**
     * Calculates a custom game score from zero to 100.
     
     * @param bmi body mass index
     * @return game health score from zero to 100
     */
    public double calculateHealthScore(double bmi) {
        double distance = calculateBMIDistance(bmi);

        return Math.max(0, 100 - distance * 10);
    }

    /**
     * Calculates the game score for an adult user.
     
     * @param user player profile
     * @return game health score from zero to 100
     */
    public double calculateHealthScore(User user) {
        if (user == null || user.getAge() < 20) {
            throw new IllegalArgumentException(
                    "An adult user aged 20 or older is required");
        }

        return calculateHealthScore(user.calculateBMI());
    }

    private void validateHeight(double height) {
        if (!Double.isFinite(height) || height <= 0) {
            throw new IllegalArgumentException("Invalid height");
        }
    }

    private void validateBMI(double bmi) {
        if (!Double.isFinite(bmi) || bmi <= 0) {
            throw new IllegalArgumentException("Invalid BMI");
        }
    }
}
