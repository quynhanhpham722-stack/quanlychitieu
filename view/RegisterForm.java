/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;
import dao.UserDAO;
import model.User;
import javax.swing.*;
import java.awt.*;
/**
 *
 * @author Quỳnh Anh
 *
/**
 * Form đăng ký tài khoản
 */
public class RegisterForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword, txtConfirm;
    private JButton btnRegister, btnCancel;
    private UserDAO userDAO;

    public RegisterForm() {
        userDAO = new UserDAO();
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Đăng Ký Tài Khoản");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(39, 139, 74));
        header.setPreferredSize(new Dimension(420, 55));
        JLabel lbl = new JLabel("ĐĂNG KÝ TÀI KHOẢN MỚI");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(Color.WHITE);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(lbl, BorderLayout.CENTER);
        mainPanel.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(245, 247, 250));
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        Font lf = new Font("Segoe UI", Font.PLAIN, 13);

        String[] labels = {"Tên đăng nhập", "Mật khẩu", "Xác nhận mật khẩu"};
        JComponent[] fields = {
            txtUsername = new JTextField(),
            txtPassword = new JPasswordField(),
            txtConfirm  = new JPasswordField()
        };

        for (int i = 0; i < labels.length; i++) {
            JLabel l = new JLabel(labels[i]);
            l.setFont(lf);
            l.setForeground(new Color(60, 60, 60));
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.38;
            form.add(l, gbc);

            fields[i].setFont(lf);
            fields[i].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 210), 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
            ));
            gbc.gridx = 1; gbc.weightx = 0.62;
            form.add(fields[i], gbc);
        }

        mainPanel.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        btnPanel.setBackground(new Color(245, 247, 250));

        btnRegister = makeButton("ĐĂNG KÝ", new Color(39, 139, 74), Color.WHITE);
        btnCancel   = makeButton("HỦY", new Color(180, 50, 50), Color.WHITE);

        btnPanel.add(btnRegister);
        btnPanel.add(btnCancel);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        btnRegister.addActionListener(e -> doRegister());
        btnCancel.addActionListener(e -> dispose());
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setPreferredSize(new Dimension(130, 36));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void doRegister() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirm  = new String(txtConfirm.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (username.length() < 4) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập phải có ít nhất 4 ký tự!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            txtConfirm.setText(""); return;
        }
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu phải có ít nhất 6 ký tự!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (userDAO.isUsernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userDAO.register(new User(username, password))) {
            JOptionPane.showMessageDialog(this, "Đăng ký thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Đăng ký thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
