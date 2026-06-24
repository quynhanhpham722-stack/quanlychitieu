/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Quỳnh Anh
 */
import database.DBConnection;
import view.LoginForm;
import javax.swing.*;

/**
 * Điểm khởi chạy ứng dụng
 */
public class Main {
    public static void main(String[] args) {
        // Kiểm tra kết nối CSDL
        if (DBConnection.getConnection() == null) {
            JOptionPane.showMessageDialog(null,
                "❌ Không thể kết nối CSDL!\nKiểm tra lại MySQL và thông tin trong DBConnection.java",
                "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Khởi chạy giao diện trên Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Giao diện hệ thống
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            LoginForm loginForm = new LoginForm();
            loginForm.setVisible(true);
        });
    }
}
