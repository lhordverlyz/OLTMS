/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package tsms.ui;

import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import tsms.model.*;
import tsms.service.SchoolService;

/** Swing presentation only. Every mutation is checked by the service/domain layer. */
@SuppressWarnings("serial") // Swing views are never persisted; only the live session is supported.
public final class WorkspacePanel extends JPanel {
    private static final Color INK = new Color(25, 39, 61);
    private static final Color MUTED = new Color(103, 116, 136);
    private static final Color BG = new Color(245, 247, 251);
    private static final Color LINE = new Color(226, 232, 240);
    private static final Color BLUE = new Color(48, 91, 214);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    private final SchoolService service;
    private Person active;
    private String page = "Overview";
    private JPanel body;
    private JLabel status;

    public WorkspacePanel(SchoolService service) {
        this.service = service;
        setLayout(new BorderLayout());
        showProfiles();
    }

    public static void configureLookAndFeel() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) { /* Swing fallback */ }
        
        Font normal = new Font("Segoe UI", Font.PLAIN, 14);
        
        for (Object key : java.util.Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(key) instanceof Font) UIManager.put(key, normal);
        }
        UIManager.put("Table.selectionBackground", new Color(232, 238, 255));
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("Table.gridColor", LINE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("TextField.margin", new Insets(6, 8, 6, 8));
        UIManager.put("TextArea.margin", new Insets(10, 12, 10, 12));
        UIManager.put("Button.focus", new Color(180, 198, 245));
    }

    private static JLabel label(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", style, size));
        label.setForeground(color);
        return label;
    }
    private static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }
    private static JPanel stack() {
        JPanel p = panel(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }
    private static JPanel row(Component... components) {
        JPanel row = panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (Component c : components) row.add(c);
        return row;
    }
    private static JButton button(String text, boolean primary, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false); // Use our palette instead of Windows' themed button background.
        b.setOpaque(true);
        b.setBackground(primary ? BLUE : Color.WHITE);
        b.setForeground(primary ? Color.WHITE : INK);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(primary ? BLUE : LINE),
                new EmptyBorder(10, 16, 10, 16)));
        b.addActionListener(e -> action.run());
        return b;
    }
    private static JTextArea textArea(String text, boolean editable) {
        JTextArea area = new JTextArea(text, 7, 40);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(editable);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setForeground(INK);
        area.setBackground(editable ? Color.WHITE : BG);
        area.setCaretPosition(0);
        return area;
    }
    private static JScrollPane scroll(Component component) {
        JScrollPane pane = new JScrollPane(component);
        pane.setBorder(BorderFactory.createLineBorder(LINE));
        pane.getViewport().setBackground(Color.WHITE);
        return pane;
    }

    private void showProfiles() {
        active = null;
        removeAll();
        setBackground(BG);
        JPanel outer = panel(new GridBagLayout());
        JPanel card = new JPanel(new BorderLayout(0, 24));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(32, 36, 28, 36)));
        card.setPreferredSize(new Dimension(940, 580));
        JPanel intro = stack();
        intro.add(label("TASKS SUBMISSION MANAGEMENT SYSTEM", 12, Font.BOLD, BLUE));
        intro.add(Box.createVerticalStrut(8));
        intro.add(label("Choose a profile to manage classes or continue your coursework.", 14, Font.PLAIN, MUTED));
        card.add(intro, BorderLayout.NORTH);
        List<Person> people = service.getPeople();
        JTable table = table(new String[]{"Name", "Role", "Profile ID", "College / Program"}, people,
                p -> new Object[]{p.getName(), p.getRole(), p.getPersonId(), p instanceof Teacher t ? t.getCollege() : ((Student)p).getProgram()});
        table.getColumnModel().getColumn(0).setPreferredWidth(175);
        table.getColumnModel().getColumn(3).setPreferredWidth(260);
        table.setRowSelectionInterval(0, 0);
        card.add(scroll(table), BorderLayout.CENTER);
        Runnable open = () -> attempt(() -> {
            active = selected(table, people, "profile");
            page = "Overview";
            showWorkspace();
        });
        doubleClick(table, open);
        JPanel bottom = stack();
        JPanel actions = panel(new BorderLayout());
        actions.add(row(button("Add profile", false, () -> profileEditor(null)),
                button("Edit profile", false, () -> attempt(() -> profileEditor(selected(table, people, "profile"))))), BorderLayout.WEST);
        actions.add(button("Open workspace  →", true, open), BorderLayout.EAST);
        bottom.add(actions);
        bottom.add(Box.createVerticalStrut(18));
        card.add(bottom, BorderLayout.SOUTH);
        outer.add(card);
        add(outer, BorderLayout.CENTER);
        revalidate(); 
        repaint();
    }

    private void showWorkspace() {
        removeAll();
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(INK);
        sidebar.setPreferredSize(new Dimension(224, 0));
        sidebar.setBorder(new EmptyBorder(28, 20, 24, 20));
        
        JPanel nav = stack();
        nav.add(label("TS / workspace", 21, Font.BOLD, Color.WHITE));
        nav.add(Box.createVerticalStrut(8));
        nav.add(label("Classwork, connected.", 12, Font.PLAIN, new Color(169, 185, 207)));
        nav.add(Box.createVerticalStrut(40));
        nav.add(label(active.getRole().toUpperCase() + " WORKSPACE", 10, Font.BOLD, new Color(151, 172, 201)));
        nav.add(Box.createVerticalStrut(12));
        
        for (String item : List.of("Overview", "My classes", "Tasks", "Submissions")) {
            JButton b = button(item, false, () -> navigate(item));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setMaximumSize(new Dimension(184, 44));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setBackground(page.equals(item) ? new Color(48, 68, 103) : INK);
            b.setForeground(Color.WHITE);
            b.setBorder(new EmptyBorder(12, 14, 12, 14));
            nav.add(b); nav.add(Box.createVerticalStrut(5));
        }
        
        sidebar.add(nav, BorderLayout.NORTH);
        
        JPanel identity = stack();
        identity.add(label(active.getName(), 16, Font.BOLD, Color.WHITE));
        identity.add(Box.createVerticalStrut(4));
        identity.add(label(active.getRole() + " · " + active.getPersonId(), 12, Font.PLAIN, new Color(169, 185, 207)));
        identity.add(Box.createVerticalStrut(16));
        identity.add(button("Switch profile", false, this::showProfiles));
        sidebar.add(identity, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout(0, 24));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(28, 30, 18, 30));
        
        JPanel heading = panel(new BorderLayout(10, 8));
        JPanel titles = stack();
        titles.add(label(page, 28, Font.BOLD, INK));
        titles.add(Box.createVerticalStrut(5));
        
        String subtitle = switch (page) {
            case "My classes" -> active instanceof Teacher ? "Make room for your next great class." : "Find your classes. Make yourself at home.";
            case "Tasks" -> active instanceof Teacher ? "Set the direction. Keep your students moving." : "Your next step starts here.";
            case "Submissions" -> active instanceof Teacher ? "Read the work. Recognize the progress." : "Every draft and every milestone, in one place.";
            default -> "Welcome back, " + active.getName().split(" ")[0] + ". Here’s your classroom at a glance.";
        };
        
        titles.add(label(subtitle, 13, Font.PLAIN, MUTED));
        heading.add(titles, BorderLayout.CENTER);
        JPanel utility = row(label("●  Offline ", 12, Font.BOLD, new Color(37, 126, 94)),
                button("Refresh", false, () -> navigate(page)));
        heading.add(utility, BorderLayout.EAST);
        main.add(heading, BorderLayout.NORTH);
        body = panel(new BorderLayout(0, 20));
        main.add(body, BorderLayout.CENTER);
        status = label("Session only · Changes are lost on exit · All profiles and grades are fictional.", 11, Font.PLAIN, MUTED);
        main.add(status, BorderLayout.SOUTH);
        add(main, BorderLayout.CENTER);
        
        switch (page) {
            case "My classes" -> classesPage();
            case "Tasks" -> tasksPage();
            case "Submissions" -> submissionsPage();
            default -> overviewPage();
        }
        revalidate(); repaint();
    }

    private void navigate(String next) { page = next; showWorkspace(); }
    private void success(String message) { showWorkspace(); status.setText(message + "  ·  Saved for this session."); status.setForeground(new Color(37, 126, 94)); }

    private JPanel card(String title, String description, Component center, Component actions) {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(22, 22, 22, 22)));
        JPanel header = panel(new BorderLayout(12, 0));
        JPanel text = stack();
        text.add(label(title, 18, Font.BOLD, INK));
        if (description != null) {
            text.add(Box.createVerticalStrut(5));
            text.add(label(description, 12, Font.PLAIN, MUTED));
        }
        header.add(text, BorderLayout.CENTER);
        if (actions != null) header.add(actions, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }
    private JPanel metric(String title, String value, String hint, Color color) {
        JPanel metric = new JPanel();
        metric.setLayout(new BoxLayout(metric, BoxLayout.Y_AXIS));
        metric.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(18, 22, 18, 22)));
        metric.add(label(title.toUpperCase(), 11, Font.BOLD, MUTED));
        metric.add(Box.createVerticalStrut(6));
        metric.add(label(value, 32, Font.BOLD, color));
        metric.add(Box.createVerticalStrut(4));
        metric.add(label(hint, 12, Font.PLAIN, MUTED));
        return metric;
    }

    private void overviewPage() {
        List<ClassSection> classes = service.classesFor(active);
        List<Task> tasks = service.tasksFor(active);
        List<Submission> submissions = service.submissionsFor(active);
        boolean teacher = active instanceof Teacher;
        JPanel metrics = panel(new GridLayout(1, 3, 16, 0));
        metrics.add(metric("My classes", "" + classes.size(), teacher ? "Sections you’re teaching" : "Active enrollments", INK));
        metrics.add(metric("Open tasks", "" + tasks.stream().filter(t -> t.isAvailable(service.getClock())).count(), "Open and within the deadline", BLUE));
        metrics.add(metric(teacher ? "Awaiting a grade" : "Submitted", "" + submissions.stream()
                .filter(s -> s.getStatus() == Submission.Status.SUBMITTED && (!teacher || s.getScore() == null)).count(),
                teacher ? "Answers ready for your review" : "Answers handed in", new Color(37, 126, 94)));
        body.add(metrics, BorderLayout.NORTH);
        List<Task> upcoming = tasks.stream().sorted(java.util.Comparator.comparing(Task::getDueDate)).toList();
        JTable table = taskTable(upcoming);
        JPanel content = panel(new BorderLayout(0, 14));
        content.add(scroll(table), BorderLayout.CENTER);
        content.add(row(button(teacher ? "Manage selected task" : "Open selected task", true,
                () -> attempt(() -> openTask(selected(table, upcoming, "task")))),
                button(teacher ? "Create a class" : "Browse classes", false,
                        () -> { if (teacher) classEditor(); else navigate("My classes"); })), BorderLayout.SOUTH);
        doubleClick(table, () -> attempt(() -> openTask(selected(table, upcoming, "task"))));
        body.add(card("On your desk", "Select a task to see instructions and " + (teacher ? "review student work." : "continue your answer."), content,
                button("View all tasks  →", false, () -> navigate("Tasks"))), BorderLayout.CENTER);
    }

    private void classesPage() {
        boolean teacher = active instanceof Teacher;
        List<ClassSection> classes = teacher ? service.classesFor(active) : service.getSections();
        JTable table = table(new String[]{"Class", "Subject", "School year", "Semester", teacher ? "Students" : "Teacher", "Membership"}, classes,
                c -> new Object[]{c.getClassId(), c.getSubjectCode(), c.getSchoolYear(), c.getSemester(),
                    teacher ? c.getActiveCount() : c.getTeacher().getName(), teacher ? "Teaching" : membership(c)});
        table.getColumnModel().getColumn(1).setPreferredWidth(250);
        JPanel content = panel(new BorderLayout(0, 16));
        content.add(scroll(table), BorderLayout.CENTER);
        if (teacher) {
            content.add(row(button("View roster", false, () -> attempt(() -> roster(selected(table, classes, "class")))),
                    button("Add student", false, () -> attempt(() -> enrollStudent(selected(table, classes, "class")))),
                    button("New task", true, () -> attempt(() -> taskEditor(null, selected(table, classes, "class"))))), BorderLayout.SOUTH);
        } else {
            content.add(row(button("Enroll in class", true, () -> attempt(() -> {
                service.enroll(active, selected(table, classes, "class")); success("You’re enrolled. Visit Tasks to get started");
            })), button("Drop class", false, () -> attempt(() -> {
                ClassSection c = selected(table, classes, "class");
                if (confirm("Drop " + c.getSubjectCode() + "?", "You’ll lose access to its tasks. Your saved work and grades will remain in Submissions.")) {
                    service.drop(active, c); success("Class dropped. Your previous work has been kept");
                }
            }))), BorderLayout.SOUTH);
        }
        body.add(card(teacher ? "Your class sections" : "Class directory", teacher ? "Each section has its own roster and tasks." : "Enroll in an available class or manage your current membership.", content,
                teacher ? button("+ Create class", true, this::classEditor) : null));
    }
    private String membership(ClassSection c) {
        Enrollment e = c.enrollmentFor((Student) active);
        return e == null ? "Not enrolled" : e.isActive() ? "Enrolled" : "Dropped";
    }

    private void tasksPage() {
        List<Task> tasks = service.tasksFor(active);
        JTable table = taskTable(tasks);
        JPanel content = panel(new BorderLayout(0, 16));
        content.add(scroll(table), BorderLayout.CENTER);
        if (active instanceof Teacher) {
            content.add(row(button("View task & submissions", true, () -> attempt(() -> openTask(selected(table, tasks, "task")))),
                    button("Edit task", false, () -> attempt(() -> taskEditor(selected(table, tasks, "task"), null))),
                    button("Open / close", false, () -> attempt(() -> {
                        Task task = selected(table, tasks, "task");
                        service.setOpen(active, task, !task.isOpen());
                        success(task.isOpen() ? "Task opened. Its deadline still applies" : "Task closed. Existing work has been kept");
                    }))), BorderLayout.SOUTH);
        } else content.add(row(button("Open task / answer", true, () -> attempt(() -> openTask(selected(table, tasks, "task"))))), BorderLayout.SOUTH);
        doubleClick(table, () -> attempt(() -> openTask(selected(table, tasks, "task"))));
        body.add(card("Classwork", tasks.isEmpty() ? "No tasks yet. " + (active instanceof Teacher ? "Create a class, then add a task." : "Enroll in a class to see its tasks.")
                : "Deadlines use your computer’s local time. Closed and overdue tasks cannot accept work.", content,
                active instanceof Teacher ? button("+ New task", true, () -> taskEditor(null, null)) : null));
    }

    private JTable taskTable(List<Task> tasks) {
        JTable table = table(new String[]{"Task", "Class", "Due (local time)", "Availability", active instanceof Teacher ? "Submitted" : "My work"}, tasks,
                t -> new Object[]{t.getTitle(), t.getSection().getSubjectCode().split(" · ")[0], DATE.format(t.getDueDate()), t.availability(service.getClock()),
                    active instanceof Teacher ? t.getSubmissions().size() : workStatus(t)});
        int[] widths = {280, 100, 185, 100, 120};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        return table;
    }
    private String workStatus(Task task) {
        Submission s = service.draftFor(active, task);
        return s == null ? "Not started" : s.getStatus() == Submission.Status.DRAFT ? "Draft" : s.getScore() == null ? "Submitted" : "Graded · " + score(s);
    }

    private void submissionsPage() {
        List<Submission> submissions = service.submissionsFor(active);
        boolean teacher = active instanceof Teacher;
        JTable table = table(new String[]{"Task", teacher ? "Student" : "Class", "Status", "Submitted (local time)", "Score / 100"}, submissions,
                s -> new Object[]{s.getTask().getTitle(), teacher ? s.getEnrollment().getStudent().getName() : s.getTask().getSection().getSubjectCode(),
                    s.getStatus() == Submission.Status.DRAFT ? "Draft" : "Submitted", time(s.getSubmittedAt()), score(s)});
        JPanel content = panel(new BorderLayout(0, 16));
        content.add(scroll(table), BorderLayout.CENTER);
        Runnable view = () -> attempt(() -> {
            Submission s = selected(table, submissions, "submission");
            if (teacher) gradeEditor(s); else answerEditor(s.getTask());
        });
        content.add(row(button(teacher ? "Read & grade" : "View my work", true, view)), BorderLayout.SOUTH);
        doubleClick(table, view);
        body.add(card(teacher ? "Student submissions" : "My submissions", submissions.isEmpty() ? "No saved work yet. Submitted answers will appear here."
                : teacher ? "Submitted answers remain available after a student drops a class." : "Your drafts, submitted answers and grades stay here, including dropped classes.", content, null));
    }

    private void classEditor() {
        JTextField subject = new JTextField(30);
        JTextField year = new JTextField("2026–2027");
        JComboBox<String> semester = new JComboBox<>(new String[]{"1st semester", "2nd semester", "Summer"});
        JPanel form = form("Subject code / title", subject, "School year", year, "Semester", semester);
        if (formDialog("Create class", form, () -> service.createClass(active, subject.getText(), year.getText(), (String)semester.getSelectedItem())))
            success("Class created. Add students or create your first task");
    }

    private void taskEditor(Task existing, ClassSection initial) {
        List<ClassSection> classes = service.classesFor(active);
        if (classes.isEmpty()) { error("Create a class before adding a task."); return; }
        JComboBox<ClassSection> section = new JComboBox<>(classes.toArray(ClassSection[]::new));
        if (initial != null) section.setSelectedItem(initial);
        if (existing != null) { section.setSelectedItem(existing.getSection()); section.setEnabled(false); }
        JTextField title = new JTextField(existing == null ? "" : existing.getTitle(), 36);
        JTextArea description = textArea(existing == null ? "" : existing.getDescription(), true);
        LocalDateTime due = existing == null ? LocalDateTime.now(service.getClock()).plusDays(7).withSecond(0).withNano(0) : existing.getDueDate();
        JSpinner date = new JSpinner(new SpinnerDateModel(Date.from(due.atZone(ZoneId.systemDefault()).toInstant()), null, null, java.util.Calendar.MINUTE));
        date.setEditor(new JSpinner.DateEditor(date, "yyyy-MM-dd HH:mm"));
        ((JSpinner.DateEditor)date.getEditor()).getFormat().setLenient(false);
        JPanel form = form("Class", section, "Task title", title, "Instructions", scroll(description), "Due date · local time (yyyy-MM-dd HH:mm)", date);
        form.add(label("New tasks start closed. Open the task when it’s ready for students.", 12, Font.PLAIN, MUTED));
        if (formDialog(existing == null ? "Create task" : "Edit task", form, () -> {
            try { date.commitEdit(); } catch (java.text.ParseException ex) { throw new IllegalArgumentException("Enter a valid due date: yyyy-MM-dd HH:mm."); }
            LocalDateTime value = LocalDateTime.ofInstant(((Date)date.getValue()).toInstant(), ZoneId.systemDefault());
            if (existing == null) service.createTask(active, (ClassSection)section.getSelectedItem(), title.getText(), description.getText(), value);
            else service.editTask(active, existing, title.getText(), description.getText(), value);
        })) success(existing == null ? "Task created and closed. Open it from Tasks when ready" : "Task updated");
    }

    private void roster(ClassSection section) {
        List<Enrollment> enrollments = section.getEnrollments();
        JTable table = table(new String[]{"Student", "ID", "Program", "Year", "Membership"}, enrollments,
                e -> new Object[]{e.getStudent().getName(), e.getStudent().getPersonId(), e.getStudent().getProgram(), e.getStudent().getYearLevel(), e.isActive() ? "Enrolled" : "Dropped"});
        JScrollPane pane = scroll(table);
        pane.setPreferredSize(new Dimension(780, 300));
        JOptionPane.showMessageDialog(this, pane, section.getSubjectCode() + " · " + section.getActiveCount() + " active students", JOptionPane.PLAIN_MESSAGE);
    }

    private void enrollStudent(ClassSection section) {
        List<Student> students = service.getPeople().stream().filter(p -> p instanceof Student).map(p -> (Student)p).toList();
        JComboBox<Student> student = new JComboBox<>(students.toArray(Student[]::new));
        if (formDialog("Add student to " + section.getClassId(), form("Student profile", student),
                () -> service.enrollStudent(active, (Student)student.getSelectedItem(), section))) success("Student enrolled in " + section.getSubjectCode());
    }

    private void openTask(Task task) {
        if (active instanceof Student) { answerEditor(task); return; }
        List<Submission> submissions = task.getSubmissions();
        JTable table = table(new String[]{"Student", "Submitted (local time)", "Score / 100"}, submissions,
                s -> new Object[]{s.getEnrollment().getStudent().getName(), time(s.getSubmittedAt()), score(s)});
        long activeSubmitted = submissions.stream().filter(s -> s.getEnrollment().isActive()).count();
        JPanel content = panel(new BorderLayout(0, 12));
        JPanel details = stack();
        details.add(label(task.getTitle(), 22, Font.BOLD, INK));
        details.add(Box.createVerticalStrut(7));
        details.add(label(task.getSection().getSubjectCode() + " · " + task.availability(service.getClock()) + " · Due " + DATE.format(task.getDueDate()), 12, Font.PLAIN, MUTED));
        details.add(Box.createVerticalStrut(12));
        JScrollPane instructions = scroll(textArea(task.getDescription(), false));
        instructions.setPreferredSize(new Dimension(740, 150));
        details.add(instructions);
        details.add(Box.createVerticalStrut(12));
        details.add(label(sectionCounts(task, activeSubmitted), 13, Font.BOLD, INK));
        content.add(details, BorderLayout.NORTH);
        JScrollPane work = scroll(table);
        work.setPreferredSize(new Dimension(740, 180));
        content.add(work, BorderLayout.CENTER);
        JDialog dialog = dialog("Task details", content);
        Runnable grade = () -> attempt(() -> {
            Submission chosen = selected(table, submissions, "submission");
            gradeEditor(chosen);
            table.getModel().setValueAt(score(chosen), submissions.indexOf(chosen), 2);
        });
        JPanel actions = row(button("Read & grade selected", true, grade),
                button("Close", false, dialog::dispose));
        content.add(actions, BorderLayout.SOUTH);
        doubleClick(table, grade);
        showDialog(dialog);
        showWorkspace();
    }
    private String sectionCounts(Task task, long activeSubmitted) {
        return task.getSection().getActiveCount() + " enrolled  ·  " + task.getSubmissions().size() + " submitted (all students)  ·  "
                + (task.getSection().getActiveCount() - activeSubmitted) + " active students not submitted";
    }

    private void gradeEditor(Submission submission) {
        JPanel content = stack();
        content.add(label(submission.getEnrollment().getStudent().getName() + " · " + submission.getTask().getTitle(), 16, Font.BOLD, INK));
        content.add(Box.createVerticalStrut(8));
        content.add(label("Submitted " + time(submission.getSubmittedAt()) + " · " + submission.getSubmissionId(), 12, Font.PLAIN, MUTED));
        content.add(Box.createVerticalStrut(12));
        JScrollPane answer = scroll(textArea(submission.getText(), false));
        answer.setPreferredSize(new Dimension(680, 260));
        content.add(answer);
        content.add(Box.createVerticalStrut(16));
        JTextField score = new JTextField(submission.getScore() == null ? "" : Double.toString(submission.getScore()), 12);
        content.add(form("Score · 0 to 100", score));
        if (formDialog("Review submission", content, () -> service.grade(active, submission, score.getText()))) success("Grade saved for " + submission.getEnrollment().getStudent().getName());
    }

    private void answerEditor(Task task) {
        Submission original = service.draftFor(active, task);
        Enrollment enrollment = task.getSection().enrollmentFor((Student)active);
        boolean submitted = original != null && original.getStatus() == Submission.Status.SUBMITTED;
        boolean editable = !submitted && enrollment.isActive() && task.isAvailable(service.getClock());
        JPanel content = panel(new BorderLayout(0, 14));
        JPanel top = stack();
        top.add(label(task.getTitle(), 22, Font.BOLD, INK));
        top.add(Box.createVerticalStrut(6));
        top.add(label(task.getSection().getSubjectCode() + " · Due " + DATE.format(task.getDueDate()) + " (local)", 12, Font.PLAIN, MUTED));
        top.add(Box.createVerticalStrut(10));
        JScrollPane instructions = scroll(textArea(task.getDescription(), false));
        instructions.setPreferredSize(new Dimension(750, 130));
        top.add(instructions);
        top.add(Box.createVerticalStrut(12));
        JLabel state = label(answerState(task, original, enrollment), 12, Font.BOLD, BLUE);
        top.add(state);
        content.add(top, BorderLayout.NORTH);
        JTextArea answer = textArea(original == null ? "" : original.getText(), editable);
        JPanel answerSection = panel(new BorderLayout(0, 7));
        answerSection.add(label("YOUR TEXT ANSWER", 11, Font.BOLD, MUTED), BorderLayout.NORTH);
        JScrollPane answerPane = scroll(answer);
        answerPane.setPreferredSize(new Dimension(750, 220));
        answerSection.add(answerPane, BorderLayout.CENTER);
        content.add(answerSection, BorderLayout.CENTER);
        JDialog dialog = dialog("Task & my answer", content);
        final String[] savedText = {answer.getText()};
        Runnable close = () -> {
            if (answer.isEditable() && !savedText[0].equals(answer.getText()) && !confirm("Leave without saving?", "Your unsaved changes will be discarded. Your last saved draft will remain.")) return;
            dialog.dispose();
        };
        dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) { close.run(); } });
        JButton discard = button("Discard draft", false, () -> attempt(() -> {
            if (!confirm("Discard this draft?", "The saved draft and any unsaved text will be removed. This cannot be undone.")) return;
            service.cancelDraft(active, task);
            dialog.dispose();
        }));
        JButton save = button("Save draft", false, () -> attempt(() -> {
            service.saveDraft(active, task, answer.getText());
            savedText[0] = answer.getText(); state.setText("Draft saved for this session · You can return and edit it before submitting.");
            state.setForeground(new Color(37, 126, 94));
            discard.setEnabled(true);
        }));
        JButton submit = button("Submit answer", true, () -> attempt(() -> {
            if (!confirm("Submit your answer?", "You can submit once. After submission, this answer cannot be edited or cancelled.")) return;
            service.submit(active, task, answer.getText());
            dialog.dispose();
        }));
        save.setEnabled(editable); submit.setEnabled(editable);
        discard.setEnabled(!submitted && original != null);
        content.add(row(save, submit, discard, button("Close", false, close)), BorderLayout.SOUTH);
        showDialog(dialog);
        showWorkspace();
    }
    private String answerState(Task task, Submission submission, Enrollment enrollment) {
        if (submission != null && submission.getStatus() == Submission.Status.SUBMITTED)
            return "Submitted " + time(submission.getSubmittedAt()) + "  ·  " + (submission.getScore() == null ? "Awaiting a grade" : "Score: " + score(submission) + " / 100");
        if (!enrollment.isActive()) return "Class dropped · Your saved draft is read-only. Re-enroll to continue when the task is available.";
        if (!task.isAvailable(service.getClock())) return task.availability(service.getClock()) + " · Answers are read-only until the teacher makes this task available.";
        return submission == null ? "Not started · Save a draft or submit your answer when ready." : "Draft · Only you can see this answer until you submit.";
    }

    private void profileEditor(Person existing) {
        JComboBox<String> role = new JComboBox<>(new String[]{"Teacher", "Student"});
        JTextField id = new JTextField(existing == null ? "" : existing.getPersonId(), 30);
        JTextField name = new JTextField(existing == null ? "" : existing.getName());
        JTextField gender = new JTextField(existing == null ? "Prefer not to say" : existing.getGender());
        JSpinner age = new JSpinner(new SpinnerNumberModel(existing == null ? 20 : existing.getAge(), 1, 120, 1));
        JTextField department = new JTextField(existing instanceof Teacher t ? t.getCollege() : existing instanceof Student s ? s.getProgram() : "");
        JSpinner year = new JSpinner(new SpinnerNumberModel(existing instanceof Student s ? s.getYearLevel() : 1, 1, 6, 1));
        if (existing != null) { role.setSelectedItem(existing.getRole()); role.setEnabled(false); id.setEditable(false); }
        JLabel departmentLabel = label("College", 12, Font.BOLD, INK);
        JLabel yearLabel = label("Year level (students)", 12, Font.BOLD, INK);
        JPanel form = form("Role", role, "Unique person ID", id, "Full name", name, "Gender", gender, "Age", age);
        form.add(departmentLabel); form.add(Box.createVerticalStrut(5)); form.add(department); form.add(Box.createVerticalStrut(12));
        form.add(yearLabel); form.add(Box.createVerticalStrut(5)); form.add(year);
        Runnable update = () -> {
            boolean student = role.getSelectedItem().equals("Student");
            departmentLabel.setText(student ? "Program" : "College"); year.setEnabled(student);
        };
        role.addActionListener(e -> update.run()); update.run();
        if (formDialog(existing == null ? "Add demo profile" : "Edit demo profile", form, () -> {
            try { age.commitEdit(); year.commitEdit(); } catch (java.text.ParseException ex) { throw new IllegalArgumentException("Enter valid whole numbers for age and year level."); }
            boolean student = role.getSelectedItem().equals("Student");
            // Validate a complete replacement first so a failed edit cannot partially mutate a profile.
            Person candidate = student
                    ? new Student(id.getText(), name.getText(), gender.getText(), (int)age.getValue(), department.getText(), (int)year.getValue())
                    : new Teacher(id.getText(), name.getText(), gender.getText(), (int)age.getValue(), department.getText());
            if (existing == null) service.addProfile(candidate);
            else {
                existing.updateDetails(candidate.getName(), candidate.getGender(), candidate.getAge());
                if (existing instanceof Teacher t) t.setCollege(((Teacher)candidate).getCollege());
                else ((Student)existing).updateAcademicDetails(((Student)candidate).getProgram(), ((Student)candidate).getYearLevel());
            }
        })) showProfiles();
    }

    private static JPanel form(Object... fields) {
        JPanel p = stack();
        for (int i = 0; i < fields.length; i += 2) {
            p.add(label((String)fields[i], 12, Font.BOLD, INK));
            p.add(Box.createVerticalStrut(5));
            Component component = (Component)fields[i + 1];
            if (component instanceof JComponent c) { c.setAlignmentX(Component.LEFT_ALIGNMENT); c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height)); }
            p.add(component);
            p.add(Box.createVerticalStrut(12));
        }
        return p;
    }
    
    private boolean formDialog(String title, JPanel form, Runnable save) {
        while (JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try { save.run(); return true; }
            catch (IllegalArgumentException ex) { error(ex.getMessage()); }
        }
        return false;
    }
    
    private JDialog dialog(String title, JPanel content) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), title, Dialog.ModalityType.APPLICATION_MODAL);
        content.setBorder(new EmptyBorder(22, 24, 22, 24));
        dialog.setContentPane(content);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        return dialog;
    }
    
    private void showDialog(JDialog dialog) {
        dialog.pack(); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
    }
    
    private boolean confirm(String title, String message) {
        return JOptionPane.showConfirmDialog(this, message, title, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
    
    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check your input", JOptionPane.WARNING_MESSAGE);
    }
    
    private void attempt(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
    }
    
    private static String score(Submission s) { return s.getScore() == null ? "—" : new DecimalFormat("0.##").format(s.getScore()); }
    private static String time(LocalDateTime time) { return time == null ? "—" : DATE.format(time); }

    private static <T> JTable table(String[] columns, List<T> items, Function<T, Object[]> mapper) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (T item : items) model.addRow(mapper.apply(item));
        JTable table = new JTable(model);
        table.setRowHeight(46);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setBackground(BG);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setForeground(INK);
                setBackground(selected ? new Color(232, 238, 255) : row % 2 == 0 ? Color.WHITE : new Color(250, 251, 253));
                String str = String.valueOf(value);
                if (List.of("Open", "Enrolled", "Submitted").contains(str)) setForeground(new Color(28, 126, 93));
                if (List.of("Draft", "Overdue", "Dropped").contains(str)) setForeground(new Color(164, 104, 22));
                if (str.equals("Closed")) setForeground(MUTED);
                setToolTipText(str);
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        if (!items.isEmpty()) table.setRowSelectionInterval(0, 0);
        return table;
    }
    private static <T> T selected(JTable table, List<T> items, String what) {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select a " + what + " first.");
        return items.get(table.convertRowIndexToModel(row));
    }
    private static void doubleClick(JTable table, Runnable action) {
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2 && table.rowAtPoint(e.getPoint()) >= 0) action.run(); }
        });
    }
}
