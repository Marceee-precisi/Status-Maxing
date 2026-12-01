package com.statusmaxing;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AffordabilityCalculatorTest {
    final AffordabilityCalculator c=new AffordabilityCalculator();
    final ExpenseProfile b=new ExpenseProfile(6000,2500,100000,0,1200);
    @Test void cashFlow(){assertEquals(3500,b.cashFlow(),.01);}
    @Test void housingReplacement(){ExpenseProfile a=c.apply(b,new AffordabilityCalculator.Goal(10000,1500,300,50000,5,360,true));assertEquals(3100,a.expenses,.01);assertEquals(90000,a.savings,.01);assertEquals(50000,a.debt,.01);}
    @Test void expensiveGoal(){assertEquals(0,c.readiness(b,new AffordabilityCalculator.Goal(100,5000,0,10000,5,60,false)),.01);}
    @Test void projection(){assertEquals(142000,c.project(b,6000,2500,12,java.util.Collections.emptyList()).savings,.01);}
    @Test void loanEnds(){ExpenseProfile a=new ExpenseProfile(6000,2600,100000,200,1200);ExpenseProfile f=c.project(a,6000,2600,3,java.util.Collections.singletonList(new AffordabilityCalculator.Goal(0,100,0,200,0,2,false)));assertEquals(0,f.debt,.01);assertEquals(2500,f.expenses,.01);}
    @Test void deficit(){ExpenseProfile f=c.project(new ExpenseProfile(100,200,0,0,0),100,200,2,java.util.Collections.emptyList());assertEquals(-200,f.savings,.01);assertEquals(0,f.debt,.01);}
    @Test void invalidHousing(){assertThrows(IllegalArgumentException.class,()->new ExpenseProfile(1,2,3,4,5));}
    @Test void rank(){assertEquals("FINAL BOSS",AffordabilityCalculator.rank(800));}
    @Test void modestSavingsNotBoss(){assertEquals("GRINDING",AffordabilityCalculator.rank(c.score(new ExpenseProfile(4000,0,18000,0,0),100)));}
    @Test void wealthyBoss(){assertEquals("FINAL BOSS",AffordabilityCalculator.rank(c.score(new ExpenseProfile(12000,3000,300000,0,1000),100)));}
    @Test void negativePurchase(){ExpenseProfile a=c.apply(new ExpenseProfile(4000,1500,2000,0,0),new AffordabilityCalculator.Goal(6000,475,350,24000,7,60,false));assertEquals(-4000,a.savings,.01);assertEquals(2325,a.expenses,.01);assertEquals("BROKE NPC",AffordabilityCalculator.rank(c.score(a,100)));}
    @Test void childMonthly(){ExpenseProfile a=c.apply(b,new AffordabilityCalculator.Goal(29325.0/4,0,29325.0/12,0,0,0,false));assertEquals(4943.75,a.expenses,.01);}
    @Test void undoPreservesEdits(){ExpenseProfile a=c.apply(b,new AffordabilityCalculator.Goal(6000,475,350,24000,7,60,false));ExpenseProfile edited=new ExpenseProfile(7000,a.expenses+100,a.savings+500,a.debt,a.housing);ExpenseProfile u=c.undo(edited,b,a);assertEquals(7000,u.income,.01);assertEquals(2600,u.expenses,.01);assertEquals(100500,u.savings,.01);assertEquals(0,u.debt,.01);}
}
