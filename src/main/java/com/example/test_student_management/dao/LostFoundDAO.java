package com.example.test_student_management.dao;

import com.example.test_student_management.model.LostFoundItem;
import com.example.test_student_management.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LostFoundDAO {

    // ── Map ResultSet row → LostFoundItem ───────────────────
    private LostFoundItem map(ResultSet rs) throws SQLException {
        Timestamp claimedAtTs = rs.getTimestamp("claimed_at");
        return new LostFoundItem(
                rs.getInt("id"),
                rs.getString("item_name"),
                rs.getString("description"),
                rs.getString("category"),
                rs.getString("status"),
                rs.getString("location"),
                rs.getString("reported_by"),
                rs.getTimestamp("reported_at").toLocalDateTime(),
                rs.getString("claimed_by"),
                claimedAtTs != null ? claimedAtTs.toLocalDateTime() : null,
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime()
        );
    }

    // ── READ ALL ─────────────────────────────────────────────
    public List<LostFoundItem> findAll() throws SQLException {
        List<LostFoundItem> list = new ArrayList<>();
        String sql = "SELECT * FROM lost_found_items ORDER BY reported_at DESC";
        try (Connection c  = DatabaseConnection.getConnection();
             Statement  s  = c.createStatement();
             ResultSet  rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    // ── READ BY STATUS ───────────────────────────────────────
    public List<LostFoundItem> findByStatus(String status) throws SQLException {
        List<LostFoundItem> list = new ArrayList<>();
        String sql = "SELECT * FROM lost_found_items WHERE status = ? ORDER BY reported_at DESC";
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // ── READ BY REPORTER ─────────────────────────────────────
    public List<LostFoundItem> findByReporter(String studentNumber) throws SQLException {
        List<LostFoundItem> list = new ArrayList<>();
        String sql = "SELECT * FROM lost_found_items WHERE reported_by = ? ORDER BY reported_at DESC";
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // ── READ BY ID ───────────────────────────────────────────
    public LostFoundItem findById(int id) throws SQLException {
        String sql = "SELECT * FROM lost_found_items WHERE id = ?";
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    // ── CREATE ───────────────────────────────────────────────
    public boolean insert(LostFoundItem item) throws SQLException {
        String sql = """
                INSERT INTO lost_found_items
                    (item_name, description, category, status, location, reported_by)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getItemName());
            ps.setString(2, item.getDescription());
            ps.setString(3, item.getCategory());
            ps.setString(4, item.getStatus());
            ps.setString(5, item.getLocation());
            ps.setString(6, item.getReportedBy());
            return ps.executeUpdate() > 0;
        }
    }

    // ── UPDATE STATUS ────────────────────────────────────────
    public boolean updateStatus(int id, String newStatus) throws SQLException {
        String sql = "UPDATE lost_found_items SET status = ? WHERE id = ?";
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt   (2, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ── CLAIM ITEM ───────────────────────────────────────────
    public boolean claimItem(int id, String claimedByStudentNumber) throws SQLException {
        String sql = """
                UPDATE lost_found_items
                SET status = 'claimed', claimed_by = ?, claimed_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, claimedByStudentNumber);
            ps.setInt   (2, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ───────────────────────────────────────────────
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM lost_found_items WHERE id = ?";
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
