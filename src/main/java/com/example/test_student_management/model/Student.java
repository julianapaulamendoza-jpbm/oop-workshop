package com.example.test_student_management.model;

public class Student {

    private int    id;
    private String studentNumber;
    private String firstName;
    private String lastName;
    private String course;
    private int    yearLevel;
    private String email;
    private String phone;

    public Student() {}

    public Student(int id, String studentNumber, String firstName, String lastName,
                   String course, int yearLevel, String email, String phone) {
        this.id            = id;
        this.studentNumber = studentNumber;
        this.firstName     = firstName;
        this.lastName      = lastName;
        this.course        = course;
        this.yearLevel     = yearLevel;
        this.email         = email;
        this.phone         = phone;
    }

    // ── Getters ──────────────────────────────────────────────
    public int    getId()            { return id; }
    public String getStudentNumber() { return studentNumber; }
    public String getFirstName()     { return firstName; }
    public String getLastName()      { return lastName; }
    public String getCourse()        { return course; }
    public int    getYearLevel()     { return yearLevel; }
    public String getEmail()         { return email; }
    public String getPhone()         { return phone; }

    // ── Setters ──────────────────────────────────────────────
    public void setId(int id)                      { this.id = id; }
    public void setStudentNumber(String sn)        { this.studentNumber = sn; }
    public void setFirstName(String firstName)     { this.firstName = firstName; }
    public void setLastName(String lastName)       { this.lastName = lastName; }
    public void setCourse(String course)           { this.course = course; }
    public void setYearLevel(int yearLevel)        { this.yearLevel = yearLevel; }
    public void setEmail(String email)             { this.email = email; }
    public void setPhone(String phone)             { this.phone = phone; }

    @Override
    public String toString() {
        return studentNumber + " – " + firstName + " " + lastName;
    }
}
