/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

//Student.java

package tsms.model;

public final class Student extends Person {
    private String program;
    private int yearLevel;

    public Student(String id, String name, String gender, int age, String program, int yearLevel) {
        super(id, name, gender, age);
        updateAcademicDetails(program, yearLevel);
    }

    @Override public String getRole() { return "Student"; }
    public String getProgram() { return program; }
    public int getYearLevel() { return yearLevel; }
    public void updateAcademicDetails(String program, int yearLevel) {
        String validProgram = required(program, "Program");
        if (yearLevel < 1 || yearLevel > 6) throw new IllegalArgumentException("Year level must be between 1 and 6.");
        this.program = validProgram;
        this.yearLevel = yearLevel;
    }
    public Enrollment enroll(ClassSection section, String enrollmentId) {
        return section.addStudent(this, enrollmentId);
    }
}
