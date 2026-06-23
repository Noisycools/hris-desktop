package com.kelompok4.hris.desktop.dao;

import com.kelompok4.hris.desktop.database.DatabaseConnection;
import com.kelompok4.hris.desktop.models.Payroll;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAO {

    public List<Payroll> getAllPayroll() {
        List<Payroll> payrolls = new ArrayList<>();
        String sql = "SELECT p.*, CONCAT(e.first_name, ' ', e.last_name) AS employee_name " +
                     "FROM payroll p JOIN employees e ON p.employee_id = e.id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Payroll pr = new Payroll(
                        rs.getInt("id"),
                        rs.getInt("employee_id"),
                        rs.getString("pay_period"),
                        rs.getDouble("basic_salary"),
                        rs.getDouble("deductions"),
                        rs.getDouble("net_salary")
                );
                pr.setEmployeeName(rs.getString("employee_name"));
                payrolls.add(pr);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payrolls;
    }

    public List<Payroll> getPayrollByEmployeeId(int employeeId) {
        List<Payroll> payrolls = new ArrayList<>();
        String sql = "SELECT p.*, CONCAT(e.first_name, ' ', e.last_name) AS employee_name " +
                     "FROM payroll p JOIN employees e ON p.employee_id = e.id WHERE p.employee_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, employeeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Payroll pr = new Payroll(
                            rs.getInt("id"),
                            rs.getInt("employee_id"),
                            rs.getString("pay_period"),
                            rs.getDouble("basic_salary"),
                            rs.getDouble("deductions"),
                            rs.getDouble("net_salary")
                    );
                    pr.setEmployeeName(rs.getString("employee_name"));
                    payrolls.add(pr);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payrolls;
    }

    public boolean addPayroll(Payroll payroll) {
        String sql = "INSERT INTO payroll (employee_id, pay_period, basic_salary, deductions, net_salary) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, payroll.getEmployeeId());
            pstmt.setString(2, payroll.getPayPeriod());
            pstmt.setDouble(3, payroll.getBasicSalary());
            pstmt.setDouble(4, payroll.getDeductions());
            pstmt.setDouble(5, payroll.getNetSalary());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        payroll.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updatePayroll(Payroll payroll) {
        String sql = "UPDATE payroll SET employee_id = ?, pay_period = ?, basic_salary = ?, deductions = ?, net_salary = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, payroll.getEmployeeId());
            pstmt.setString(2, payroll.getPayPeriod());
            pstmt.setDouble(3, payroll.getBasicSalary());
            pstmt.setDouble(4, payroll.getDeductions());
            pstmt.setDouble(5, payroll.getNetSalary());
            pstmt.setInt(6, payroll.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deletePayroll(int id) {
        String sql = "DELETE FROM payroll WHERE id = ?";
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
