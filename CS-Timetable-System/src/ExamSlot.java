/**
 * One block of the timetable: a course, written in a venue, at a time,
 * supervised by a set of lecturers / invigilators.
 */
public class ExamSlot {
    // This system only handles the Computer Science (CS) groups.
    static final String PROGRAMME = "CS";

    String date;          // 2026-12-11
    String day;           // Friday (worked out from the date)
    String start;         // 08:00
    String end;           // 10:00
    String courseCode;    // CSC309
    String courseTitle;   // Artificial Intelligence
    String groups;        // A & B
    String venue;         // Amphitheater Left-Wing 1
    String invigilators;  // Nzenwata, Osundina, Caleb

    String time() {
        return start + "-" + end;
    }

    void show() {
        System.out.println(date + " " + time() + " | " + courseCode + " "
            + courseTitle + " | Grp " + groups + " | " + venue
            + " | " + invigilators);
    }

    // One line of the data file: the nine fields joined with ';'
    String toLine() {
        return String.join(";", date, day, start, end, courseCode,
                           courseTitle, groups, venue, invigilators);
    }

    // The reverse: cut a line of the data file at each ';' and fill the fields.
    static ExamSlot fromLine(String line) {
        String[] p = line.split(";");
        ExamSlot s = new ExamSlot();
        s.date = p[0];
        s.day = p[1];
        s.start = p[2];
        s.end = p[3];
        s.courseCode = p[4];
        s.courseTitle = p[5];
        s.groups = p[6];
        s.venue = p[7];
        s.invigilators = p[8];
        return s;
    }
}
