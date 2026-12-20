/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

//Submission.java

package tsms.model;

import java.time.Clock;
import java.time.LocalDateTime;

public final class Submission {
    public enum Status { DRAFT, SUBMITTED }
    private final String submissionId;
    private final Enrollment enrollment;
    private final Task task;
    private String text = "";
    private final String fileName = ""; // Reserved metadata; the MVP accepts text only.
    private LocalDateTime submittedAt;
    private Double score;
    private Status status = Status.DRAFT;
    private boolean discarded;

    Submission(String id, Enrollment enrollment, Task task) {
        submissionId = Person.required(id, "Submission ID");
        this.enrollment = enrollment;
        this.task = task;
    }

    private void requireDraft() {
        if (discarded) throw new IllegalArgumentException("This draft was discarded. Start a new answer.");
        if (status != Status.DRAFT) throw new IllegalArgumentException("Work has already been submitted and cannot be changed or submitted again.");
    }
    public void saveDraft(String text, Clock clock) {
        requireDraft();
        enrollment.requireEligible(task, clock);
        this.text = text == null ? "" : text;
    }
    public void submit(Clock clock) {
        requireDraft();
        enrollment.requireEligible(task, clock);
        Person.required(text, "Answer");
        submittedAt = LocalDateTime.now(clock);
        status = Status.SUBMITTED;
    }
    public void cancel() {
        requireDraft();
        discarded = true;
        enrollment.discard(this);
    }
    void grade(Teacher actor, double score) {
        task.getSection().requireOwner(actor);
        if (status != Status.SUBMITTED) throw new IllegalArgumentException("Only submitted answers can be graded.");
        if (!Double.isFinite(score) || score < 0 || score > 100) throw new IllegalArgumentException("Score must be a number from 0 to 100.");
        this.score = score;
    }
    public String getSubmissionId() { return submissionId; }
    public Enrollment getEnrollment() { return enrollment; }
    public Task getTask() { return task; }
    public String getText() { return text; }
    public String getFileName() { return fileName; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public Double getScore() { return score; }
    public Status getStatus() { return status; }
}
