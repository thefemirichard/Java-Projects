import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

/**
 * Writes the timetable to a real PDF without any library.
 * A PDF is a list of numbered objects (fonts, pages, drawing instructions)
 * followed by a table that says where each object starts.
 * One landscape A4 page per exam date, with the Babcock heading.
 */
public class PdfExport {

    static final double W = 842, H = 595;                 // A4 landscape, in points
    static final String[] HEAD = {"TIME", "COURSE", "COURSE TITLE", "GROUP", "VENUE",
                                  "LECTURERS / INVIGILATORS"};
    static final double[] COLW = {85, 65, 185, 60, 165, 232};   // adds up to 792
    static final double ROW_H = 32;
    static final int ROWS_PER_PAGE = 11;

    static void write(List<ExamSlot> slots, Path out) throws IOException {
        Path folder = out.toAbsolutePath().getParent();
        if (folder != null) Files.createDirectories(folder);

        // 1. Decide the pages: one per date (more if a date has too many rows).
        TreeMap<String, List<ExamSlot>> byDate = new TreeMap<>();
        for (ExamSlot s : ExcelExport.sorted(slots)) {
            byDate.computeIfAbsent(s.date, k -> new ArrayList<>()).add(s);
        }
        List<LocalDate> pageDate = new ArrayList<>();
        List<List<ExamSlot>> pageRows = new ArrayList<>();
        List<Boolean> pageCont = new ArrayList<>();
        for (List<ExamSlot> day : byDate.values()) {
            for (int from = 0; from < day.size(); from += ROWS_PER_PAGE) {
                pageDate.add(LocalDate.parse(day.get(0).date));
                pageRows.add(day.subList(from, Math.min(day.size(), from + ROWS_PER_PAGE)));
                pageCont.add(from > 0);
            }
        }
        if (pageDate.isEmpty()) {            // no exams at all: one empty page
            pageDate.add(null);
            pageRows.add(new ArrayList<>());
            pageCont.add(false);
        }

        // 2. Draw each page.
        int total = pageDate.size();
        List<String> content = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            content.add(drawPage(pageDate.get(i), pageCont.get(i), pageRows.get(i),
                                 i + 1, total, slots.size()));
        }

