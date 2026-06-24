/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import database.DBConnection;
import model.User;
import java.sql.*;
/**
 *
 * @author Quỳnh Anh
 */
/**
 * Data Access Object xử lý các thao tác CSDL cho bảng users
 */
public class UserDAO {

    /**
     * Đăng ký tài khoản mới
     * @param user đối tượng User cần đăng ký
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean register(User user) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            // Username đã tồn tại
            System.err.println("⚠️ Username đã tồn tại: " + user.getUsername());
            return false;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi đăng ký: " + e.getMessage());
            return false;
        }
    }

    /**
     * Đăng nhập - kiểm tra username và password
     * @param username tên đăng nhập
     * @param password mật khẩu
     * @return đối tượng User nếu đúng, null nếu sai
     */
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password")
                );
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi đăng nhập: " + e.getMessage());
        }
        return null; // Sai tài khoản hoặc mật khẩu
    }

    /**
     * Kiểm tra username đã tồn tại chưa
     * @param username tên cần kiểm tra
     * @return true nếu đã tồn tại
     */
    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi kiểm tra username: " + e.getMessage());
        }
        return false;
    }
}
