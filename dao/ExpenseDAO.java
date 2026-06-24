/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import database.DBConnection;
import model.Expense;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Quỳnh Anh
 */
/**
 * Data Access Object xử lý CRUD cho bảng expenses
 */
public class ExpenseDAO {

    /**
     * Thêm khoản chi mới
     */
    public boolean addExpense(Expense expense) {
        String sql = "INSERT INTO expenses (user_id, category, description, amount, expense_date) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, expense.getUserId());
            ps.setString(2, expense.getCategory());
            ps.setString(3, expense.getDescription());
            ps.setDouble(4, expense.getAmount());
            ps.setDate(5, new java.sql.Date(expense.getExpenseDate().getTime()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi thêm khoản chi: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cập nhật khoản chi
     */
    public boolean updateExpense(Expense expense) {
        String sql = "UPDATE expenses SET category=?, description=?, amount=?, expense_date=? WHERE id=? AND user_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, expense.getCategory());
            ps.setString(2, expense.getDescription());
            ps.setDouble(3, expense.getAmount());
            ps.setDate(4, new java.sql.Date(expense.getExpenseDate().getTime()));
            ps.setInt(5, expense.getId());
            ps.setInt(6, expense.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi cập nhật khoản chi: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xóa khoản chi theo ID
     */
    public boolean deleteExpense(int id, int userId) {
        String sql = "DELETE FROM expenses WHERE id=? AND user_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi xóa khoản chi: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lấy tất cả khoản chi của user
     */
    public List<Expense> getAllExpenses(int userId) {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE user_id=? ORDER BY expense_date DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Expense expense = new Expense(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("category"),
                    rs.getString("description"),
                    rs.getDouble("amount"),
                    rs.getDate("expense_date")
                );
                list.add(expense);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy danh sách khoản chi: " + e.getMessage());
        }
        return list;
    }

    /**
     * Tìm kiếm khoản chi theo danh mục
     */
    public List<Expense> searchByCategory(int userId, String category) {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE user_id=? AND category=? ORDER BY expense_date DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Expense expense = new Expense(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("category"),
                    rs.getString("description"),
                    rs.getDouble("amount"),
                    rs.getDate("expense_date")
                );
                list.add(expense);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tìm kiếm: " + e.getMessage());
        }
        return list;
    }

    /**
     * Tính tổng chi của user
     */
    public double getTotalExpense(int userId) {
        String sql = "SELECT SUM(amount) FROM expenses WHERE user_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tính tổng chi: " + e.getMessage());
        }
        return 0;
    }
    /**
 * Lấy tổng chi theo từng tháng (12 tháng gần nhất)
 */
    public java.util.Map<String, Double> getMonthlyExpense(int userId) {
        java.util.Map<String, Double> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT DATE_FORMAT(expense_date, '%m/%Y') as month, " +
                 "SUM(amount) as total " +
                 "FROM expenses WHERE user_id=? " +
                 "GROUP BY DATE_FORMAT(expense_date, '%Y%m') " +
                 "ORDER BY DATE_FORMAT(expense_date, '%Y%m') DESC LIMIT 6";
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

/**
 * Lấy tổng chi theo danh mục
 */
    public java.util.Map<String, Double> getExpenseByCategory(int userId) {
        java.util.Map<String, Double> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT category, SUM(amount) as total " +
                 "FROM expenses WHERE user_id=? GROUP BY category";
        try (PreparedStatement ps = database.DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            map.put(rs.getString("category"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.err.println("Loi lay du lieu theo danh muc: " + e.getMessage());
        }
        return map;
        }
    /**
    * Lấy tổng chi theo tháng cụ thể
    */
    public double getExpenseByMonth(int userId, int month, int year) {
        String sql = "SELECT SUM(amount) FROM expenses " +
                 "WHERE user_id=? AND MONTH(expense_date)=? AND YEAR(expense_date)=?";
        try (java.sql.PreparedStatement ps =
            database.DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            java.sql.ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getDouble(1);
        } catch (java.sql.SQLException e) {
          System.err.println("Loi lay chi theo thang: " + e.getMessage());
        }
        return 0;
        }
    }