        // 3. Assemble the numbered objects: 1 catalog, 2 pages list, 3 + 4 fonts,
        //    then (page, content) pairs.
        List<byte[]> objects = new ArrayList<>();
        objects.add(bytes("<< /Type /Catalog /Pages 2 0 R >>"));
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < total; i++) kids.append(5 + i * 2).append(" 0 R ");
        objects.add(bytes("<< /Type /Pages /Kids [ " + kids + "] /Count " + total + " >>"));
        objects.add(bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"));
        objects.add(bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"));
        for (int i = 0; i < total; i++) {
            int contentNo = 6 + i * 2;
            objects.add(bytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] "
                + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + contentNo + " 0 R >>"));
            byte[] stream = bytes(content.get(i));
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            o.write(bytes("<< /Length " + stream.length + " >>\nstream\n"));
            o.write(stream);
            o.write(bytes("\nendstream"));
            objects.add(o.toByteArray());
        }

        // 4. Write the file, remembering where each object starts.
        ByteArrayOutputStream file = new ByteArrayOutputStream();
        file.write(bytes("%PDF-1.4\n"));
        List<Integer> offsets = new ArrayList<>();
        for (int i = 0; i < objects.size(); i++) {
            offsets.add(file.size());
            file.write(bytes((i + 1) + " 0 obj\n"));
            file.write(objects.get(i));
            file.write(bytes("\nendobj\n"));
        }
        int xref = file.size();
        file.write(bytes("xref\n0 " + (objects.size() + 1) + "\n0000000000 65535 f \n"));
        for (int off : offsets) {
            file.write(bytes(String.format(Locale.ROOT, "%010d 00000 n \n", off)));
        }
        file.write(bytes("trailer\n<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\nstartxref\n"
            + xref + "\n%%EOF\n"));
        Files.write(out, file.toByteArray());
    }

    // The drawing instructions for one page.
    private static String drawPage(LocalDate d, boolean continued, List<ExamSlot> rows,
                                   int pageNo, int pageTotal, int examTotal) {
        StringBuilder b = new StringBuilder();

        // banner
        rect(b, 0, 515, W, 80, 0.098, 0.227, 0.345);
        text(b, "BABCOCK UNIVERSITY", 25, 566, 20, true, 1, 1, 1);
        text(b, "SCHOOLS OF COMPUTING", 25, 546, 11, false, 0.85, 0.90, 0.95);
        text(b, "PRE-SIWES TENTATIVE EXAMINATION TIMETABLE 2026/2027  |  COMPUTER SCIENCE (CS)",
             25, 529, 11, false, 0.85, 0.90, 0.95);

        // the date
        String heading = d == null ? "NO EXAMS SCHEDULED" : ExcelExport.dayLine(d);
        text(b, heading + (continued ? "  (continued)" : ""), 25, 485, 16, true, 0.098, 0.227, 0.345);

        // table header
        double top = 465;
        rect(b, 25, top - 26, 792, 26, 0.098, 0.227, 0.345);
        double x = 25;
        for (int i = 0; i < HEAD.length; i++) {
            text(b, HEAD[i], x + 6, top - 17, 9, true, 1, 1, 1);
            x += COLW[i];
        }

        // table rows
        double rowTop = top - 26;
        for (int r = 0; r < rows.size(); r++) {
            ExamSlot s = rows.get(r);
            double bottom = rowTop - (r + 1) * ROW_H;
            if (r % 2 == 0) rect(b, 25, bottom, 792, ROW_H, 0.93, 0.96, 0.97);
            String[] cells = {s.time(), s.courseCode, s.courseTitle,
                              s.groups, s.venue, s.invigilators};
            x = 25;
            for (int i = 0; i < cells.length; i++) {
                List<String> lines = wrap(cells[i], (int) ((COLW[i] - 12) / 4.7));
                double y = lines.size() == 1 ? bottom + 12 : bottom + 19;
                for (String line : lines) {
                    text(b, line, x + 6, y, 9, i == 1, 0.12, 0.2, 0.28);
                    y -= 11;
                }
                x += COLW[i];
            }
            line(b, 25, bottom, 817, bottom);
        }

        // footer
        text(b, "Generated by the CS Timetable System  |  " + examTotal
            + " exams in total  |  Page " + pageNo + " of " + pageTotal,
            25, 22, 8, false, 0.4, 0.46, 0.52);
        return b.toString();
    }

    // Split text into at most two lines of about maxChars characters each.
    static List<String> wrap(String text, int maxChars) {
        List<String> lines = new ArrayList<>();
        String current = "";
        String[] words = text.split(" ");
        for (int i = 0; i < words.length; i++) {
            String attempt = current.isEmpty() ? words[i] : current + " " + words[i];
            if (attempt.length() <= maxChars || current.isEmpty()) {
                current = attempt;
            } else if (lines.size() == 0) {
                lines.add(current);
                current = words[i];
            } else {                                   // a third line would be needed
                current = current.substring(0, Math.max(0, Math.min(current.length(), maxChars - 3))) + "...";
                break;
            }
        }
        lines.add(current);
        return lines;
    }

    // ---------- Drawing helpers (PDF instructions) ----------

    private static void rect(StringBuilder b, double x, double y, double w, double h,
                             double r, double g, double bl) {
        b.append(String.format(Locale.ROOT, "%.3f %.3f %.3f rg %.1f %.1f %.1f %.1f re f\n",
                               r, g, bl, x, y, w, h));
    }

    private static void line(StringBuilder b, double x1, double y1, double x2, double y2) {
        b.append(String.format(Locale.ROOT, "0.75 0.80 0.85 RG 0.5 w %.1f %.1f m %.1f %.1f l S\n",
                               x1, y1, x2, y2));
    }

    private static void text(StringBuilder b, String s, double x, double y, int size,
                             boolean bold, double r, double g, double bl) {
        String safe = s.replaceAll("[^\\x20-\\x7E]", "?")
                       .replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
        b.append(String.format(Locale.ROOT, "%.3f %.3f %.3f rg BT /%s %d Tf %.1f %.1f Td (%s) Tj ET\n",
                               r, g, bl, bold ? "F2" : "F1", size, x, y, safe));
    }

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.ISO_8859_1);
    }
}
