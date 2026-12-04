# CS Examination Timetable System

A Java Swing application that manages a **Course - Venue - Lecturers** timetable
for the Computer Science (CS) groups, following the **Babcock University
timetable template**. It shows the timetable in a window, lets you add and
delete exams, and exports the timetable to **Excel (.xlsx)** and **PDF**.

- **Course:** COSC 201 - Introduction to Computer Programming I
- **Author:** Femi Richard
- **Data:** CS blocks of the *Pre-SIWES Tentative Examination Timetable 2026/2027*
  (12 exam blocks, 6 courses, 11 - 16 December 2026)

## Screenshots

| Main window | Adding an exam |
|---|---|
| ![Main window](screenshots/01-main-window.png) | ![Add form](screenshots/02-add-exam-form.png) |

| Clash warning | Excel export (Babcock template layout) |
|---|---|
| ![Clash](screenshots/03-clash-warning.png) | ![Excel](screenshots/04-excel-export-template.png) |

PDF export (one page per exam date):

![PDF](screenshots/05-pdf-export.png)

The form screenshot uses a demo exam (`DEMO101`) that was deleted afterwards.

## Features

- Timetable table: date, day, time, course, title, groups, venue, lecturers / invigilators
- **Add exam** with checks: every field filled, valid date (`yyyy-mm-dd`), valid times
  (`HH:mm`), end after start, between 07:00 and 18:00
- **Clash detection:** the same venue, or the same lecturer, cannot be used by two
  exams that overlap on the same date
- **Delete selected** exam (with a confirmation)
- Every change is saved straight away to the data file
- **Export to Excel:** one sheet "All Exams" (plain list) plus one sheet per date in the
  Babcock template layout (hours 7am to 6pm across the top, one merged block per exam)
- **Export to PDF:** landscape A4, Babcock heading, one page per date

## How to run

You need the **Java JDK 11 or newer**. Open a command prompt **in the project folder**
(the one that contains `src` and `data`) and run:

```
javac -d out src\*.java
java -cp out TimetableApp
```

On Windows you can also double-click `run.bat`.

Exports are written to the `exports` folder (`CS_Exam_Timetable.xlsx` and
`CS_Exam_Timetable.pdf`). Samples are already included there.

## Design

Course, Venue and Lecturers are the three things every timetable block ties together.
One block is one object of the class `ExamSlot`:

```
+----------------------------------------------+
| ExamSlot                                     |
+----------------------------------------------+
| date, day, start, end                        |
| courseCode, courseTitle  (Course)            |
| venue                    (Venue)             |
| invigilators             (Lecturers)         |
| groups                                       |
+----------------------------------------------+
| time(), show(), toLine(), fromLine()         |
+----------------------------------------------+
```

| File | Job |
|---|---|
| `ExamSlot.java` | One timetable block (the data and how it is written as one line) |
| `Database.java` | Loads and saves the data file, validates new exams, checks clashes |
| `TimetableApp.java` | The window: table, form, buttons |
| `ExcelExport.java` | Writes the `.xlsx` file |
| `PdfExport.java` | Writes the `.pdf` file |

**Data file** (`data/cs_exam_timetable.txt`): one exam block per line, fields separated by `;`.
The first line is the header.

```
date;day;start;end;code;title;groups;venue;invigilators
2026-12-11;Friday;08:00;10:00;CSC309;Artificial Intelligence;A & B;Amphitheater Left-Wing 1;Nzenwata, Osundina, Caleb
```

**Excel and PDF without libraries.** An `.xlsx` file is a ZIP of XML files, and a PDF is a
list of numbered objects, so both exporters write those formats directly with the Java
standard library. No `.jar` files are needed.

## Notes and limitations

- **Storage is a delimited text file** (a flat-file database), not an SQL database,
  so the project runs with nothing to install. The `Database` class is the only place
  that touches the file, so it can later be replaced by SQLite (JDBC).
- The names on the source timetable are listed under each venue. On an examination
  timetable they are normally the invigilators, so the column is labelled
  "Lecturers / Invigilators".
- Only the **CS** groups are included. IT and SE groups of the source timetable are not.

## Project structure

```
CS-Timetable-System/
  src/            Java source files
  data/           cs_exam_timetable.txt (the data)
  exports/        sample Excel and PDF exports
  screenshots/    screenshots used in this README
  run.bat         compile and run on Windows
  README.md
```
