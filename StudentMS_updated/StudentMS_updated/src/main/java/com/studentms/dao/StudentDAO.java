package com.studentms.dao;

import com.studentms.db.DatabaseConnection;
import com.studentms.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Student entities.
 * Encapsulates all SQL for the students table — service layer never
 * touches raw SQL (separation of concerns / SOLID Single Responsibility).
 */
public class StudentDAO {

    // ── CREATE ────────────────────────────────────────────────

    public boolean insert(Student s) throws SQLException {
        String sql = "INSERT INTO students (student_no, first_name, last_name, email, phone, year_of_study) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, s.getStudentNo());
            ps.setString(2, s.getFirstName());
            ps.setString(3, s.getLastName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getPhone());
            ps.setInt   (6, s.getYearOfStudy());
            return ps.executeUpdate() > 0;
        }
    }

    // ── READ ──────────────────────────────────────────────────

    public List<Student> findAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY last_name, first_name";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Student findById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Student findByStudentNo(String no) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_no = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Student> search(String term) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE first_name LIKE ? OR last_name LIKE ? OR student_no LIKE ? OR email LIKE ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            String like = "%" + term + "%";
            ps.setString(1, like); ps.setString(2, like);
            ps.setString(3, like); ps.setString(4, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // ── UPDATE ────────────────────────────────────────────────

    public boolean update(Student s) throws SQLException {
        String sql = "UPDATE students SET first_name=?, last_name=?, email=?, phone=?, year_of_study=? " +
                     "WHERE student_id=?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getPhone());
            ps.setInt   (5, s.getYearOfStudy());
            ps.setInt   (6, s.getStudentId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ────────────────────────────────────────────────

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ── HELPER ───────────────────────────────────────────────

    private Student map(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId  (rs.getInt   ("student_id"));
        s.setStudentNo  (rs.getString("student_no"));
        s.setFirstName  (rs.getString("first_name"));
        s.setLastName   (rs.getString("last_name"));
        s.setEmail      (rs.getString("email"));
        s.setPhone      (rs.getString("phone"));
        s.setYearOfStudy(rs.getInt   ("year_of_study"));
        return s;
    }
}
