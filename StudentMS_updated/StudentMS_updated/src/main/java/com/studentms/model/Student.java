package com.studentms.model;

/**
 * Represents a student record — plain data object (model layer in MVC).
 */
public class Student {

    private int    studentId;
    private String studentNo;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private int    yearOfStudy;

    public Student() {}

    public Student(String studentNo, String firstName, String lastName,
                   String email, String phone, int yearOfStudy) {
        this.studentNo   = studentNo;
        this.firstName   = firstName;
        this.lastName    = lastName;
        this.email       = email;
        this.phone       = phone;
        this.yearOfStudy = yearOfStudy;
    }

    // ── Getters & Setters ──────────────────────────────────────

    public int    getStudentId()   { return studentId; }
    public void   setStudentId(int id) { this.studentId = id; }

    public String getStudentNo()   { return studentNo; }
    public void   setStudentNo(String n) { this.studentNo = n; }

    public String getFirstName()   { return firstName; }
    public void   setFirstName(String n) { this.firstName = n; }

    public String getLastName()    { return lastName; }
    public void   setLastName(String n) { this.lastName = n; }

    public String getFullName()    { return firstName + " " + lastName; }

    public String getEmail()       { return email; }
    public void   setEmail(String e) { this.email = e; }

    public String getPhone()       { return phone; }
    public void   setPhone(String p) { this.phone = p; }

    public int    getYearOfStudy() { return yearOfStudy; }
    public void   setYearOfStudy(int y) { this.yearOfStudy = y; }

    @Override
    public String toString() {
        return String.format("[%s] %s %s | Year %d | %s",
                studentNo, firstName, lastName, yearOfStudy, email);
    }
}
