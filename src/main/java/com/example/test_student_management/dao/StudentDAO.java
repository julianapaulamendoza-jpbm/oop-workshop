package com.example.test_student_management.dao;

import com.example.test_student_management.model.Student;
import com.example.test_student_management.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // ── Map ResultSet row → Student ──────────────────────────
    private Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_number"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("course"),
                rs.getInt("year_level"),
                rs.getString("email"),
                rs.getString("phone")
        );
    }

    // ── READ ALL ─────────────────────────────────────────────
    public List<Student> findAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY student_number";
        try (Connection c = DatabaseConnection.getConnection();
             Statement  s = c.createStatement();
             ResultSet  rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    // ── READ BY ID ───────────────────────────────────────────
    public Student findById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    // ── READ BY STUDENT NUMBER ───────────────────────────────
    public Student findByStudentNumber(String studentNumber) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_number = ?";
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    // ── CREATE ───────────────────────────────────────────────
    public boolean insert(Student s) throws SQLException {
        String sql = """
                INSERT INTO students (student_number, first_name, last_name,
                                      course, year_level, email, phone)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getFirstName());
            ps.setString(3, s.getLastName());
            ps.setString(4, s.getCourse());
            ps.setInt   (5, s.getYearLevel());
            ps.setString(6, s.getEmail());
            ps.setString(7, s.getPhone());
            return ps.executeUpdate() > 0;
        }
    }

    // ── UPDATE ───────────────────────────────────────────────
    public boolean update(Student s) throws SQLException {
        String sql = """
                UPDATE students
                SET student_number = ?, first_name = ?, last_name = ?,
                    course = ?, year_level = ?, email = ?, phone = ?
                WHERE id = ?
                """;
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getFirstName());
            ps.setString(3, s.getLastName());
            ps.setString(4, s.getCourse());
            ps.setInt   (5, s.getYearLevel());
            ps.setString(6, s.getEmail());
            ps.setString(7, s.getPhone());
            ps.setInt   (8, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ───────────────────────────────────────────────
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
