package com.kelompok4.hris.desktop.dao;

import com.kelompok4.hris.desktop.database.DatabaseConnection;
import com.kelompok4.hris.desktop.models.Permission;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PermissionDAO {

    public List<Permission> getAllPermissions() {
        List<Permission> permissions = new ArrayList<>();
        String sql = "SELECT * FROM permissions ORDER BY module, name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                permissions.add(new Permission(
                    rs.getInt("id"), rs.getString("name"),
                    rs.getString("description"), rs.getString("module")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return permissions;
    }

    public List<Permission> getPermissionsByModule(String module) {
        List<Permission> permissions = new ArrayList<>();
        String sql = "SELECT * FROM permissions WHERE module = ? ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, module);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    permissions.add(new Permission(
                        rs.getInt("id"), rs.getString("name"),
                        rs.getString("description"), rs.getString("module")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return permissions;
    }

    public Permission getPermissionByName(String name) {
        String sql = "SELECT * FROM permissions WHERE name = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Permission(
                        rs.getInt("id"), rs.getString("name"),
                        rs.getString("description"), rs.getString("module"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<String> getDistinctModules() {
        List<String> modules = new ArrayList<>();
        String sql = "SELECT DISTINCT module FROM permissions ORDER BY module";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                modules.add(rs.getString("module"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return modules;
    }
}
