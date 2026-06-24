/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.util.Date;
/**
 *
 * @author Quỳnh Anh
 */
/**
 * Model đại diện cho bảng incomes (khoản thu)
 */
public class Income {

    private int id;
    private int userId;
    private String source;   // Nguồn thu: Bố mẹ gửi, Học bổng, Làm thêm, Khác
    private double amount;   // Số tiền
    private Date incomeDate; // Ngày nhận

    // Constructor mặc định
    public Income() {}

    // Constructor đầy đủ
    public Income(int id, int userId, String source, double amount, Date incomeDate) {
        this.id = id;
        this.userId = userId;
        this.source = source;
        this.amount = amount;
        this.incomeDate = incomeDate;
    }

    // Constructor không có id (dùng khi thêm mới)
    public Income(int userId, String source, double amount, Date incomeDate) {
        this.userId = userId;
        this.source = source;
        this.amount = amount;
        this.incomeDate = incomeDate;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Date getIncomeDate() { return incomeDate; }
    public void setIncomeDate(Date incomeDate) { this.incomeDate = incomeDate; }

    @Override
    public String toString() {
        return "Income{id=" + id + ", source='" + source + "', amount=" + amount + "}";
    }
}
