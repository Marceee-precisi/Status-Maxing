package com.statusmaxing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void calculatesBMI() {
        User user = new User("Alex", 24, "Male", 170, 70);
        assertEquals(24.39, user.calculateBMI(), 0.01);
    }

    @Test
    void rejectsInvalidMeasurements() {
        assertThrows(IllegalArgumentException.class,
            () -> new User("Alex", -1, "Male", 170, 70));
        assertThrows(IllegalArgumentException.class,
            () -> new User("Alex", 24, "Male", 170, 0));
        assertThrows(IllegalArgumentException.class,
            () -> new User("Alex", 24, "Male", -1, 70));
    }

    @Test
    void updatesPlayerInformation() {
        User user = new User("Alex", 24, "Male", 170, 70);

        user.setName("John");
        user.setAge(25);
        user.setGender("Male");
        user.setWeightLbs(180);
        user.setHeightInches(72);

        assertEquals("John", user.getName());
        assertEquals(25, user.getAge());
        assertEquals("Male", user.getGender());
        assertEquals(180, user.getWeightLbs(), 0.01);
        assertEquals(72, user.getHeightInches(), 0.01);
    }

    @Test
    void rejectsInvalidUpdates() {
        User user = new User("Alex", 24, "Male", 170, 70);

        assertThrows(IllegalArgumentException.class,
            () -> user.setAge(-1));
        assertThrows(IllegalArgumentException.class,
            () -> user.setWeightLbs(-1));
        assertThrows(IllegalArgumentException.class,
            () -> user.setHeightInches(0));
    }
}
