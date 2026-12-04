import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Writes the timetable to a real Excel file (.xlsx) without any library.
 * An .xlsx file is a ZIP of small XML files, so we write those files directly.
 *
 * Sheet 1 "All Exams"  : a plain list of every exam.
 * One sheet per date   : the Babcock University timetable template
 *                        (hours across the top, one merged block per exam).
 */
public class ExcelExport {

    // Column headings of the Babcock template (7am to 6pm).
    static final String[] HOURS = {"7 - 8am", "8 - 9am", "9 - 10am", "10 - 11am",
        "11 - 12noon", "12 - 1pm", "1 - 2pm", "2 - 3pm", "3 - 4pm", "4 - 5pm", "5 - 6pm"};

    // Cell styles (defined in styles.xml below)
    static final int NORMAL = 0, HEADER = 1, TITLE = 2, BODY = 3, BLOCK = 4;

    static final String XML = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>";
    static final String NS = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";

    static void write(List<ExamSlot> slots, Path out) throws IOException {
        Path folder = out.toAbsolutePath().getParent();
        if (folder != null) Files.createDirectories(folder);

        List<String> names = new ArrayList<>();
        List<String> sheets = new ArrayList<>();
        names.add("All Exams");
        sheets.add(listSheet(slots));

        // Group the exams by date: one template sheet for each date.
        TreeMap<String, List<ExamSlot>> byDate = new TreeMap<>();
        for (ExamSlot s : slots) {
            byDate.computeIfAbsent(s.date, k -> new ArrayList<>()).add(s);
        }
        for (List<ExamSlot> day : byDate.values()) {
            LocalDate d = LocalDate.parse(day.get(0).date);
            names.add(d.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                + " " + d.getDayOfMonth() + " "
                + d.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            sheets.add(daySheet(d, day));
        }

        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(out))) {
            put(zip, "[Content_Types].xml", contentTypes(sheets.size()));
            put(zip, "_rels/.rels", XML
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>");
            put(zip, "xl/workbook.xml", workbook(names));
            put(zip, "xl/_rels/workbook.xml.rels", workbookRels(sheets.size()));
            put(zip, "xl/styles.xml", styles());
            for (int i = 0; i < sheets.size(); i++) {
                put(zip, "xl/worksheets/sheet" + (i + 1) + ".xml", sheets.get(i));
            }
        }
    }

    // ---------- Sheet 1: the plain list ----------

    private static String listSheet(List<ExamSlot> slots) {
        TreeMap<Integer, TreeMap<Integer, String>> rows = new TreeMap<>();
        TreeMap<Integer, Integer> heights = new TreeMap<>();
        List<String> merges = new ArrayList<>();

        put(rows, 1, 0, cell(ref(0, 1), TITLE,
            "BABCOCK UNIVERSITY - SCHOOLS OF COMPUTING\nCOMPUTER SCIENCE (CS) PRE-SIWES TENTATIVE EXAMINATION TIMETABLE 2026/2027"));
        for (int c = 1; c < 8; c++) put(rows, 1, c, blank(ref(c, 1), TITLE));
        merges.add("A1:H1");
        heights.put(1, 44);

        String[] head = {"Date", "Day", "Time", "Course", "Course Title", "Groups",
                         "Venue", "Lecturers / Invigilators"};
        for (int c = 0; c < head.length; c++) put(rows, 2, c, cell(ref(c, 2), HEADER, head[c]));
        heights.put(2, 22);

        int r = 3;
        for (ExamSlot s : sorted(slots)) {
            String[] v = {s.date, s.day, s.time(), s.courseCode, s.courseTitle,
                          s.groups, s.venue, s.invigilators};
            for (int c = 0; c < v.length; c++) put(rows, r, c, cell(ref(c, r), BODY, v[c]));
            heights.put(r, 22);
            r++;
        }
        return sheetXml(new int[]{12, 12, 14, 10, 34, 10, 28, 42}, rows, heights, merges);
    }

    // ---------- One sheet per date: the Babcock template ----------

