package com.kelompok4.hris.desktop.dao;

import com.kelompok4.hris.desktop.database.DatabaseConnection;
import com.kelompok4.hris.desktop.models.Attendance;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public List<Attendance> getAllAttendance() {
        List<Attendance> attendances = new ArrayList<>();
        String sql = "SELECT a.*, CONCAT(e.first_name, ' ', e.last_name) AS employee_name " +
                     "FROM attendance a JOIN employees e ON a.employee_id = e.id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Attendance att = new Attendance(
                        rs.getInt("id"),
                        rs.getInt("employee_id"),
                        rs.getDate("date"),
                        rs.getTime("time_in"),
                        rs.getTime("time_out"),
                        rs.getString("status")
                );
                att.setEmployeeName(rs.getString("employee_name"));
                attendances.add(att);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attendances;
    }

    public List<Attendance> getAttendanceByEmployeeId(int employeeId) {
        List<Attendance> attendances = new ArrayList<>();
        String sql = "SELECT a.*, CONCAT(e.first_name, ' ', e.last_name) AS employee_name " +
                     "FROM attendance a JOIN employees e ON a.employee_id = e.id WHERE a.employee_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, employeeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Attendance att = new Attendance(
                            rs.getInt("id"),
                            rs.getInt("employee_id"),
                            rs.getDate("date"),
                            rs.getTime("time_in"),
                            rs.getTime("time_out"),
                            rs.getString("status")
                    );
                    att.setEmployeeName(rs.getString("employee_name"));
                    attendances.add(att);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attendances;
    }

    public boolean checkAttendanceExistsForToday(int employeeId) {
        String sql = "SELECT COUNT(*) FROM attendance WHERE employee_id = ? AND date = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeeId);
            pstmt.setDate(2, new java.sql.Date(System.currentTimeMillis()));
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean addAttendance(Attendance attendance) {
        String sql = "INSERT INTO attendance (employee_id, date, time_in, time_out, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, attendance.getEmployeeId());
            pstmt.setDate(2, attendance.getDate());
            pstmt.setTime(3, attendance.getTimeIn());
            if (attendance.getTimeOut() != null) {
                pstmt.setTime(4, attendance.getTimeOut());
            } else {
                pstmt.setNull(4, java.sql.Types.TIME);
            }
            pstmt.setString(5, attendance.getStatus());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        attendance.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateAttendance(Attendance attendance) {
        String sql = "UPDATE attendance SET employee_id = ?, date = ?, time_in = ?, time_out = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, attendance.getEmployeeId());
            pstmt.setDate(2, attendance.getDate());
            pstmt.setTime(3, attendance.getTimeIn());
            if (attendance.getTimeOut() != null) {
                pstmt.setTime(4, attendance.getTimeOut());
            } else {
                pstmt.setNull(4, java.sql.Types.TIME);
            }
            pstmt.setString(5, attendance.getStatus());
            pstmt.setInt(6, attendance.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteAttendance(int id) {
        String sql = "DELETE FROM attendance WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
