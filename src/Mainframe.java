import java.awt.Dimension;
import java.awt.EventQueue;
import javax.swing.JFrame;
import tsms.service.SchoolService;
import tsms.ui.WorkspacePanel;

/** Application entry point. */
public final class Mainframe extends JFrame {
    public Mainframe() {
        super("Task Submission Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new WorkspacePanel(SchoolService.demo()));
        setMinimumSize(new Dimension(980, 680));
        setSize(1180, 780);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        WorkspacePanel.configureLookAndFeel();
        EventQueue.invokeLater(() -> new Mainframe().setVisible(true));
    }
}