    private static String daySheet(LocalDate d, List<ExamSlot> day) {
        TreeMap<Integer, TreeMap<Integer, String>> rows = new TreeMap<>();
        TreeMap<Integer, Integer> heights = new TreeMap<>();
        List<String> merges = new ArrayList<>();

        // Row 1: the big title across all 11 columns.
        put(rows, 1, 0, cell(ref(0, 1), TITLE, dayHeading(d)));
        for (int c = 1; c < 11; c++) put(rows, 1, c, blank(ref(c, 1), TITLE));
        merges.add("A1:K1");
        heights.put(1, 68);

        // Row 2: the hours.
        for (int c = 0; c < 11; c++) put(rows, 2, c, cell(ref(c, 2), HEADER, HOURS[c]));
        heights.put(2, 22);

        // Rows 3+: each exam is a block two rows high, as many columns wide as it is hours long.
        List<boolean[]> used = new ArrayList<>();   // used.get(k)[c] = is column c taken in block-row k
        for (ExamSlot s : sorted(day)) {
            int c1 = LocalTime.parse(s.start).getHour() - 7;
            LocalTime end = LocalTime.parse(s.end);
            int c2 = (end.getMinute() > 0 ? end.getHour() : end.getHour() - 1) - 7;

            // find the first block-row where these columns are still free
            int k = 0;
            while (true) {
                if (k == used.size()) used.add(new boolean[11]);
                boolean free = true;
                for (int c = c1; c <= c2; c++) if (used.get(k)[c]) free = false;
                if (free) break;
                k++;
            }
            for (int c = c1; c <= c2; c++) used.get(k)[c] = true;

            int r1 = 3 + k * 2, r2 = r1 + 1;
            put(rows, r1, c1, cell(ref(c1, r1), BLOCK, blockText(s)));
            for (int r = r1; r <= r2; r++) {
                for (int c = c1; c <= c2; c++) {
                    if (r == r1 && c == c1) continue;
                    put(rows, r, c, blank(ref(c, r), BLOCK));
                }
                heights.put(r, 36);
            }
            merges.add(ref(c1, r1) + ":" + ref(c2, r2));
        }
        return sheetXml(new int[]{21, 21, 21, 21, 21, 21, 21, 21, 21, 21, 21}, rows, heights, merges);
    }

    // The text inside one exam block, like the template:
    //   CSC309 / Artificial Intelligence / CS-Grp A & B: Venue / names
    static String blockText(ExamSlot s) {
        return s.courseCode + "\n" + s.courseTitle + "\n"
            + ExamSlot.PROGRAMME + "-Grp " + s.groups + ": " + s.venue + "\n"
            + s.invigilators;
    }

    // "FRIDAY 11TH DECEMBER, 2026."
    static String dayHeading(LocalDate d) {
        return "BABCOCK UNIVERSITY\nSCHOOLS OF COMPUTING\n"
            + "PRE-SIWES TENTATIVE EXAMINATION TIMETABLE 2026/2027\n"
            + dayLine(d);
    }

