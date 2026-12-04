import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The timetable "database": a delimited text file (one exam block per line).
 * Every change (add / delete) is written straight back to the file.
 */
public class Database {
    static final String HEADER =
        "date;day;start;end;code;title;groups;venue;invigilators";

    private final Path file;
    private final ArrayList<ExamSlot> slots = new ArrayList<>();

    Database(String fileName) {
        file = Paths.get(fileName);
    }

    // Read the whole file into the list (line 1 is the header, so skip it).
    void load() throws IOException {
        slots.clear();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            slots.add(ExamSlot.fromLine(lines.get(i)));
        }
    }

    // Write the list back to the file.
    void save() throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (ExamSlot s : all()) lines.add(s.toLine());
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    // A sorted copy: by date, then start time, then venue.
    ArrayList<ExamSlot> all() {
        ArrayList<ExamSlot> sorted = new ArrayList<>(slots);
        sorted.sort(Comparator.comparing((ExamSlot s) -> s.date)
                              .thenComparing(s -> s.start)
                              .thenComparing(s -> s.venue));
        return sorted;
    }

    // Returns null when the exam was added, or a message saying what is wrong.
    String add(ExamSlot s) {
        String error = validate(s);
        if (error != null) return error;
        slots.add(s);
        try {
            save();
        } catch (IOException e) {
            slots.remove(s);
            return "Could not save the data file: " + e.getMessage();
        }
        return null;
    }

    String remove(ExamSlot s) {
        slots.remove(s);
        try {
            save();
        } catch (IOException e) {
            return "Could not save the data file: " + e.getMessage();
        }
        return null;
    }

    // Checks one new exam block. Returns null if it is fine.
    String validate(ExamSlot s) {
        s.date = clean(s.date);
        s.start = clean(s.start);
        s.end = clean(s.end);
        s.courseCode = clean(s.courseCode).toUpperCase();
        s.courseTitle = clean(s.courseTitle);
        s.groups = clean(s.groups);
        s.venue = clean(s.venue);
        s.invigilators = clean(s.invigilators);

        if (s.date.isEmpty() || s.start.isEmpty() || s.end.isEmpty()
                || s.courseCode.isEmpty() || s.courseTitle.isEmpty()
                || s.groups.isEmpty() || s.venue.isEmpty()
                || s.invigilators.isEmpty()) {
            return "Please fill in every field.";
        }

        LocalDate date;
        LocalTime from, to;
        try {
            date = LocalDate.parse(s.date);
        } catch (DateTimeParseException e) {
            return "Date must look like 2026-12-18 (year-month-day).";
        }
        try {
            from = LocalTime.parse(s.start);
            to = LocalTime.parse(s.end);
        } catch (DateTimeParseException e) {
            return "Times must look like 08:00 (24-hour, two digits).";
        }
        if (!to.isAfter(from)) return "The end time must be after the start time.";
        if (from.isBefore(LocalTime.of(7, 0)) || to.isAfter(LocalTime.of(18, 0))) {
            return "Exams must be between 07:00 and 18:00.";
        }

        // The weekday is worked out from the date.
        DayOfWeek dow = date.getDayOfWeek();
        s.day = dow.getDisplayName(TextStyle.FULL, Locale.ENGLISH);

        // Clash check: same date, overlapping times, same venue or same person.
        for (ExamSlot other : slots) {
            if (!other.date.equals(s.date)) continue;
            LocalTime oFrom = LocalTime.parse(other.start);
            LocalTime oTo = LocalTime.parse(other.end);
            boolean overlap = from.isBefore(oTo) && oFrom.isBefore(to);
            if (!overlap) continue;

            if (other.venue.equalsIgnoreCase(s.venue)) {
                return "Venue clash: " + other.venue + " is already used by "
                    + other.courseCode + " (" + other.time() + ").";
            }
            for (String name : s.invigilators.split(",")) {
                for (String o : other.invigilators.split(",")) {
                    if (name.trim().equalsIgnoreCase(o.trim())) {
                        return "Lecturer clash: " + name.trim()
                            + " is already assigned to " + other.courseCode
                            + " (" + other.time() + ").";
                    }
                }
            }
        }
        return null;
    }

    // The data file uses ';' between fields, so ';' and line breaks are not allowed.
    private static String clean(String text) {
        if (text == null) return "";
        return text.replace(';', ',').replace('\n', ' ').replace('\r', ' ').trim();
    }
}
