/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

//Task.java

package tsms.model;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public final class Task {
    private final String taskId;
    private final ClassSection section;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private boolean isOpen;

    Task(String id, ClassSection section, String title, String description, LocalDateTime due, Clock clock) {
        taskId = Person.required(id, "Task ID");
        this.section = section;
        update(section.getTeacher(), title, description, due, clock);
    }

    public void update(Teacher actor, String title, String description, LocalDateTime due, Clock clock) {
        section.requireOwner(actor);
        String validTitle = Person.required(title, "Title");
        String validDescription = Person.required(description, "Instructions");
        if (due == null || !due.isAfter(LocalDateTime.now(clock))) throw new IllegalArgumentException("Due date must be in the future.");
        this.title = validTitle;
        this.description = validDescription;
        this.dueDate = due;
    }

    public void open(Teacher actor) { section.requireOwner(actor); isOpen = true; }
    public void close(Teacher actor) { section.requireOwner(actor); isOpen = false; }
    public boolean isAvailable(Clock clock) { return isOpen && !LocalDateTime.now(clock).isAfter(dueDate); }
    public String availability(Clock clock) {
        if (LocalDateTime.now(clock).isAfter(dueDate)) return "Overdue";
        return isOpen ? "Open" : "Closed";
    }
    public List<Submission> getSubmissions() {
        return section.getEnrollments().stream().flatMap(e -> e.getSubmissions().stream())
                .filter(s -> s.getTask() == this && s.getStatus() == Submission.Status.SUBMITTED).toList();
    }
    public String getTaskId() { return taskId; }
    public ClassSection getSection() { return section; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getDueDate() { return dueDate; }
    public boolean isOpen() { return isOpen; }
    @Override public String toString() { return title; }
}
