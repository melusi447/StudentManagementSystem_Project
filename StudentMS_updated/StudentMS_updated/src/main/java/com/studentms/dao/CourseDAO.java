package com.studentms.dao;

import com.studentms.db.DatabaseConnection;
import com.studentms.model.Course;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Course entities.
 *
 * FIX 5: Added missing update() method. Without it, courses could never be
 *         edited after creation — the CourseService and ConsoleUI both need it.
 */
public class CourseDAO {

    public boolean insert(Course c) throws SQLException {
        String sql = "INSERT INTO courses (code, name, credits, department) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, c.getCode());
            ps.setString(2, c.getName());
            ps.setInt   (3, c.getCredits());
            ps.setString(4, c.getDepartment());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Course> findAll() throws SQLException {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY code";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Course findById(int id) throws SQLException {
        String sql = "SELECT * FROM courses WHERE course_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Course findByCode(String code) throws SQLException {
        String sql = "SELECT * FROM courses WHERE code = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    // FIX 5: Added missing update() method
    public boolean update(Course c) throws SQLException {
        String sql = "UPDATE courses SET name=?, credits=?, department=? WHERE course_id=?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setInt   (2, c.getCredits());
            ps.setString(3, c.getDepartment());
            ps.setInt   (4, c.getCourseId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM courses WHERE course_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Course map(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setCourseId  (rs.getInt   ("course_id"));
        c.setCode      (rs.getString("code"));
        c.setName      (rs.getString("name"));
        c.setCredits   (rs.getInt   ("credits"));
        c.setDepartment(rs.getString("department"));
        return c;
    }
}
