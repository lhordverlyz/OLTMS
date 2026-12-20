/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

//Person.java

package tsms.model;

/** Common profile state; role behavior is supplied by each concrete person. */
public abstract class Person {
    private final String personId;
    private String name;
    private String gender;
    private int age;

    protected Person(String personId, String name, String gender, int age) {
        this.personId = required(personId, "Person ID");
        updateDetails(name, gender, age);
    }

    public final void updateDetails(String name, String gender, int age) {
        String validName = required(name, "Name");
        String validGender = required(gender, "Gender");
        if (age < 1 || age > 120)
            throw new IllegalArgumentException("Age must be between 1 and 120.");
        this.name = validName;
        this.gender = validGender;
        this.age = age;
    }

    public static String required(String value, String label) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(label + " is required.");
        return value.strip();
    }

    public String getPersonId() {
        return personId;
    }

    public String getName() {
        return name;
    }

    public String getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public abstract String getRole();

    @Override
    public String toString() {
        return name + " · " + getRole() + " · " + personId;
    }
}
