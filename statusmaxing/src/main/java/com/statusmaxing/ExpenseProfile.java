package com.statusmaxing;
/** Immutable monthly budget snapshot; housing is included in expenses. */
public final class ExpenseProfile {
    /** Monthly income, expenses, savings, debt and housing amounts. */
    public final double income, expenses, savings, debt, housing;
    /**
     * Creates an immutable budget snapshot with housing included in expenses.
     * @param income monthly income
     * @param expenses total monthly expenses
     * @param savings available savings
     * @param debt outstanding debt balance
     * @param housing monthly housing expenses
     */
    public ExpenseProfile(double income,double expenses,double savings,double debt,double housing){
        for(double v:new double[]{income,expenses,debt,housing})if(!Double.isFinite(v)||v<0)throw new IllegalArgumentException("Amounts must be finite and nonnegative.");
        if(!Double.isFinite(savings))throw new IllegalArgumentException("Invalid savings balance.");
        if(housing>expenses)throw new IllegalArgumentException("Housing must be included in total expenses.");
        this.income=income;this.expenses=expenses;this.savings=savings;this.debt=debt;this.housing=housing;
    }
    /**
     * Calculates monthly income minus monthly expenses.
     * @return monthly cash flow
     */
    public double cashFlow(){return income-expenses;}
}
