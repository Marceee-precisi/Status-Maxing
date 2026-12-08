package com.statusmaxing;

/**
 * Represents a financial life goal with a cost and timeline.
 */
public class GoalItem {
    private String goalName;
    private double targetCost;
    private int targetTimelineMonths;

    /**
     * Creates a goal with a name, target cost, and timeline.
     
     * @param goalName name of the goal
     * @param targetCost target monetary cost
     * @param targetTimelineMonths target timeline in months
     */
    public GoalItem(String goalName, double targetCost, int targetTimelineMonths) {
        if (targetCost < 0) {
            throw new IllegalArgumentException("Target cost cannot be negative.");
        }
        if (targetTimelineMonths < 0) {
            throw new IllegalArgumentException("Target timeline cannot be negative.");
        }
        this.goalName = goalName;
        this.targetCost = targetCost;
        this.targetTimelineMonths = targetTimelineMonths;
    }

    /**
     * Returns the goal name.
     * @return goal name
     */
    public String getGoalName() {
        return goalName;
    }

    /**
     * Returns the target cost.
     * @return target cost
     */
    public double getTargetCost() {
        return targetCost;
    }

    /**
     * Returns the target timeline months.
     * @return target timeline months
     */
    public int getTargetTimelineMonths() {
        return targetTimelineMonths;
    }
}
