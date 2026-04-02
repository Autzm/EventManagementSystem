package com.eventapp.service;

import com.eventapp.database.DatabaseConnection;
import com.eventapp.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AuthService {

    // ── Password validation ──────────────────────────────────────────────────
    // Returns null if valid, or an error message string if invalid.
    public static String validatePassword(String password) {
        if (password == null || password.length() < 8) {
            return "Password must be at least 8 characters.";
        }
        boolean hasUpper  = password.chars().anyMatch(Character::isUpperCase);
        boolean hasDigit  = password.chars().anyMatch(Character::isDigit);
        if (!hasUpper) {
            return "Password must contain at least one uppercase letter.";
        }
        if (!hasDigit) {
            return "Password must contain at least one number.";
        }
        return null; // valid
    }

    // ── Login ────────────────────────────────────────────────────────────────
    // Returns the User if credentials match AND account is approved.
    // Returns null with the reason encoded separately — callers use loginResult().
    public static User login(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, email);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getInt("approved") == 1
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // ── Register ─────────────────────────────────────────────────────────────
    // Audience: approved immediately (approved = 1).
    // Volunteer: approved = 0, must wait for admin approval.
    // Returns null on success, or an error message string on failure.
    public static String register(String email, String password, String role) {
        if (!"volunteer".equals(role) && !"audience".equals(role)) {
            return "Invalid role.";
        }

        String pwError = validatePassword(password);
        if (pwError != null) return pwError;

        String checkSql  = "SELECT id FROM users WHERE email = ?";
        // volunteers start as approved=0, audience as approved=1
        String insertSql = "INSERT INTO users (email, password, role, approved) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkPst  = conn.prepareStatement(checkSql);
             PreparedStatement insertPst = conn.prepareStatement(insertSql)) {

            checkPst.setString(1, email);
            if (checkPst.executeQuery().next()) {
                return "This email is already registered.";
            }

            int approved = "volunteer".equals(role) ? 0 : 1;
            insertPst.setString(1, email);
            insertPst.setString(2, password);
            insertPst.setString(3, role);
            insertPst.setInt(4, approved);
            insertPst.executeUpdate();
            return null; // success

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Registration failed. Please try again.";
    }

    // ── Volunteer approval (admin actions) ───────────────────────────────────
    public static List<User> getPendingVolunteers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'volunteer' AND approved = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                list.add(new User(rs.getInt("id"), rs.getString("email"),
                        rs.getString("password"), rs.getString("role"), false));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public static void approveVolunteer(int userId) {
        String sql = "UPDATE users SET approved = 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, userId);
            pst.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void rejectVolunteer(int userId) {
        String sql = "DELETE FROM users WHERE id = ? AND role = 'volunteer' AND approved = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, userId);
            pst.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ── Fetch helpers ────────────────────────────────────────────────────────
    public static List<User> getVolunteers() {
        return getUsersByRole("volunteer", true); // only approved
    }

    public static List<User> getAudienceUsers() {
        return getUsersByRole("audience", true);
    }

    private static List<User> getUsersByRole(String role, boolean approvedOnly) {
        List<User> list = new ArrayList<>();
        String sql = approvedOnly
                ? "SELECT * FROM users WHERE role = ? AND approved = 1"
                : "SELECT * FROM users WHERE role = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, role);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                list.add(new User(rs.getInt("id"), rs.getString("email"),
                        rs.getString("password"), rs.getString("role"),
                        rs.getInt("approved") == 1));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}
