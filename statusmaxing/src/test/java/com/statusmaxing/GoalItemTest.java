package com.statusmaxing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GoalItemTest {

    @Test
    void storesGoalInformation() {
        GoalItem goal = new GoalItem("House", 60000, 60);

        assertEquals("House", goal.getGoalName());
        assertEquals(60000, goal.getTargetCost(), 0.01);
        assertEquals(60, goal.getTargetTimelineMonths());
    }

    @Test
    void rejectsInvalidGoals() {
        assertThrows(IllegalArgumentException.class,
            () -> new GoalItem("House", -1, 60));

        assertThrows(IllegalArgumentException.class,
            () -> new GoalItem("House", 60000, -1));
    }
}
