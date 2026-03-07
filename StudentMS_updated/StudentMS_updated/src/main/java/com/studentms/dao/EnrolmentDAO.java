package com.studentms.dao;

import com.studentms.db.DatabaseConnection;
import com.studentms.model.Enrolment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * EnrolmentDAO — demonstrates complex multi-table JOIN queries
 * to retrieve related data from students, courses, enrolments, and grades.
 */
public class EnrolmentDAO {

    // ── ENROL ─────────────────────────────────────────────────

    public int enrol(Enrolment e) throws SQLException {
        String sql = "INSERT INTO enrolments (student_id, course_id, semester, year) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getInstance()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, e.getStudentId());
            ps.setInt   (2, e.getCourseId());
            ps.setString(3, e.getSemester());
            ps.setInt   (4, e.getYear());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    // ── RECORD GRADE ─────────────────────────────────────────

    /**
     * FIX 3: Replaced deprecated VALUES() alias syntax with explicit alias syntax.
     * VALUES(col) in ON DUPLICATE KEY UPDATE was deprecated in MySQL 8.0.20.
     * The correct replacement uses a row alias: INSERT ... AS new ON DUPLICATE KEY UPDATE col = new.col
     */
    public boolean recordGrade(int enrolmentId, double mark) throws SQLException {
        String letter = calculateGrade(mark);
        String sql = "INSERT INTO grades (enrolment_id, mark, grade_letter) VALUES (?, ?, ?) AS new_grade " +
                     "ON DUPLICATE KEY UPDATE mark = new_grade.mark, grade_letter = new_grade.grade_letter";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt   (1, enrolmentId);
            ps.setDouble(2, mark);
            ps.setString(3, letter);
            return ps.executeUpdate() > 0;
        }
    }

    // ── QUERIES ───────────────────────────────────────────────

    /**
     * All enrolments with student and course info joined — 4-table JOIN.
     */
    public List<Enrolment> findAll() throws SQLException {
        String sql =
            "SELECT e.enrolment_id, e.student_id, e.course_id, e.semester, e.year, " +
            "       CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
            "       c.code AS course_code, c.name AS course_name, " +
            "       g.mark, g.grade_letter " +
            "FROM enrolments e " +
            "JOIN students s ON s.student_id = e.student_id " +
            "JOIN courses  c ON c.course_id  = e.course_id " +
            "LEFT JOIN grades g ON g.enrolment_id = e.enrolment_id " +
            "ORDER BY e.year DESC, e.semester, s.last_name";
        return query(sql);
    }

    /**
     * All enrolments for a specific student (with their grades).
     */
    public List<Enrolment> findByStudent(int studentId) throws SQLException {
        String sql =
            "SELECT e.enrolment_id, e.student_id, e.course_id, e.semester, e.year, " +
            "       CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
            "       c.code AS course_code, c.name AS course_name, " +
            "       g.mark, g.grade_letter " +
            "FROM enrolments e " +
            "JOIN students s ON s.student_id = e.student_id " +
            "JOIN courses  c ON c.course_id  = e.course_id " +
            "LEFT JOIN grades g ON g.enrolment_id = e.enrolment_id " +
            "WHERE e.student_id = ? " +
            "ORDER BY e.year DESC, e.semester";
        return queryWithParam(sql, studentId);
    }

    /**
     * All students enrolled in a specific course.
     */
    public List<Enrolment> findByCourse(int courseId) throws SQLException {
        String sql =
            "SELECT e.enrolment_id, e.student_id, e.course_id, e.semester, e.year, " +
            "       CONCAT(s.first_name, ' ', s.last_name) AS student_name, " +
            "       c.code AS course_code, c.name AS course_name, " +
            "       g.mark, g.grade_letter " +
            "FROM enrolments e " +
            "JOIN students s ON s.student_id = e.student_id " +
            "JOIN courses  c ON c.course_id  = e.course_id " +
            "LEFT JOIN grades g ON g.enrolment_id = e.enrolment_id " +
            "WHERE e.course_id = ? " +
            "ORDER BY s.last_name, s.first_name";
        return queryWithParam(sql, courseId);
    }

    /**
     * Average grade per course — aggregate query with GROUP BY.
     *
     * FIX 4: wasNull() was being called once at the END after reading avg, min, AND max.
     * wasNull() only reflects the LAST column read — so avg and min null-checks were wrong.
     * Fix: read each value and check wasNull() immediately after each individual getDouble().
     */
    public void printCourseAverages() throws SQLException {
        String sql =
            "SELECT c.code, c.name, " +
            "       COUNT(e.enrolment_id) AS enrolments, " +
            "       AVG(g.mark) AS avg_mark, " +
            "       MIN(g.mark) AS min_mark, " +
            "       MAX(g.mark) AS max_mark " +
            "FROM courses c " +
            "LEFT JOIN enrolments e ON e.course_id = c.course_id " +
            "LEFT JOIN grades g     ON g.enrolment_id = e.enrolment_id " +
            "GROUP BY c.course_id " +
            "ORDER BY avg_mark DESC";

        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-10s %-40s %10s %8s %8s %8s%n",
                    "Code", "Course", "Enrolled", "Avg", "Min", "Max");
            System.out.println("-".repeat(80));

            while (rs.next()) {
                // FIX 4: Read each column and call wasNull() immediately after each read
                double avg = rs.getDouble("avg_mark");
                boolean avgNull = rs.wasNull();

                double min = rs.getDouble("min_mark");
                boolean minNull = rs.wasNull();

                double max = rs.getDouble("max_mark");
                boolean maxNull = rs.wasNull();

                System.out.printf("%-10s %-40s %10d %8s %8s %8s%n",
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getInt("enrolments"),
                        avgNull ? "N/A" : String.format("%.1f", avg),
                        minNull ? "N/A" : String.format("%.1f", min),
                        maxNull ? "N/A" : String.format("%.1f", max));
            }
        }
    }

    public boolean unenrol(int enrolmentId) throws SQLException {
        String sql = "DELETE FROM enrolments WHERE enrolment_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, enrolmentId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── HELPERS ───────────────────────────────────────────────

    private List<Enrolment> query(String sql) throws SQLException {
        List<Enrolment> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapJoined(rs));
        }
        return list;
    }

    private List<Enrolment> queryWithParam(String sql, int param) throws SQLException {
        List<Enrolment> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapJoined(rs));
            }
        }
        return list;
    }

    private Enrolment mapJoined(ResultSet rs) throws SQLException {
        Enrolment e = new Enrolment();
        e.setEnrolmentId(rs.getInt   ("enrolment_id"));
        e.setStudentId  (rs.getInt   ("student_id"));
        e.setCourseId   (rs.getInt   ("course_id"));
        e.setSemester   (rs.getString("semester"));
        e.setYear       (rs.getInt   ("year"));
        e.setStudentName(rs.getString("student_name"));
        e.setCourseCode (rs.getString("course_code"));
        e.setCourseName (rs.getString("course_name"));
        double mark = rs.getDouble("mark");
        if (!rs.wasNull()) {
            e.setMark(mark);
            e.setGradeLetter(rs.getString("grade_letter"));
        }
        return e;
    }

    public static String calculateGrade(double mark) {
        if (mark >= 75) return "D";   // Distinction
        if (mark >= 60) return "M";   // Merit
        if (mark >= 50) return "P";   // Pass
        return "F";                   // Fail
    }
}
