# Java Projects

My Java work for **COSC 201 - Introduction to Computer Programming I** at Babcock University:
class works, assignments, quizzes and activities, plus a larger project, the
**CS Examination Timetable System**.

**Author:** Femi Richard

## Contents

- [Featured project: CS Examination Timetable System](#featured-project-cs-examination-timetable-system)
- [What this course covered](#what-this-course-covered)
- [Class works and assignments](#class-works-and-assignments)
- [Quizzes and activities](#quizzes-and-activities)
- [How to compile and run a program](#how-to-compile-and-run-a-program)
- [Mistakes I made and fixed](#mistakes-i-made-and-fixed)
- [Repository structure](#repository-structure)

## Featured project: CS Examination Timetable System

A Java Swing application that manages a **Course - Venue - Lecturers** timetable for the
Computer Science groups, following the Babcock University timetable template.

- Timetable table with add and delete, and checks for clashes (same venue or same lecturer at the same time)
- **Export to Excel (.xlsx)** in the Babcock template layout
- **Export to PDF**, one page per exam date
- Data saved in a delimited text file, with no external libraries needed

Full documentation, screenshots and run instructions: [`CS-Timetable-System/README.md`](CS-Timetable-System/README.md)

To run it, open a command prompt inside the `CS-Timetable-System` folder and run `run.bat`.

## What this course covered

| Topic | What I practised |
|---|---|
| Programming paradigms | Imperative vs declarative; procedural, structured, object-oriented, functional and logic languages |
| Getting started with Java | History, the JVM and bytecode, compiling with `javac` and running with `java` |
| Data types and variables | Primitive types, casting, `final`, identifier rules |
| Operators | Arithmetic, relational and logical operators, precedence, `++` / `--` |
| Input and output | `Scanner`, `System.out.printf`, escape sequences, `JOptionPane` |
| Strings | `length`, `trim`, `toUpperCase`, `contains`, `substring`, `replace` |
| Control structures | `if` / `else if` / `else`, `switch`, the ternary operator |
| Object-oriented basics | Classes and objects, member data and methods, UML class diagrams, access modifiers |

## Class works and assignments

Update the folder names below to match this repository.

| Program | What it does | Topics |
|---|---|---|
| `Hello` | The first Java program: prints a message | class, `main`, `println` |
| `Course` (Scanner version) | Reads a course title, grade and score and prints the details | fields, methods, `Scanner`, `static` |
| `Course` (JOptionPane version) | The same program using dialog boxes and an object | `JOptionPane`, `new`, objects |
| `TwoNumbers` | Reads two numbers and shows the greater and the lesser | `Scanner`, `JOptionPane`, `if` / `else` |
| `Student` | Student report: name, course, matric number and level | `Scanner`, methods |
| `CS-Timetable-System` | The timetable project above | classes, files, Swing, exports |

## Quizzes and activities

Add each quiz and activity here as you go.

| Date | Item | Topics |
|---|---|---|
| | Quiz 1 | |
| | Mid-semester | |

## How to compile and run a program

You need the **Java JDK 11 or newer**. For a single-file program such as `Hello.java`:

```
javac Hello.java
java Hello
```

1. `javac Hello.java` compiles the source file into `Hello.class`. Include the `.java`.
2. `java Hello` runs the compiled class. Use the **class name only**, with no extension.
3. The file name must match the `public class` name exactly, capital letters included.

## Mistakes I made and fixed

Keeping these here, because writing them down is how they stuck.

| Mistake | What happened | Fix |
|---|---|---|
| Declaring a variable twice | `String title = ...` inside `main` created a second variable, so the field stayed `null` and `0.0` | Drop the type word to assign to the existing field: `title = ...` |
| File name and class name differ | `class X is public, should be declared in a file named X.java` | Make the file name match the class, capitals included |
| `javac` without `.java` | `Class names ... are only accepted if annotation processing is explicitly requested` | Compile with `javac X.java`, run with `java X` |
| Old program kept running | A failed compile leaves the old `.class`, so the old version ran | Read what `javac` prints before running `java` |
| `nextDouble()` then `nextLine()` | The leftover Enter key made `nextLine()` return an empty string | Read the number last, or call `nextLine()` once to clear the buffer |
| Missing `()` on a method call | `disp_matric_no` instead of `disp_matric_no()` gives "cannot find symbol" | Methods always need `()` |

## Repository structure

```
Java-Projects/
  README.md                 this file
  (class work folders)      one folder containing java source files
  CS-Timetable-System/      the timetable project
    src/  data/  exports/  screenshots/  run.bat  README.md
```
