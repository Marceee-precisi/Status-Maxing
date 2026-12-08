package com.statusmaxing;

/**
 * Represents a player's personal and physical information.
 */
public class User {
    private String name;
    private int age;
    private String gender;
    private double weightLbs;
    private double heightInches;

    /**
     * Creates a player with personal information and measurements.
     
     * @param name player name
     * @param age player age in years
     * @param gender player gender
     * @param weightLbs weight in pounds
     * @param heightInches height in inches
     */
    public User(String name, int age, String gender, double weightLbs, double heightInches) {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative.");
        }
        if (heightInches <= 0) {
            throw new IllegalArgumentException("Height must be greater than 0.");
        }
        if (weightLbs < 0) {
            throw new IllegalArgumentException("Weight cannot be negative.");
        }
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.weightLbs = weightLbs;
        this.heightInches = heightInches;
    }

    /**
     * Calculates BMI using weight in pounds and height in inches.
     * @return calculated body mass index
     */
    public double calculateBMI() {
        return weightLbs * 703 / (heightInches * heightInches);
    }

    /**
     * Returns the name.
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the name.
     * @param name player name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the age.
     * @return age
     */
    public int getAge() {
        return age;
    }

    /**
     * Updates the age.
     * @param age player age in years
     */
    public void setAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative.");
        }
        this.age = age;
    }

    /**
     * Returns the gender.
     * @return gender
     */
    public String getGender() {
        return gender;
    }

    /**
     * Updates the gender.
     * @param gender player gender
     */
    public void setGender(String gender) {
        this.gender = gender;
    }

    /**
     * Returns the weight lbs.
     * @return weight lbs
     */
    public double getWeightLbs() {
        return weightLbs;
    }

    /**
     * Updates the weight lbs.
     * @param weightLbs weight in pounds
     */
    public void setWeightLbs(double weightLbs) {
        if (weightLbs < 0) {
            throw new IllegalArgumentException("Weight cannot be negative.");
        }
        this.weightLbs = weightLbs;
    }

    /**
     * Returns the height inches.
     * @return height inches
     */
    public double getHeightInches() {
        return heightInches;
    }

    /**
     * Updates the height inches.
     * @param heightInches height in inches
     */
    public void setHeightInches(double heightInches) {
        if (heightInches <= 0) {
            throw new IllegalArgumentException("Height must be greater than 0.");
        }
        this.heightInches = heightInches;
    }
}
