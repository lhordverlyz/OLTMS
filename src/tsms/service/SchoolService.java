package tsms.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import tsms.model.*;

/** Application service that enforces profile, class, and task permissions. */
public final class SchoolService {
    private final List<Person> people = new ArrayList<>();
    private final List<ClassSection> sections = new ArrayList<>();
    private final Clock clock;
    private int sequence;

    public SchoolService(Clock clock) { this.clock = Objects.requireNonNull(clock, "Clock is required."); }
    public String id(String prefix) { return Person.required(prefix, "ID prefix") + "-" + String.format("%03d", ++sequence); }
    public Clock getClock() { return clock; }
    public List<Person> getPeople() { return List.copyOf(people); }
    public List<ClassSection> getSections() { return List.copyOf(sections); }

    public void addProfile(Person person) {
        Objects.requireNonNull(person, "Select a profile.");
        if (people.stream().anyMatch(p -> p.getPersonId().equalsIgnoreCase(person.getPersonId())))
            throw new IllegalArgumentException("Person ID already exists. Choose a unique ID.");
        people.add(person);
    }

    private void known(Person actor) {
        if (!people.contains(actor)) throw new IllegalArgumentException("Select an existing demo profile.");
    }
    private Teacher teacher(Person actor) {
        known(actor);
        if (!(actor instanceof Teacher t)) throw new IllegalArgumentException("Select a teacher profile to do that.");
        return t;
    }
    private Student student(Person actor) {
        known(actor);
        if (!(actor instanceof Student s)) throw new IllegalArgumentException("Select a student profile to do that.");
        return s;
    }
    private void knownSection(ClassSection section) {
        if (section == null || !sections.contains(section)) throw new IllegalArgumentException("Select a class.");
    }
    private void knownTask(Task task) {
        if (task == null) throw new IllegalArgumentException("Select a task.");
        knownSection(task.getSection());
        if (!task.getSection().getTasks().contains(task)) throw new IllegalArgumentException("Task was not found.");
    }

    public List<ClassSection> classesFor(Person actor) {
        known(actor);
        return sections.stream().filter(c -> actor instanceof Teacher
                ? c.getTeacher() == actor
                : c.getEnrollments().stream().anyMatch(e -> e.getStudent() == actor && e.isActive())).toList();
    }
    public List<Task> tasksFor(Person actor) {
        return classesFor(actor).stream().flatMap(c -> c.getTasks().stream()).toList();
    }
    public List<Submission> submissionsFor(Person actor) {
        known(actor);
        return sections.stream().flatMap(c -> c.getEnrollments().stream())
                .filter(e -> actor instanceof Teacher ? e.getSection().getTeacher() == actor : e.getStudent() == actor)
                .flatMap(e -> e.getSubmissions().stream())
                .filter(s -> actor instanceof Student || s.getStatus() == Submission.Status.SUBMITTED).toList();
    }

