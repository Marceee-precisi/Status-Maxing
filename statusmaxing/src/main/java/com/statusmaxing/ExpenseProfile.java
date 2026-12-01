package com.statusmaxing;
/** Immutable monthly budget snapshot; housing is included in expenses. */
public final class ExpenseProfile {
    public final double income, expenses, savings, debt, housing;
    public ExpenseProfile(double income,double expenses,double savings,double debt,double housing){
        for(double v:new double[]{income,expenses,debt,housing})if(!Double.isFinite(v)||v<0)throw new IllegalArgumentException("Amounts must be finite and nonnegative.");
        if(!Double.isFinite(savings))throw new IllegalArgumentException("Invalid savings balance.");
        if(housing>expenses)throw new IllegalArgumentException("Housing must be included in total expenses.");
        this.income=income;this.expenses=expenses;this.savings=savings;this.debt=debt;this.housing=housing;
    }
    public double cashFlow(){return income-expenses;}
}
