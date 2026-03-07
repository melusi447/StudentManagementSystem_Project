package com.studentms.service;

import com.studentms.dao.CourseDAO;
import com.studentms.model.Course;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for Course business rules.
 *
 * FIX 6: Added missing updateCourse() method to match the new CourseDAO.update().
 */
public class CourseService {

    private final CourseDAO dao = new CourseDAO();

    public void addCourse(String code, String name, int credits, String department) throws Exception {
        if (code == null || code.isBlank())             throw new Exception("Course code is required.");
        if (name == null || name.isBlank())             throw new Exception("Course name is required.");
        if (credits <= 0)                               throw new Exception("Credits must be a positive number.");
        if (department == null || department.isBlank()) throw new Exception("Department is required.");
        if (dao.findByCode(code) != null)               throw new Exception("Course code '" + code + "' already exists.");

        Course c = new Course(code.toUpperCase(), name, credits, department);
        if (!dao.insert(c)) throw new Exception("Failed to save course.");
    }

    public List<Course> getAllCourses() throws SQLException { return dao.findAll(); }
    public Course getCourseById(int id) throws SQLException { return dao.findById(id); }

    // FIX 6: Added missing updateCourse() method
    public void updateCourse(Course c) throws Exception {
        if (c.getName() == null || c.getName().isBlank()) throw new Exception("Course name cannot be empty.");
        if (c.getCredits() <= 0)                          throw new Exception("Credits must be a positive number.");
        if (c.getDepartment() == null || c.getDepartment().isBlank()) throw new Exception("Department cannot be empty.");
        if (!dao.update(c)) throw new Exception("Course not found or update failed.");
    }

    public void deleteCourse(int id) throws Exception {
        if (!dao.delete(id)) throw new Exception("Course not found.");
    }
}
