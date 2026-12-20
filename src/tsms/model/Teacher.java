/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

//Teacher.java

package tsms.model;

import java.time.Clock;
import java.time.LocalDateTime;

public final class Teacher extends Person {
    private String college;

    public Teacher(String id, String name, String gender, int age, String college) {
        super(id, name, gender, age);
        setCollege(college);
    }

    @Override public String getRole() { 
        return "Teacher"; 
    }
    
    public String getCollege() { 
        return college; 
    }
    
    public void setCollege(String college) { 
        this.college = required(college, "College"); 
    }

    public Task createTask(ClassSection section, String id, String title, String description,
                           LocalDateTime dueDate, Clock clock) {
        section.requireOwner(this);
        return section.createTask(this, id, title, description, dueDate, clock);
    }

    public void gradeSubmission(Submission submission, double score) {
        submission.grade(this, score);
    }
}
