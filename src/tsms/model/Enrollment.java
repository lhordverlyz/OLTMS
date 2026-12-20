/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

//Enrollment.java

package tsms.model;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Enrollment {
    public enum Status { ACTIVE, DROPPED }
    private final String enrollmentId;
    private final Student student;
    private final ClassSection section;
    private Status status = Status.ACTIVE;
    private final Map<Task, Submission> submissions = new LinkedHashMap<>();

    Enrollment(String id, Student student, ClassSection section) {
        this.enrollmentId = Person.required(id, "Enrollment ID");
        this.student = student;
        this.section = section;
    }

    public void drop() {
        if (!isActive()) throw new IllegalArgumentException("This enrollment is already dropped.");
        status = Status.DROPPED;
    }
    void reactivate() { status = Status.ACTIVE; }

    public void requireEligible(Task task, Clock clock) {
        if (!isActive()) throw new IllegalArgumentException("Enroll in this class before saving or submitting work.");
        if (task.getSection() != section) throw new IllegalArgumentException("This task belongs to a different class.");
        if (!task.isAvailable(clock)) throw new IllegalArgumentException("This task is closed or overdue. Ask your teacher to reopen or extend it.");
    }

    public Submission saveDraft(Task task, String id, String text, Clock clock) {
        requireEligible(task, clock);
        Submission submission = submissions.get(task);
        if (submission == null) {
            submission = new Submission(id, this, task);
            submissions.put(task, submission);
        }
        submission.saveDraft(text, clock);
        return submission;
    }

    void discard(Submission submission) { submissions.remove(submission.getTask(), submission); }
    public Submission submissionFor(Task task) { return submissions.get(task); }
    public String getEnrollmentId() { return enrollmentId; }
    public Student getStudent() { return student; }
    public ClassSection getSection() { return section; }
    public Status getStatus() { return status; }
    public boolean isActive() { return status == Status.ACTIVE; }
    public List<Submission> getSubmissions() { return List.copyOf(submissions.values()); }
}
