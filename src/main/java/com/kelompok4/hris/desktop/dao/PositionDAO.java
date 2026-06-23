package com.kelompok4.hris.desktop.dao;

import com.kelompok4.hris.desktop.database.DatabaseConnection;
import com.kelompok4.hris.desktop.models.Position;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PositionDAO {

    public List<Position> getAllPositions() {
        List<Position> positions = new ArrayList<>();
        String sql = "SELECT p.*, d.name AS department_name FROM positions p JOIN departments d ON p.department_id = d.id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                positions.add(new Position(
                        rs.getInt("id"),
                        rs.getInt("department_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("status"),
                        rs.getString("department_name")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return positions;
    }
    
    public List<Position> getPositionsByDepartmentId(int departmentId) {
        List<Position> positions = new ArrayList<>();
        String sql = "SELECT p.*, d.name AS department_name FROM positions p JOIN departments d ON p.department_id = d.id WHERE p.department_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, departmentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    positions.add(new Position(
                            rs.getInt("id"),
                            rs.getInt("department_id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("status"),
                            rs.getString("department_name")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return positions;
    }

    public Position getPositionById(int id) {
        String sql = "SELECT p.*, d.name AS department_name FROM positions p JOIN departments d ON p.department_id = d.id WHERE p.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Position(
                            rs.getInt("id"),
                            rs.getInt("department_id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("status"),
                            rs.getString("department_name")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addPosition(Position position) {
        String sql = "INSERT INTO positions (department_id, name, description, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, position.getDepartmentId());
            pstmt.setString(2, position.getName());
            pstmt.setString(3, position.getDescription());
            pstmt.setString(4, position.getStatus() != null ? position.getStatus() : "Active");

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        position.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updatePosition(Position position) {
        String sql = "UPDATE positions SET department_id = ?, name = ?, description = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, position.getDepartmentId());
            pstmt.setString(2, position.getName());
            pstmt.setString(3, position.getDescription());
            pstmt.setString(4, position.getStatus());
            pstmt.setInt(5, position.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deletePosition(int id) {
        String sql = "DELETE FROM positions WHERE id = ?";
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
