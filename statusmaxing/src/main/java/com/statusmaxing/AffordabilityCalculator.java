package com.statusmaxing;
import java.util.Collection;
/** Rule-based game affordability and financial consequences, not lending advice. */
public final class AffordabilityCalculator {
    public static final class Goal {
        public final double upfront,payment,running,principal,rate; public final int months; public final boolean replacesHousing;
        public Goal(double upfront,double payment,double running,double principal,double rate,int months,boolean replacesHousing){
            for(double v:new double[]{upfront,payment,running,principal,rate})if(!Double.isFinite(v)||v<0)throw new IllegalArgumentException("Invalid goal cost.");
            if(months<0 || (principal>0&&months==0))throw new IllegalArgumentException("Invalid loan term.");
            this.upfront=upfront;this.payment=payment;this.running=running;this.principal=principal;this.rate=rate;this.months=months;this.replacesHousing=replacesHousing;
        }
    }
    private double clamp(double v){return Math.max(0,Math.min(1,v));}
    public double readiness(ExpenseProfile b,Goal g){
        double cost=b.expenses+g.payment+g.running-(g.replacesHousing?b.housing:0);
        double target=g.upfront+6*cost;
        double cash=target==0?1:clamp(b.savings/target);
        double flow=b.income==0?(cost==0?1:0):clamp((b.income-cost)/(b.income*.2));
        return 100*(0.4*cash+0.6*flow);
    }
    public ExpenseProfile apply(ExpenseProfile b,Goal g){
        double monthly=g.payment+g.running;
        return new ExpenseProfile(b.income,b.expenses+monthly-(g.replacesHousing?b.housing:0),b.savings-g.upfront,b.debt+g.principal,g.replacesHousing?monthly:b.housing);
    }
    /** Pays an outstanding goal loan without removing ordinary running costs. */
    public ExpenseProfile payoff(ExpenseProfile b,Goal g){
        if(g.principal<=0 || b.savings<g.principal || b.debt<g.principal || b.expenses<g.payment || (g.replacesHousing && b.housing<g.payment))
            throw new IllegalArgumentException("Payoff requires sufficient savings and an outstanding loan.");
        return new ExpenseProfile(b.income,b.expenses-g.payment,b.savings-g.principal,b.debt-g.principal,b.housing-(g.replacesHousing?g.payment:0));
    }
    /** Prepays twelve months of child expenses; no debt is removed. */
    public ExpenseProfile prepayYear(ExpenseProfile b,double monthly){
        if(!Double.isFinite(monthly)||monthly<=0||b.savings<12*monthly||b.expenses-b.housing<monthly)
            throw new IllegalArgumentException("Prepayment requires sufficient savings and included child expenses.");
        return new ExpenseProfile(b.income,b.expenses-monthly,b.savings-12*monthly,b.debt,b.housing);
    }
    public int score(ExpenseProfile b, double health) {
        return score(b, health, 0);
    }

    public int score(ExpenseProfile b, double health, double assets) {
        double cashFlow = b.income - b.expenses;
        double projectedSavings = b.savings + 12 * cashFlow;
        double projectedNetWorth = projectedSavings + assets - b.debt;

        double wealthPoints = 400 * clamp(projectedNetWorth / 250000);
        double securityPoints = 250 * clamp(
            projectedSavings / Math.max(18000, 24 * b.expenses));

        double flowPoints = 100 * clamp(
            cashFlow / Math.max(1, b.income * 0.25));

        double debtPoints = 100 * (b.debt == 0 ? 1 :
            clamp(1 - b.debt / Math.max(1, b.income * 60)));

        double healthPoints = 150 * clamp(health / 100);

        int rawScore = (int) Math.round(wealthPoints + securityPoints
            + flowPoints + debtPoints + healthPoints);

        double netWorth = b.savings + assets - b.debt;

        int cap = netWorth < 2000 ? 199 :
                  netWorth < 15000 ? 399 :
                  netWorth < 100000 ? 599 :
                  netWorth < 500000 ? 799 : 1000;

        return Math.max(0, Math.min(rawScore, cap));
    }

    public static String rank(int score){return score<200?"BROKE NPC":score<400?"SIDE QUEST":score<600?"GRINDING":score<800?"HIGH ROLLER":"FINAL BOSS";}
    /** Reverses only the financial changes caused by a decision. */
    public ExpenseProfile undo(ExpenseProfile current, ExpenseProfile before, ExpenseProfile after){
        double expenses=current.expenses-(after.expenses-before.expenses);
        double housing=current.housing-(after.housing-before.housing);
        double debt=current.debt-(after.debt-before.debt);
        return new ExpenseProfile(current.income,Math.max(0,expenses),current.savings+before.savings-after.savings,Math.max(0,debt),Math.max(0,Math.min(housing,expenses)));
    }
    public ExpenseProfile project(ExpenseProfile b,double income,double expenses,int months,Collection<Goal> goals){
        if(months<1||months>600)throw new IllegalArgumentException("Invalid timeline.");
        double tracked=0;for(Goal g:goals)tracked+=g.payment;
        if(expenses<tracked)throw new IllegalArgumentException("Expenses must cover tracked loan payments.");
        double[] balances=new double[goals.size()];Goal[] list=goals.toArray(new Goal[0]);for(int j=0;j<list.length;j++)balances[j]=list[j].principal;
        double cash=b.savings,debt=b.debt,housing=Math.min(b.housing,expenses);
        for(int t=0;t<months;t++){
            double cost=expenses-tracked;
            for(int j=0;j<list.length;j++){Goal g=list[j];if(balances[j]>0){double interest=balances[j]*g.rate/1200;double paid=Math.min(g.payment,balances[j]+interest);double principal=Math.max(0,paid-interest);balances[j]=Math.max(0,balances[j]-principal);debt=Math.max(0,debt-principal);cost+=paid;}}
            cash+=income-cost;
        }
        double future=expenses-tracked;for(int j=0;j<list.length;j++){if(balances[j]>0.01)future+=list[j].payment;else if(list[j].replacesHousing)housing=Math.max(0,housing-list[j].payment);}
        return new ExpenseProfile(income,future,cash,debt,Math.min(housing,future));
    }
}
