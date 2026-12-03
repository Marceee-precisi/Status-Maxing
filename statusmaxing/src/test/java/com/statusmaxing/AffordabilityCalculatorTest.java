package com.statusmaxing;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AffordabilityCalculatorTest {
    final AffordabilityCalculator c=new AffordabilityCalculator();
    final ExpenseProfile b=new ExpenseProfile(6000,2500,100000,0,1200);
    @Test void cashFlow(){assertEquals(3500,b.cashFlow(),.01);}
    @Test void housingReplacement(){ExpenseProfile a=c.apply(b,new AffordabilityCalculator.Goal(10000,1500,300,50000,5,360,true));assertEquals(3100,a.expenses,.01);assertEquals(90000,a.savings,.01);assertEquals(50000,a.debt,.01);}
    @Test void expensiveGoal(){assertEquals(40,c.readiness(b,new AffordabilityCalculator.Goal(100,5000,0,10000,5,60,false)),.01);}
    @Test void projection(){assertEquals(142000,c.project(b,6000,2500,12,java.util.Collections.emptyList()).savings,.01);}
    @Test void loanEnds(){ExpenseProfile a=new ExpenseProfile(6000,2600,100000,200,1200);ExpenseProfile f=c.project(a,6000,2600,3,java.util.Collections.singletonList(new AffordabilityCalculator.Goal(0,100,0,200,0,2,false)));assertEquals(0,f.debt,.01);assertEquals(2500,f.expenses,.01);}
    @Test void deficit(){ExpenseProfile f=c.project(new ExpenseProfile(100,200,0,0,0),100,200,2,java.util.Collections.emptyList());assertEquals(-200,f.savings,.01);assertEquals(0,f.debt,.01);}
    @Test void invalidHousing(){assertThrows(IllegalArgumentException.class,()->new ExpenseProfile(1,2,3,4,5));}
    @Test void rank(){assertEquals("FINAL BOSS",AffordabilityCalculator.rank(800));}
    @Test void modestSavingsNotBoss(){assertEquals("GRINDING",AffordabilityCalculator.rank(c.score(new ExpenseProfile(4000,0,18000,0,0),100)));}
    @Test void wealthyBoss(){assertEquals("FINAL BOSS",AffordabilityCalculator.rank(c.score(new ExpenseProfile(12000,3000,600000,0,1000),100)));}
    @Test void negativePurchase(){ExpenseProfile a=c.apply(new ExpenseProfile(4000,1500,2000,0,0),new AffordabilityCalculator.Goal(6000,475,350,24000,7,60,false));assertEquals(-4000,a.savings,.01);assertEquals(2325,a.expenses,.01);assertEquals("BROKE NPC",AffordabilityCalculator.rank(c.score(a,100)));}
    @Test void childMonthly(){ExpenseProfile a=c.apply(b,new AffordabilityCalculator.Goal(29325.0/4,0,29325.0/12,0,0,0,false));assertEquals(4943.75,a.expenses,.01);}
    @Test void undoPreservesEdits(){ExpenseProfile a=c.apply(b,new AffordabilityCalculator.Goal(6000,475,350,24000,7,60,false));ExpenseProfile edited=new ExpenseProfile(7000,a.expenses+100,a.savings+500,a.debt,a.housing);ExpenseProfile u=c.undo(edited,b,a);assertEquals(7000,u.income,.01);assertEquals(2600,u.expenses,.01);assertEquals(100500,u.savings,.01);assertEquals(0,u.debt,.01);}
    @Test void rankProgressionProfiles(){
        assertEquals("BROKE NPC",AffordabilityCalculator.rank(c.score(new ExpenseProfile(2000,2500,500,5000,0),100)));
        assertEquals("SIDE QUEST",AffordabilityCalculator.rank(c.score(new ExpenseProfile(3500,3000,5000,1000,0),100)));
        assertEquals("GRINDING",AffordabilityCalculator.rank(c.score(new ExpenseProfile(5500,3500,40000,5000,0),100)));
        assertEquals("HIGH ROLLER",AffordabilityCalculator.rank(c.score(new ExpenseProfile(9000,5000,180000,20000,0),100)));
        assertEquals("FINAL BOSS",AffordabilityCalculator.rank(c.score(new ExpenseProfile(18000,8000,600000,50000,0),100)));
    }
    @Test void modestDeficitWithSavings(){
        double health=Math.max(0,100-10*(230*703.0/(70*70)-24.9));
        assertEquals("GRINDING",AffordabilityCalculator.rank(c.score(new ExpenseProfile(2800,3000,100000,1000,1200),health)));
    }
    @Test void bossRequiresMinimumNetWorth(){
        assertEquals("HIGH ROLLER",AffordabilityCalculator.rank(c.score(new ExpenseProfile(8000,1000,300000,0,0),100)));
    }

    @Test void wealthyPlayerWithModestIncome() {
        ExpenseProfile player = new ExpenseProfile(
            3000, 2500, 800000, 0, 1200);
        assertEquals("FINAL BOSS",
            AffordabilityCalculator.rank(c.score(player, 100)));
    }

    @Test void fiftyFourThousandNotHighRoller() {
        ExpenseProfile player = new ExpenseProfile(
            5000, 3000, 54000, 0, 1200);
        assertEquals("GRINDING",
            AffordabilityCalculator.rank(c.score(player, 100)));
    }

    @Test void belowBossWealthThreshold() {
        ExpenseProfile player = new ExpenseProfile(
            18000, 8000, 500000, 50000, 0);
        assertEquals("HIGH ROLLER",
            AffordabilityCalculator.rank(c.score(player, 100)));
    }
}
