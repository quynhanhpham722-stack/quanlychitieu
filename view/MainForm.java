/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;
import model.User;
import javax.swing.*;
import java.awt.*;
/**
 *
 * @author Quỳnh Anh
 */
/**
 * Form chính - chứa các tab: Khoản Thu, Khoản Chi, Thống Kê
 */
public class MainForm extends JFrame {

    private User currentUser;

    public MainForm(User user) {
        this.currentUser = user;
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Quản Lý Chi Tiêu Sinh Viên- " + currentUser.getUsername());
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 90, 168));
        header.setPreferredSize(new Dimension(900, 55));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ CHI TIÊU SINH VIÊN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle, BorderLayout.WEST);

        JButton btnLogout = new JButton("Đăng xuất  [ " + currentUser.getUsername() + " ]");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setBackground(new Color(255, 255, 255));
        btnLogout.setForeground(new Color(30, 90, 168));
        btnLogout.setBorderPainted(true);
        btnLogout.setBorder(BorderFactory.createLineBorder(new Color(255,255,255), 1));
        btnLogout.setFocusPainted(false);
        btnLogout.setOpaque(true);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setPreferredSize(new Dimension(150, 26));
        btnLogout.setMaximumSize(new Dimension(150, 26));  
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.add(btnLogout, BorderLayout.EAST);
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 10)); // ← thu padding phải lại

        add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(new Color(245, 247, 250));

        IncomeForm incomeForm   = new IncomeForm(currentUser);
        ExpenseForm expenseForm = new ExpenseForm(currentUser);
        StatisticForm statForm  = new StatisticForm(currentUser);

        tabs.addTab("  KHOẢN THU  ", incomeForm);
        tabs.addTab("  KHOẢN CHI  ", expenseForm);
        tabs.addTab("  THỐNG KÊ   ", statForm);
        
        tabs.setBackground(new Color(245, 247, 250));
        tabs.setForeground(new Color(30, 90, 168));

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 2) statForm.loadStatistics();
        });

        add(tabs, BorderLayout.CENTER);

        btnLogout.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                new LoginForm().setVisible(true);
                dispose();
            }
        });
    }
}