    public ClassSection createClass(Person actor, String subject, String year, String semester) {
        ClassSection section = new ClassSection(id("CLS"), subject, year, semester, teacher(actor));
        sections.add(section);
        return section;
    }
    public Enrollment enroll(Person actor, ClassSection section) {
        Student s = student(actor);
        knownSection(section);
        return s.enroll(section, id("ENR"));
    }
    public Enrollment enrollStudent(Person actor, Student student, ClassSection section) {
        Teacher owner = teacher(actor);
        knownSection(section);
        if (!people.contains(student)) throw new IllegalArgumentException("Select an existing student profile.");
        section.requireOwner(owner);
        return student.enroll(section, id("ENR"));
    }
    public void drop(Person actor, ClassSection section) { enrollment(actor, section).drop(); }
    private Enrollment enrollment(Person actor, ClassSection section) {
        Student s = student(actor);
        knownSection(section);
        Enrollment e = section.enrollmentFor(s);
        if (e == null) throw new IllegalArgumentException("Enroll in this class first.");
        return e;
    }
    public Task createTask(Person actor, ClassSection section, String title, String description, LocalDateTime due) {
        knownSection(section);
        return teacher(actor).createTask(section, id("TSK"), title, description, due, clock);
    }
    public void editTask(Person actor, Task task, String title, String description, LocalDateTime due) {
        knownTask(task);
        task.update(teacher(actor), title, description, due, clock);
    }
    public void setOpen(Person actor, Task task, boolean open) {
        knownTask(task);
        Teacher owner = teacher(actor);
        if (open) task.open(owner); else task.close(owner);
    }
    public Submission draftFor(Person actor, Task task) {
        knownTask(task);
        return enrollment(actor, task.getSection()).submissionFor(task);
    }
    public Submission saveDraft(Person actor, Task task, String text) {
        knownTask(task);
        return enrollment(actor, task.getSection()).saveDraft(task, id("SUB"), text, clock);
    }
    public Submission submit(Person actor, Task task, String text) {
        Person.required(text, "Answer");
        Submission submission = saveDraft(actor, task, text);
        submission.submit(clock);
        return submission;
    }
    public void cancelDraft(Person actor, Task task) {
        Submission submission = draftFor(actor, task);
        if (submission == null) throw new IllegalArgumentException("There is no saved draft to discard.");
        submission.cancel();
    }
    public void grade(Person actor, Submission submission, String scoreText) {
        Teacher t = teacher(actor);
        if (submission == null || !submissionsFor(t).contains(submission))
            throw new IllegalArgumentException("Select a submitted answer in your class.");
        try { t.gradeSubmission(submission, Double.parseDouble(Person.required(scoreText, "Score"))); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Score must be a number from 0 to 100."); }
    }

    public static SchoolService demo() {
        SchoolService service = new SchoolService(Clock.systemDefaultZone());
        Teacher teacher = new Teacher("T-001", "Xygfrid Dante Abella", "Non-binary", 32, "School of Architecture, Computing and Engineering");
        Teacher second = new Teacher("T-002", "James Addun", "Male", 38, "School of Health and Sciences");
        Student maya = new Student("S-001", "Lhordverlyz Shelley Gonzales", "Male", 20, "BS Information Technology", 2);
        Student leo = new Student("S-002", "Daime Verlyz Gonzales", "Female", 19, "BS Information Technology", 2);
        Student nina = new Student("S-003", "Gem Cordova", "Female", 21, "BS Computer Science", 3);
        for (Person person : List.of(teacher, second, maya, leo, nina)) service.addProfile(person);
        ClassSection oop = service.createClass(teacher, "CS 201 · Object-Oriented Programming", "2026-2027", "1st semester");
        ClassSection data = service.createClass(teacher, "CS 202 · Data Structures", "2026-2027", "1st semester");
        service.createClass(second, "MATH 101 · Discrete Mathematics", "2026-2027", "1st semester");
        service.enroll(maya, oop); service.enroll(leo, oop); service.enroll(nina, oop);
        service.enroll(maya, data);
        LocalDateTime now = LocalDateTime.now(service.clock);
        Task first = service.createTask(teacher, oop, "Model a real-world system", "Choose a familiar system, such as a library or a shop.\n\nIdentify at least three classes, their attributes, and their behaviors. Explain how encapsulation keeps the objects consistent. Include a short Java example in your answer.", now.plusDays(5).withSecond(0));
        service.setOpen(teacher, first, true);
        service.saveDraft(maya, first, "I choose a library system. My main classes are Book, Member, and Loan.\n\n");
        Submission answer = service.submit(leo, first, "A library uses Book, Member, and Loan objects. Book keeps its availability private; borrow() validates availability before creating a Loan. A Member can hold several loans, and each Loan links a book with its borrower.");
        service.grade(teacher, answer, "92");
        Task secondTask = service.createTask(teacher, oop, "Inheritance & Polymorphism", "Create an abstract Shape class and two subclasses. Explain how an overridden area() method behaves when called through a Shape reference.", now.plusDays(9).withSecond(0).withNano(0));
        service.setOpen(teacher, secondTask, true);
        service.createTask(teacher, data, "Compare collection types", "Compare an array, an ArrayList, and a linked list. Give one practical use case for each.", now.plusDays(12).withSecond(0).withNano(0));
        return service;
    }
}