    static String dayLine(LocalDate d) {
        return d.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH).toUpperCase()
            + " " + ordinal(d.getDayOfMonth()) + " "
            + d.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH).toUpperCase()
            + ", " + d.getYear() + ".";
    }

    static String ordinal(int n) {
        if (n % 100 >= 11 && n % 100 <= 13) return n + "TH";
        switch (n % 10) {
            case 1:  return n + "ST";
            case 2:  return n + "ND";
            case 3:  return n + "RD";
            default: return n + "TH";
        }
    }

    static List<ExamSlot> sorted(List<ExamSlot> slots) {
        List<ExamSlot> copy = new ArrayList<>(slots);
        copy.sort(Comparator.comparing((ExamSlot s) -> s.date)
                            .thenComparing(s -> s.start)
                            .thenComparing(s -> s.venue));
        return copy;
    }

    // ---------- Building the XML ----------

    private static String sheetXml(int[] widths,
            TreeMap<Integer, TreeMap<Integer, String>> rows,
            Map<Integer, Integer> heights, List<String> merges) {
        StringBuilder b = new StringBuilder(XML);
        b.append("<worksheet xmlns=\"").append(NS).append("\">");
        b.append("<sheetPr><pageSetUpPr fitToPage=\"1\"/></sheetPr>");
        b.append("<sheetViews><sheetView workbookViewId=\"0\"/></sheetViews>");
        b.append("<sheetFormatPr defaultRowHeight=\"15\"/>");
        b.append("<cols>");
        for (int i = 0; i < widths.length; i++) {
            b.append("<col min=\"").append(i + 1).append("\" max=\"").append(i + 1)
             .append("\" width=\"").append(widths[i]).append("\" customWidth=\"1\"/>");
        }
        b.append("</cols><sheetData>");
        for (Map.Entry<Integer, TreeMap<Integer, String>> row : rows.entrySet()) {
            b.append("<row r=\"").append(row.getKey()).append("\"");
            Integer h = heights.get(row.getKey());
            if (h != null) b.append(" ht=\"").append(h).append("\" customHeight=\"1\"");
            b.append(">");
            for (String c : row.getValue().values()) b.append(c);
            b.append("</row>");
        }
        b.append("</sheetData>");
        if (!merges.isEmpty()) {
            b.append("<mergeCells count=\"").append(merges.size()).append("\">");
            for (String m : merges) b.append("<mergeCell ref=\"").append(m).append("\"/>");
            b.append("</mergeCells>");
        }
        b.append("<pageMargins left=\"0.4\" right=\"0.4\" top=\"0.6\" bottom=\"0.6\" header=\"0.3\" footer=\"0.3\"/>");
        b.append("<pageSetup orientation=\"landscape\" fitToWidth=\"1\" fitToHeight=\"0\"/>");
        return b.append("</worksheet>").toString();
    }

    private static String contentTypes(int sheetCount) {
        StringBuilder b = new StringBuilder(XML);
        b.append("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">");
        b.append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>");
        b.append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>");
        b.append("<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>");
        b.append("<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
        for (int i = 1; i <= sheetCount; i++) {
            b.append("<Override PartName=\"/xl/worksheets/sheet").append(i)
             .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        }
        return b.append("</Types>").toString();
    }

    private static String workbook(List<String> names) {
        StringBuilder b = new StringBuilder(XML);
        b.append("<workbook xmlns=\"").append(NS)
         .append("\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets>");
        for (int i = 0; i < names.size(); i++) {
            b.append("<sheet name=\"").append(esc(names.get(i))).append("\" sheetId=\"")
             .append(i + 1).append("\" r:id=\"rId").append(i + 1).append("\"/>");
        }
        return b.append("</sheets></workbook>").toString();
    }

    private static String workbookRels(int sheetCount) {
        StringBuilder b = new StringBuilder(XML);
        b.append("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for (int i = 1; i <= sheetCount; i++) {
            b.append("<Relationship Id=\"rId").append(i)
             .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
             .append(i).append(".xml\"/>");
        }
        b.append("<Relationship Id=\"rId").append(sheetCount + 1)
         .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>");
        return b.append("</Relationships>").toString();
    }

    // The five cell styles: 0 normal, 1 header, 2 title, 3 body, 4 exam block (yellow, like the template).
    private static String styles() {
        return XML
            + "<styleSheet xmlns=\"" + NS + "\">"
            + "<fonts count=\"3\">"
            + "<font><sz val=\"10\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"10\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"11\"/><color rgb=\"FF193A58\"/><name val=\"Calibri\"/></font>"
            + "</fonts>"
            + "<fills count=\"5\">"
            + "<fill><patternFill patternType=\"none\"/></fill>"
            + "<fill><patternFill patternType=\"gray125\"/></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF193A58\"/><bgColor indexed=\"64\"/></patternFill></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFFFD966\"/><bgColor indexed=\"64\"/></patternFill></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFD0E0E3\"/><bgColor indexed=\"64\"/></patternFill></fill>"
            + "</fills>"
            + "<borders count=\"2\">"
            + "<border><left/><right/><top/><bottom/><diagonal/></border>"
            + "<border><left style=\"thin\"><color auto=\"1\"/></left><right style=\"thin\"><color auto=\"1\"/></right>"
            + "<top style=\"thin\"><color auto=\"1\"/></top><bottom style=\"thin\"><color auto=\"1\"/></bottom><diagonal/></border>"
            + "</borders>"
            + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
            + "<cellXfs count=\"5\">"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
            + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"4\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\" applyAlignment=\"1\"><alignment vertical=\"center\" wrapText=\"1\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/></xf>"
            + "</cellXfs>"
            + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
            + "</styleSheet>";
    }

    // ---------- Small helpers ----------

    private static void put(TreeMap<Integer, TreeMap<Integer, String>> rows, int row, int col, String xml) {
        rows.computeIfAbsent(row, k -> new TreeMap<>()).put(col, xml);
    }

    private static String cell(String ref, int style, String text) {
        return "<c r=\"" + ref + "\" s=\"" + style + "\" t=\"inlineStr\"><is><t xml:space=\"preserve\">"
            + esc(text) + "</t></is></c>";
    }

    private static String blank(String ref, int style) {
        return "<c r=\"" + ref + "\" s=\"" + style + "\"/>";
    }

    // column 0 -> "A", row 1 -> "A1"
    private static String ref(int col, int row) {
        StringBuilder name = new StringBuilder();
        for (int n = col + 1; n > 0; n = (n - 1) / 26) {
            name.insert(0, (char) ('A' + (n - 1) % 26));
        }
        return name.toString() + row;
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private static void put(ZipOutputStream zip, String path, String text) throws IOException {
        zip.putNextEntry(new ZipEntry(path));
        zip.write(text.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }
}
