/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import database.DBConnection;
import model.Income;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Quỳnh Anh
/**
 * Data Access Object xử lý CRUD cho bảng incomes
 */
public class IncomeDAO {

    /**
     * Thêm khoản thu mới
     */
    public boolean addIncome(Income income) {
        String sql = "INSERT INTO incomes (user_id, source, amount, income_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, income.getUserId());
            ps.setString(2, income.getSource());
            ps.setDouble(3, income.getAmount());
            ps.setDate(4, new java.sql.Date(income.getIncomeDate().getTime()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi thêm khoản thu: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cập nhật khoản thu
     */
    public boolean updateIncome(Income income) {
        String sql = "UPDATE incomes SET source=?, amount=?, income_date=? WHERE id=? AND user_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, income.getSource());
            ps.setDouble(2, income.getAmount());
            ps.setDate(3, new java.sql.Date(income.getIncomeDate().getTime()));
            ps.setInt(4, income.getId());
            ps.setInt(5, income.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi cập nhật khoản thu: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xóa khoản thu theo ID
     */
    public boolean deleteIncome(int id, int userId) {
        String sql = "DELETE FROM incomes WHERE id=? AND user_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi xóa khoản thu: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lấy tất cả khoản thu của user
     */
    public List<Income> getAllIncomes(int userId) {
        List<Income> list = new ArrayList<>();
        String sql = "SELECT * FROM incomes WHERE user_id=? ORDER BY income_date DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Income income = new Income(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("source"),
                    rs.getDouble("amount"),
                    rs.getDate("income_date")
                );
                list.add(income);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy danh sách khoản thu: " + e.getMessage());
        }
        return list;
    }

    /**
     * Tính tổng thu của user
     */
    public double getTotalIncome(int userId) {
        String sql = "SELECT SUM(amount) FROM incomes WHERE user_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tính tổng thu: " + e.getMessage());
        }
        return 0;
    }
    /**
 * Lấy tổng thu theo từng tháng
 */
    public java.util.Map<String, Double> getMonthlyIncome(int userId) {
        java.util.Map<String, Double> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT DATE_FORMAT(income_date, '%m/%Y') as month, " +
                 "SUM(amount) as total " +
                 "FROM incomes WHERE user_id=? " +
                 "GROUP BY DATE_FORMAT(income_date, '%Y%m') " +
                 "ORDER BY DATE_FORMAT(income_date, '%Y%m') DESC LIMIT 6";
        try (PreparedStatement ps = database.DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
            map.put(rs.getString("month"), rs.getDouble("total"));
        }
        } catch (SQLException e) {
            System.err.println("Loi lay du lieu theo thang: " + e.getMessage());
        }
        return map;
        } 
}
