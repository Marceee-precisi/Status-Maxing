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
    public int score(ExpenseProfile b,double health){
        double reserve=clamp(b.savings/Math.max(18000,6*b.expenses));
        double flow=b.income==0?0:clamp(b.cashFlow()/Math.max(5000,b.income*.3));
        double debt=b.debt==0?1:b.income==0?0:clamp(1-b.debt/(b.income*12*5));
        double wealth=clamp((b.savings-b.debt)/250000);
        int raw=(int)Math.round(200*reserve+200*flow+150*debt+150*clamp(health/100)+300*wealth);
        double net=b.savings-b.debt;
        // A deficit reduces points according to the share of savings lost in a year.
        double deficit=Math.max(0,-b.cashFlow());
        int penalty=(int)Math.round(100*clamp(12*deficit/Math.max(1,b.savings)));
        int cap=net<2000?199:net<15000?399:net<100000||b.cashFlow()<2000?599:
                net<250000||b.cashFlow()<5000||b.income*12<100000||b.savings<6*b.expenses?799:1000;
        return Math.max(0,Math.min(raw-penalty,cap));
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
