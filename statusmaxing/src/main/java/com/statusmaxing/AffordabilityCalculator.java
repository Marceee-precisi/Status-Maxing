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
        return 100*Math.min(cash,flow);
    }
    public ExpenseProfile apply(ExpenseProfile b,Goal g){
        double monthly=g.payment+g.running;
        return new ExpenseProfile(b.income,b.expenses+monthly-(g.replacesHousing?b.housing:0),Math.max(0,b.savings-g.upfront),b.debt+g.principal,g.replacesHousing?monthly:b.housing);
    }
    public int score(ExpenseProfile b,double health){
        double reserve=b.expenses==0?(b.savings>0?1:0):clamp(b.savings/(6*b.expenses));
        double flow=b.income==0?0:clamp(b.cashFlow()/(b.income*.3));
        double debt=b.debt==0?1:b.income==0?0:clamp(1-b.debt/(b.income*12*5));
        return (int)Math.round(300*reserve+300*flow+200*debt+200*clamp(health/100));
    }
    public static String rank(int score){return score<200?"BROKE NPC":score<400?"SIDE QUEST":score<600?"GRINDING":score<800?"HIGH ROLLER":"FINAL BOSS";}
    public ExpenseProfile project(ExpenseProfile b,double income,double expenses,int months,Collection<Goal> goals){
        if(months<1||months>600)throw new IllegalArgumentException("Invalid timeline.");
        double tracked=0;for(Goal g:goals)tracked+=g.payment;
        if(expenses<tracked)throw new IllegalArgumentException("Expenses must cover tracked loan payments.");
        double[] balances=new double[goals.size()];Goal[] list=goals.toArray(new Goal[0]);for(int j=0;j<list.length;j++)balances[j]=list[j].principal;
        double cash=b.savings,debt=b.debt,housing=Math.min(b.housing,expenses);
        for(int t=0;t<months;t++){
            double cost=expenses-tracked;
            for(int j=0;j<list.length;j++){Goal g=list[j];if(balances[j]>0){double interest=balances[j]*g.rate/1200;double paid=Math.min(g.payment,balances[j]+interest);double principal=Math.max(0,paid-interest);balances[j]=Math.max(0,balances[j]-principal);debt=Math.max(0,debt-principal);cost+=paid;}}
            cash+=income-cost;if(cash<0){debt-=cash;cash=0;}
        }
        double future=expenses-tracked;for(int j=0;j<list.length;j++){if(balances[j]>0.01)future+=list[j].payment;else if(list[j].replacesHousing)housing=Math.max(0,housing-list[j].payment);}
        return new ExpenseProfile(income,future,cash,debt,Math.min(housing,future));
    }
}
