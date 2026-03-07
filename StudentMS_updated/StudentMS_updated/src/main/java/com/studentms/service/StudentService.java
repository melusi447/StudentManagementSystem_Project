package com.studentms.service;

import com.studentms.dao.StudentDAO;
import com.studentms.model.Student;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer — validates business rules before delegating to DAO.
 * The UI talks to the Service; the Service talks to the DAO.
 * This implements the SOLID Open/Closed principle: you can add new
 * validation rules here without changing the DAO or UI.
 */
public class StudentService {

    private final StudentDAO dao = new StudentDAO();

    public void addStudent(String studentNo, String firstName, String lastName,
                           String email, String phone, int year) throws Exception {
        if (studentNo == null || studentNo.isBlank())  throw new Exception("Student number is required.");
        if (firstName == null || firstName.isBlank())  throw new Exception("First name is required.");
        if (lastName  == null || lastName.isBlank())   throw new Exception("Last name is required.");
        if (email     == null || !email.contains("@")) throw new Exception("A valid email address is required.");
        if (year < 1 || year > 4)                      throw new Exception("Year of study must be between 1 and 4.");

        if (dao.findByStudentNo(studentNo) != null)
            throw new Exception("A student with number '" + studentNo + "' already exists.");

        Student s = new Student(studentNo, firstName, lastName, email, phone, year);
        if (!dao.insert(s)) throw new Exception("Failed to save student to database.");
    }

    public List<Student> getAllStudents() throws SQLException {
        return dao.findAll();
    }

    public Student getStudentById(int id) throws SQLException {
        return dao.findById(id);
    }

    public List<Student> searchStudents(String term) throws SQLException {
        return dao.search(term);
    }

    public void updateStudent(Student s) throws Exception {
        if (s.getFirstName().isBlank() || s.getLastName().isBlank())
            throw new Exception("Name fields cannot be empty.");
        if (!s.getEmail().contains("@"))
            throw new Exception("Invalid email address.");
        if (!dao.update(s)) throw new Exception("Student not found or update failed.");
    }

    public void deleteStudent(int id) throws Exception {
        if (!dao.delete(id)) throw new Exception("Student not found.");
    }
}
