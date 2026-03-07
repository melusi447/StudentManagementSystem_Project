package com.studentms.model;

public class Enrolment {

    private int    enrolmentId;
    private int    studentId;
    private int    courseId;
    private String semester;
    private int    year;

    // Joined display fields
    private String studentName;
    private String courseCode;
    private String courseName;
    private Double mark;
    private String gradeLetter;

    public Enrolment() {}

    public Enrolment(int studentId, int courseId, String semester, int year) {
        this.studentId = studentId;
        this.courseId  = courseId;
        this.semester  = semester;
        this.year      = year;
    }

    public int    getEnrolmentId()  { return enrolmentId; }
    public void   setEnrolmentId(int id) { this.enrolmentId = id; }

    public int    getStudentId()    { return studentId; }
    public void   setStudentId(int id) { this.studentId = id; }

    public int    getCourseId()     { return courseId; }
    public void   setCourseId(int id) { this.courseId = id; }

    public String getSemester()     { return semester; }
    public void   setSemester(String s) { this.semester = s; }

    public int    getYear()         { return year; }
    public void   setYear(int y)    { this.year = y; }

    public String getStudentName()  { return studentName; }
    public void   setStudentName(String n) { this.studentName = n; }

    public String getCourseCode()   { return courseCode; }
    public void   setCourseCode(String c) { this.courseCode = c; }

    public String getCourseName()   { return courseName; }
    public void   setCourseName(String n) { this.courseName = n; }

    public Double getMark()         { return mark; }
    public void   setMark(Double m) { this.mark = m; }

    public String getGradeLetter()  { return gradeLetter; }
    public void   setGradeLetter(String g) { this.gradeLetter = g; }

    @Override
    public String toString() {
        String grade = (mark != null) ? String.format("%.1f%% (%s)", mark, gradeLetter) : "Not graded";
        return String.format("%s | %s %s | Sem %s %d | %s",
                studentName, courseCode, courseName, semester, year, grade);
    }
}
