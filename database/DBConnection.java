/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author Quỳnh Anh
/**
 * Lớp kết nối CSDL MySQL sử dụng Singleton Pattern
 * Đảm bảo chỉ có một kết nối duy nhất trong toàn ứng dụng
 */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/student_expense_manager?useSSL=false&serverTimezone=UTC&characterEncoding=utf8";
    private static final String USERNAME = "root";  // Thay bằng username MySQL của bạn
    private static final String PASSWORD = "";       // Thay bằng password MySQL của bạn

    private static Connection connection = null;

    // Constructor private - không cho khởi tạo từ bên ngoài
    private DBConnection() {}

    /**
     * Lấy kết nối CSDL (Singleton)
     * @return Connection object
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Nạp driver MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("✅ Kết nối CSDL thành công!");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Không tìm thấy MySQL Driver: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("❌ Lỗi kết nối CSDL: " + e.getMessage());
        }
        return connection;
    }

    /**
     * Đóng kết nối CSDL
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Đã đóng kết nối CSDL.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi đóng kết nối: " + e.getMessage());
        }
    }
}
