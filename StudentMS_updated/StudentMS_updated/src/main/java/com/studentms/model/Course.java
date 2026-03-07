package com.studentms.model;

public class Course {

    private int    courseId;
    private String code;
    private String name;
    private int    credits;
    private String department;

    public Course() {}

    public Course(String code, String name, int credits, String department) {
        this.code       = code;
        this.name       = name;
        this.credits    = credits;
        this.department = department;
    }

    public int    getCourseId()   { return courseId; }
    public void   setCourseId(int id) { this.courseId = id; }

    public String getCode()       { return code; }
    public void   setCode(String c) { this.code = c; }

    public String getName()       { return name; }
    public void   setName(String n) { this.name = n; }

    public int    getCredits()    { return credits; }
    public void   setCredits(int c) { this.credits = c; }

    public String getDepartment() { return department; }
    public void   setDepartment(String d) { this.department = d; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%d credits) — %s", code, name, credits, department);
    }
}
