package com.eventapp.service;

import com.eventapp.database.DatabaseConnection;
import com.eventapp.model.Event;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EventService {

    public static void addEvent(String name, String date) {
        String sql = "INSERT INTO events (name, date) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, date);
            pst.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateEvent(int id, String name, String date) {
        String sql = "UPDATE events SET name = ?, date = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, date);
            pst.setInt(3, id);
            pst.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteEvent(int id) {
        String sql = "DELETE FROM events WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id);
            pst.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                events.add(new Event(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("date")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return events;
    }

    // Register an audience user for an event. Returns false if already registered.
    public static boolean registerForEvent(String userEmail, int eventId) {
        String checkSql = "SELECT id FROM event_registrations WHERE user_email = ? AND event_id = ?";
        String insertSql = "INSERT INTO event_registrations (user_email, event_id) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkPst = conn.prepareStatement(checkSql)) {

            checkPst.setString(1, userEmail);
            checkPst.setInt(2, eventId);
            ResultSet rs = checkPst.executeQuery();
            if (rs.next()) {
                return false; // already registered
            }

            try (PreparedStatement insertPst = conn.prepareStatement(insertSql)) {
                insertPst.setString(1, userEmail);
                insertPst.setInt(2, eventId);
                insertPst.executeUpdate();
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Returns event IDs that the given user has already registered for
    public static List<Integer> getRegisteredEventIds(String userEmail) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT event_id FROM event_registrations WHERE user_email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, userEmail);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                ids.add(rs.getInt("event_id"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ids;
    }

    // Returns a list of "userEmail | eventName | date" strings — used by volunteer & admin views
    public static List<String> getAllRegistrationSummaries() {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT er.user_email, e.name, e.date " +
                     "FROM event_registrations er " +
                     "JOIN events e ON er.event_id = e.id " +
                     "ORDER BY e.id, er.user_email";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                rows.add(rs.getString("user_email")
                        + " | " + rs.getString("name")
                        + " | " + rs.getString("date"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rows;
    }
}
