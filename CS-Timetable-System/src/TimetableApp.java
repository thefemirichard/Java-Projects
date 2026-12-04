import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * The window of the CS Examination Timetable System.
 * Shows the timetable in a table, lets you add and delete exams,
 * and exports the timetable to Excel and PDF.
 */
public class TimetableApp {

    static final String DATA_FILE = "data/cs_exam_timetable.txt";
    static final String EXCEL_FILE = "exports/CS_Exam_Timetable.xlsx";
    static final String PDF_FILE = "exports/CS_Exam_Timetable.pdf";
    static final String[] COLUMNS = {"Date", "Day", "Time", "Course", "Title",
                                     "Groups", "Venue", "Lecturers / Invigilators"};

    final Database db;
    final ArrayList<ExamSlot> shown = new ArrayList<>();   // the exams in the same order as the table rows

    final JFrame frame = new JFrame("Babcock University - CS Examination Timetable System");
    final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;                                  // the table is for viewing only
        }
    };
    final JTable table = new JTable(model);

    // the form
    final JTextField fDate = new JTextField();
    final JTextField fStart = new JTextField();
    final JTextField fEnd = new JTextField();
    final JTextField fCode = new JTextField();
    final JTextField fTitle = new JTextField();
    final JTextField fGroups = new JTextField();
    final JTextField fVenue = new JTextField();
    final JTextField fStaff = new JTextField();

    final JButton bAdd = new JButton("Add exam");
    final JButton bDelete = new JButton("Delete selected");
    final JButton bClear = new JButton("Clear form");
    final JButton bExcel = new JButton("Export to Excel (.xlsx)");
    final JButton bPdf = new JButton("Export to PDF");
    final JLabel status = new JLabel(" ");

    TimetableApp(Database db) {
        this.db = db;
        buildWindow();
        refresh();
    }

    private void buildWindow() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1180, 540);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(8, 8));

        // top banner
        JPanel banner = new JPanel(new GridLayout(2, 1));
        banner.setBackground(new Color(25, 58, 88));
        banner.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel title = new JLabel("BABCOCK UNIVERSITY  |  SCHOOLS OF COMPUTING");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel sub = new JLabel("Computer Science (CS) Pre-SIWES Tentative Examination Timetable 2026/2027"
            + "   -   Course / Venue / Lecturers");
        sub.setForeground(new Color(204, 223, 239));
        banner.add(title);
        banner.add(sub);
        frame.add(banner, BorderLayout.NORTH);

        // the table
        int[] widths = {90, 85, 100, 70, 220, 60, 190, 240};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        frame.add(new JScrollPane(table), BorderLayout.CENTER);

        // the form: labels on the first row, text boxes on the second
        JPanel form = new JPanel(new GridLayout(2, 8, 6, 2));
        String[] labels = {"Date (yyyy-mm-dd)", "Start (HH:mm)", "End (HH:mm)", "Course code",
                           "Course title", "Groups", "Venue", "Lecturers / Invigilators"};
        for (String l : labels) form.add(new JLabel(l));
        form.add(fDate);
        form.add(fStart);
        form.add(fEnd);
        form.add(fCode);
        form.add(fTitle);
        form.add(fGroups);
        form.add(fVenue);
        form.add(fStaff);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.add(bAdd);
        buttons.add(bDelete);
        buttons.add(bClear);
        buttons.add(bExcel);
        buttons.add(bPdf);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
        bottom.add(form, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(status, BorderLayout.SOUTH);
        frame.add(bottom, BorderLayout.SOUTH);

        // what each button does
        bAdd.addActionListener(e -> addExam());
        bDelete.addActionListener(e -> deleteExam());
        bClear.addActionListener(e -> clearForm());
        bExcel.addActionListener(e -> exportExcel());
        bPdf.addActionListener(e -> exportPdf());
    }

    // Fill the table from the database.
    void refresh() {
        shown.clear();
        model.setRowCount(0);
        for (ExamSlot s : db.all()) {
            shown.add(s);
            model.addRow(new Object[]{s.date, s.day, s.time(), s.courseCode,
                s.courseTitle, s.groups, s.venue, s.invigilators});
        }
        status.setText(shown.size() + " exams  |  data file: " + DATA_FILE);
    }

    void addExam() {
        ExamSlot s = new ExamSlot();
        s.date = fDate.getText();
        s.start = fStart.getText();
        s.end = fEnd.getText();
        s.courseCode = fCode.getText();
        s.courseTitle = fTitle.getText();
        s.groups = fGroups.getText();
        s.venue = fVenue.getText();
        s.invigilators = fStaff.getText();

        String error = db.add(s);
        if (error != null) {
            JOptionPane.showMessageDialog(frame, error, "Cannot add exam", JOptionPane.WARNING_MESSAGE);
            return;
        }
        refresh();
        clearForm();
        status.setText("Added " + s.courseCode + " on " + s.date + ".   " + shown.size()
            + " exams  |  data file: " + DATA_FILE);
    }

    void deleteExam() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Click an exam in the table first.",
                "Delete", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        ExamSlot s = shown.get(row);
        int answer = JOptionPane.showConfirmDialog(frame,
            "Delete " + s.courseCode + " (Group " + s.groups + ") on " + s.date + "?",
            "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;

        String error = db.remove(s);
        if (error != null) {
            JOptionPane.showMessageDialog(frame, error, "Delete", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }

    void clearForm() {
        fDate.setText("");
        fStart.setText("");
        fEnd.setText("");
        fCode.setText("");
        fTitle.setText("");
        fGroups.setText("");
        fVenue.setText("");
        fStaff.setText("");
        table.clearSelection();
    }

    void exportExcel() {
        try {
            Path file = Paths.get(EXCEL_FILE);
            ExcelExport.write(db.all(), file);
            JOptionPane.showMessageDialog(frame, "Excel timetable saved to:\n" + file.toAbsolutePath(),
                "Export to Excel", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Export failed: " + e.getMessage(),
                "Export to Excel", JOptionPane.ERROR_MESSAGE);
        }
    }

    void exportPdf() {
        try {
            Path file = Paths.get(PDF_FILE);
            PdfExport.write(db.all(), file);
            JOptionPane.showMessageDialog(frame, "PDF timetable saved to:\n" + file.toAbsolutePath(),
                "Export to PDF", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Export failed: " + e.getMessage(),
                "Export to PDF", JOptionPane.ERROR_MESSAGE);
        }
    }

    void show() {
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        Database db = new Database(DATA_FILE);
        try {
            db.load();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                "Cannot read " + DATA_FILE + "\nRun the program from the project folder.\n" + e.getMessage(),
                "CS Timetable System", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new TimetableApp(db).show());
    }
}
