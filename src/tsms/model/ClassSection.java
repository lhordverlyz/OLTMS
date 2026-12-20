package tsms.model;


//ClassSection.java

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ClassSection {
    private final String classId;
    private final String subjectCode;
    private final String schoolYear;
    private final String semester;
    private final Teacher teacher;
    private final List<Enrollment> enrollments = new ArrayList<>();
    private final List<Task> tasks = new ArrayList<>();

    public ClassSection(String id, String subjectCode, String schoolYear, String semester, Teacher teacher) {
        this.classId = Person.required(id, "Class ID");
        this.subjectCode = Person.required(subjectCode, "Subject code");
        this.schoolYear = Person.required(schoolYear, "School year");
        this.semester = Person.required(semester, "Semester");
        this.teacher = Objects.requireNonNull(teacher, "Teacher is required.");
    }

    public Enrollment addStudent(Student student, String enrollmentId) {
        Objects.requireNonNull(student, "Student is required.");
        Enrollment existing = enrollmentFor(student);
        if (existing != null) {
            if (existing.isActive()) throw new IllegalArgumentException("This student is already enrolled in this class.");
            existing.reactivate();
            return existing;
        }
        Enrollment enrollment = new Enrollment(enrollmentId, student, this);
        enrollments.add(enrollment);
        return enrollment;
    }

    public Enrollment enrollmentFor(Student student) {
        return enrollments.stream().filter(e -> e.getStudent() == student).findFirst().orElse(null);
    }

    Task createTask(Teacher actor, String id, String title, String description, LocalDateTime due, Clock clock) {
        requireOwner(actor);
        if (tasks.stream().anyMatch(t -> t.getTaskId().equals(id))) throw new IllegalArgumentException("Task ID already exists.");
        Task task = new Task(id, this, title, description, due, clock);
        tasks.add(task);
        return task;
    }

    public String getClassId() { return classId; }
    public void requireOwner(Teacher actor) {
        if (teacher != actor) throw new IllegalArgumentException("Only the teacher responsible for this class may do that.");
    }
    public String getSubjectCode() { return subjectCode; }
    public String getSchoolYear() { return schoolYear; }
    public String getSemester() { return semester; }
    public Teacher getTeacher() { return teacher; }
    public List<Enrollment> getEnrollments() { return List.copyOf(enrollments); }
    public List<Task> getTasks() { return List.copyOf(tasks); }
    public long getActiveCount() { return enrollments.stream().filter(Enrollment::isActive).count(); }
    @Override public String toString() { return subjectCode + " · " + classId + " · " + semester; }
}
