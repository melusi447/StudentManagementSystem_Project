package com.studentms.service;

import com.studentms.dao.CourseDAO;
import com.studentms.dao.EnrolmentDAO;
import com.studentms.dao.StudentDAO;
import com.studentms.model.Course;
import com.studentms.model.Enrolment;
import com.studentms.model.Student;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for Enrolment business rules.
 *
 * FIX 7: Corrected semester validation — was using equalsIgnoreCase("S") as if
 *        it were a third option, but the error message said "S (semester)".
 *        Standardised to allow "1", "2", or "S" (Summer semester).
 *        Also fixed the validation to be case-insensitive throughout and
 *        store the semester in uppercase for consistency.
 */
public class EnrolmentService {

    private final EnrolmentDAO enrolmentDAO = new EnrolmentDAO();
    private final StudentDAO   studentDAO   = new StudentDAO();
    private final CourseDAO    courseDAO    = new CourseDAO();

    public int enrolStudent(int studentId, int courseId, String semester, int year) throws Exception {
        Student s = studentDAO.findById(studentId);
        if (s == null) throw new Exception("Student ID " + studentId + " not found.");

        Course c = courseDAO.findById(courseId);
        if (c == null) throw new Exception("Course ID " + courseId + " not found.");

        // FIX 7: Normalise to uppercase then validate, so "1","2","s","S" all work
        if (semester == null || semester.isBlank())
            throw new Exception("Semester is required.");
        String sem = semester.trim().toUpperCase();
        if (!sem.equals("1") && !sem.equals("2") && !sem.equals("S"))
            throw new Exception("Semester must be '1', '2', or 'S' (Summer).");

        if (year < 2000 || year > 2100)
            throw new Exception("Invalid year. Must be between 2000 and 2100.");

        Enrolment e = new Enrolment(studentId, courseId, sem, year);
        int id = enrolmentDAO.enrol(e);
        if (id < 0) throw new Exception("Enrolment failed.");
        return id;
    }

    public void recordGrade(int enrolmentId, double mark) throws Exception {
        if (mark < 0 || mark > 100) throw new Exception("Mark must be between 0 and 100.");
        if (!enrolmentDAO.recordGrade(enrolmentId, mark))
            throw new Exception("Enrolment ID " + enrolmentId + " not found.");
    }

    public List<Enrolment> getAll()                    throws SQLException { return enrolmentDAO.findAll(); }
    public List<Enrolment> getByStudent(int studentId) throws SQLException { return enrolmentDAO.findByStudent(studentId); }
    public List<Enrolment> getByCourse(int courseId)   throws SQLException { return enrolmentDAO.findByCourse(courseId); }

    public void printCourseStats() throws SQLException { enrolmentDAO.printCourseAverages(); }

    public void unenrol(int enrolmentId) throws Exception {
        if (!enrolmentDAO.unenrol(enrolmentId))
            throw new Exception("Enrolment ID " + enrolmentId + " not found.");
    }
}
