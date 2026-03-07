package com.studentms.ui;

import com.studentms.model.Course;
import com.studentms.model.Enrolment;
import com.studentms.model.Student;
import com.studentms.service.CourseService;
import com.studentms.service.EnrolmentService;
import com.studentms.service.StudentService;

import java.util.List;
import java.util.Scanner;

/**
 * Console (View) layer — handles all user interaction.
 * Delegates all logic to Service classes (MVC pattern).
 *
 * FIX 8: Added "Update course" option to courseMenu() and the corresponding
 *        updateCourse() method, matching the now-complete CourseService/DAO.
 */
public class ConsoleUI {

    private final Scanner          sc               = new Scanner(System.in);
    private final StudentService   studentService   = new StudentService();
    private final CourseService    courseService    = new CourseService();
    private final EnrolmentService enrolmentService = new EnrolmentService();

    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> studentMenu();
                case "2" -> courseMenu();
                case "3" -> enrolmentMenu();
                case "4" -> reportsMenu();
                case "0" -> running = false;
                default  -> error("Invalid option. Please try again.");
            }
        }
        System.out.println("\n  Goodbye!\n");
    }

    // ══════════════════════════════════════════════════════════
    //  STUDENT MENU
    // ══════════════════════════════════════════════════════════

    private void studentMenu() {
        boolean back = false;
        while (!back) {
            header("STUDENT MANAGEMENT");
            System.out.println("  1. Add new student");
            System.out.println("  2. View all students");
            System.out.println("  3. Search students");
            System.out.println("  4. Update student");
            System.out.println("  5. Delete student");
            System.out.println("  0. Back");
            prompt();
            switch (sc.nextLine().trim()) {
                case "1" -> addStudent();
                case "2" -> listStudents();
                case "3" -> searchStudents();
                case "4" -> updateStudent();
                case "5" -> deleteStudent();
                case "0" -> back = true;
                default  -> error("Invalid option.");
            }
        }
    }

    private void addStudent() {
        header("ADD STUDENT");
        try {
            System.out.print("  Student number : "); String no    = sc.nextLine().trim();
            System.out.print("  First name     : "); String fname = sc.nextLine().trim();
            System.out.print("  Last name      : "); String lname = sc.nextLine().trim();
            System.out.print("  Email          : "); String email = sc.nextLine().trim();
            System.out.print("  Phone          : "); String phone = sc.nextLine().trim();
            System.out.print("  Year of study  : "); int year     = Integer.parseInt(sc.nextLine().trim());
            studentService.addStudent(no, fname, lname, email, phone, year);
            success("Student added successfully.");
        } catch (NumberFormatException e) {
            error("Year of study must be a number.");
        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    private void listStudents() {
        header("ALL STUDENTS");
        try {
            List<Student> students = studentService.getAllStudents();
            if (students.isEmpty()) { System.out.println("  No students found."); return; }
            System.out.printf("  %-6s %-15s %-25s %-30s %s%n", "ID", "Student No", "Name", "Email", "Year");
            System.out.println("  " + "-".repeat(90));
            for (Student s : students) {
                System.out.printf("  %-6d %-15s %-25s %-30s %d%n",
                        s.getStudentId(), s.getStudentNo(), s.getFullName(), s.getEmail(), s.getYearOfStudy());
            }
        } catch (Exception e) { error(e.getMessage()); }
    }

    private void searchStudents() {
        header("SEARCH STUDENTS");
        System.out.print("  Search term: "); String term = sc.nextLine().trim();
        try {
            List<Student> results = studentService.searchStudents(term);
            if (results.isEmpty()) { System.out.println("  No results found."); return; }
            results.forEach(s -> System.out.println("  " + s));
        } catch (Exception e) { error(e.getMessage()); }
    }

    private void updateStudent() {
        header("UPDATE STUDENT");
        try {
            System.out.print("  Student ID to update: "); int id = Integer.parseInt(sc.nextLine().trim());
            Student s = studentService.getStudentById(id);
            if (s == null) { error("Student not found."); return; }
            System.out.println("  Current: " + s);
            System.out.print("  New first name [" + s.getFirstName() + "]: "); String fn = sc.nextLine().trim();
            System.out.print("  New last name  [" + s.getLastName()  + "]: "); String ln = sc.nextLine().trim();
            System.out.print("  New email      [" + s.getEmail()     + "]: "); String em = sc.nextLine().trim();
            System.out.print("  New phone      [" + s.getPhone()     + "]: "); String ph = sc.nextLine().trim();
            System.out.print("  New year       [" + s.getYearOfStudy() + "]: "); String yr = sc.nextLine().trim();
            if (!fn.isBlank()) s.setFirstName(fn);
            if (!ln.isBlank()) s.setLastName(ln);
            if (!em.isBlank()) s.setEmail(em);
            if (!ph.isBlank()) s.setPhone(ph);
            if (!yr.isBlank()) s.setYearOfStudy(Integer.parseInt(yr));
            studentService.updateStudent(s);
            success("Student updated.");
        } catch (NumberFormatException e) { error("Invalid number format.");
        } catch (Exception e) { error(e.getMessage()); }
    }

    private void deleteStudent() {
        header("DELETE STUDENT");
        try {
            System.out.print("  Student ID to delete: "); int id = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Are you sure? (yes/no): "); String confirm = sc.nextLine().trim();
            if (!confirm.equalsIgnoreCase("yes")) { System.out.println("  Cancelled."); return; }
            studentService.deleteStudent(id);
            success("Student deleted.");
        } catch (NumberFormatException e) { error("Invalid ID.");
        } catch (Exception e) { error(e.getMessage()); }
    }

    // ══════════════════════════════════════════════════════════
    //  COURSE MENU
    // ══════════════════════════════════════════════════════════

    private void courseMenu() {
        boolean back = false;
        while (!back) {
            header("COURSE MANAGEMENT");
            System.out.println("  1. Add new course");
            System.out.println("  2. View all courses");
            System.out.println("  3. Update course");   // FIX 8: Added missing menu option
            System.out.println("  4. Delete course");
            System.out.println("  0. Back");
            prompt();
            switch (sc.nextLine().trim()) {
                case "1" -> addCourse();
                case "2" -> listCourses();
                case "3" -> updateCourse();   // FIX 8: Wired up new method
                case "4" -> deleteCourse();
                case "0" -> back = true;
                default  -> error("Invalid option.");
            }
        }
    }

    private void addCourse() {
        header("ADD COURSE");
        try {
            System.out.print("  Course code  : "); String code = sc.nextLine().trim();
            System.out.print("  Course name  : "); String name = sc.nextLine().trim();
            System.out.print("  Credits      : "); int credits = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Department   : "); String dept = sc.nextLine().trim();
            courseService.addCourse(code, name, credits, dept);
            success("Course added.");
        } catch (NumberFormatException e) { error("Credits must be a number.");
        } catch (Exception e) { error(e.getMessage()); }
    }

    private void listCourses() {
        header("ALL COURSES");
        try {
            List<Course> courses = courseService.getAllCourses();
            if (courses.isEmpty()) { System.out.println("  No courses found."); return; }
            System.out.printf("  %-5s %-10s %-45s %-8s %s%n", "ID", "Code", "Name", "Credits", "Department");
            System.out.println("  " + "-".repeat(85));
            for (Course c : courses) {
                System.out.printf("  %-5d %-10s %-45s %-8d %s%n",
                        c.getCourseId(), c.getCode(), c.getName(), c.getCredits(), c.getDepartment());
            }
        } catch (Exception e) { error(e.getMessage()); }
    }

    // FIX 8: Added missing updateCourse() UI method
    private void updateCourse() {
        header("UPDATE COURSE");
        try {
            System.out.print("  Course ID to update: "); int id = Integer.parseInt(sc.nextLine().trim());
            Course c = courseService.getCourseById(id);
            if (c == null) { error("Course not found."); return; }
            System.out.println("  Current: " + c);
            System.out.print("  New name       [" + c.getName()       + "]: "); String name = sc.nextLine().trim();
            System.out.print("  New credits    [" + c.getCredits()    + "]: "); String cred = sc.nextLine().trim();
            System.out.print("  New department [" + c.getDepartment() + "]: "); String dept = sc.nextLine().trim();
            if (!name.isBlank()) c.setName(name);
            if (!cred.isBlank()) c.setCredits(Integer.parseInt(cred));
            if (!dept.isBlank()) c.setDepartment(dept);
            courseService.updateCourse(c);
            success("Course updated.");
        } catch (NumberFormatException e) { error("Invalid number format.");
        } catch (Exception e) { error(e.getMessage()); }
    }

    private void deleteCourse() {
        header("DELETE COURSE");
        try {
            System.out.print("  Course ID to delete: "); int id = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Are you sure? (yes/no): "); String confirm = sc.nextLine().trim();
            if (!confirm.equalsIgnoreCase("yes")) { System.out.println("  Cancelled."); return; }
            courseService.deleteCourse(id);
            success("Course deleted.");
        } catch (NumberFormatException e) { error("Invalid ID.");
        } catch (Exception e) { error(e.getMessage()); }
    }

    // ══════════════════════════════════════════════════════════
    //  ENROLMENT MENU
    // ══════════════════════════════════════════════════════════

    private void enrolmentMenu() {
        boolean back = false;
        while (!back) {
            header("ENROLMENTS & GRADES");
            System.out.println("  1. Enrol student in course");
            System.out.println("  2. Record grade");
            System.out.println("  3. View all enrolments");
            System.out.println("  4. View enrolments by student");
            System.out.println("  5. View enrolments by course");
            System.out.println("  6. Remove enrolment");
            System.out.println("  0. Back");
            prompt();
            switch (sc.nextLine().trim()) {
                case "1" -> enrolStudent();
                case "2" -> recordGrade();
                case "3" -> viewAllEnrolments();
                case "4" -> viewEnrolmentsByStudent();
                case "5" -> viewEnrolmentsByCourse();
                case "6" -> removeEnrolment();
                case "0" -> back = true;
                default  -> error("Invalid option.");
            }
        }
    }

    private void enrolStudent() {
        header("ENROL STUDENT");
        try {
            listStudents();
            System.out.print("\n  Student ID  : "); int sid = Integer.parseInt(sc.nextLine().trim());
            listCourses();
            System.out.print("\n  Course ID   : "); int cid = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Semester (1/2/S): "); String sem = sc.nextLine().trim();
            System.out.print("  Year        : "); int year = Integer.parseInt(sc.nextLine().trim());
            int eid = enrolmentService.enrolStudent(sid, cid, sem, year);
            success("Enrolment created. Enrolment ID: " + eid);
        } catch (NumberFormatException e) { error("Invalid number.");
        } catch (Exception e) { error(e.getMessage()); }
    }

    private void recordGrade() {
        header("RECORD GRADE");
        try {
            System.out.print("  Enrolment ID : "); int eid  = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Mark (0-100) : "); double m = Double.parseDouble(sc.nextLine().trim());
            enrolmentService.recordGrade(eid, m);
            success("Grade recorded: " + m + "% (" + com.studentms.dao.EnrolmentDAO.calculateGrade(m) + ")");
        } catch (NumberFormatException e) { error("Invalid number.");
        } catch (Exception e) { error(e.getMessage()); }
    }

    private void viewAllEnrolments() {
        header("ALL ENROLMENTS");
        try {
            List<Enrolment> list = enrolmentService.getAll();
            printEnrolments(list);
        } catch (Exception e) { error(e.getMessage()); }
    }

    private void viewEnrolmentsByStudent() {
        header("ENROLMENTS BY STUDENT");
        try {
            System.out.print("  Student ID: "); int id = Integer.parseInt(sc.nextLine().trim());
            printEnrolments(enrolmentService.getByStudent(id));
        } catch (NumberFormatException e) { error("Invalid ID.");
        } catch (Exception e) { error(e.getMessage()); }
    }

    private void viewEnrolmentsByCourse() {
        header("ENROLMENTS BY COURSE");
        try {
            System.out.print("  Course ID: "); int id = Integer.parseInt(sc.nextLine().trim());
            printEnrolments(enrolmentService.getByCourse(id));
        } catch (NumberFormatException e) { error("Invalid ID.");
        } catch (Exception e) { error(e.getMessage()); }
    }

    private void removeEnrolment() {
        header("REMOVE ENROLMENT");
        try {
            System.out.print("  Enrolment ID: "); int id = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Are you sure? (yes/no): "); String confirm = sc.nextLine().trim();
            if (!confirm.equalsIgnoreCase("yes")) { System.out.println("  Cancelled."); return; }
            enrolmentService.unenrol(id);
            success("Enrolment removed.");
        } catch (NumberFormatException e) { error("Invalid ID.");
        } catch (Exception e) { error(e.getMessage()); }
    }

    // ══════════════════════════════════════════════════════════
    //  REPORTS MENU
    // ══════════════════════════════════════════════════════════

    private void reportsMenu() {
        header("REPORTS");
        System.out.println("  Course Statistics (average, min, max grades per course):\n");
        try {
            enrolmentService.printCourseStats();
        } catch (Exception e) { error(e.getMessage()); }
        System.out.println();
        System.out.print("  Press ENTER to continue..."); sc.nextLine();
    }

    // ══════════════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════════════

    private void printEnrolments(List<Enrolment> list) {
        if (list.isEmpty()) { System.out.println("  No enrolments found."); return; }
        System.out.printf("  %-6s %-25s %-10s %-35s %-8s %s%n",
                "EID", "Student", "Code", "Course", "Sem/Yr", "Grade");
        System.out.println("  " + "-".repeat(100));
        for (Enrolment e : list) {
            String grade = (e.getMark() != null)
                    ? String.format("%.1f%% (%s)", e.getMark(), e.getGradeLetter()) : "-";
            System.out.printf("  %-6d %-25s %-10s %-35s %-8s %s%n",
                    e.getEnrolmentId(), e.getStudentName(), e.getCourseCode(),
                    e.getCourseName(), e.getSemester() + "/" + e.getYear(), grade);
        }
    }

    private void printMainMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║        MAIN MENU                     ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. Students                         ║");
        System.out.println("║  2. Courses                          ║");
        System.out.println("║  3. Enrolments & Grades              ║");
        System.out.println("║  4. Reports                          ║");
        System.out.println("║  0. Exit                             ║");
        System.out.println("╚══════════════════════════════════════╝");
        prompt();
    }

    private void printBanner() {
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║   STUDENT MANAGEMENT SYSTEM                  ║");
        System.out.println("║   Thando Cebo Melusi Ngcobo                  ║");
        System.out.println("║   BSc Computer Science — UKZN                ║");
        System.out.println("╚══════════════════════════════════════════════╝");
    }

    private void header(String title) {
        System.out.println("\n  ── " + title + " " + "─".repeat(Math.max(0, 40 - title.length())));
    }

    private void prompt()            { System.out.print("\n  > "); }
    private void success(String msg) { System.out.println("\n  ✔  " + msg); }
    private void error(String msg)   { System.out.println("\n  ✖  ERROR: " + msg); }
}
