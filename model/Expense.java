/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.util.Date;
/**
 *
 * @author Quỳnh Anh
/*
/**
 * Model đại diện cho bảng expenses (khoản chi)
 */
public class Expense {

    private int id;
    private int userId;
    private String category;    // Danh mục: Ăn uống, Học tập, Đi lại, Giải trí, Khác
    private String description; // Nội dung chi tiết
    private double amount;      // Số tiền
    private Date expenseDate;   // Ngày chi

    // Constructor mặc định
    public Expense() {}

    // Constructor đầy đủ
    public Expense(int id, int userId, String category, String description,
                   double amount, Date expenseDate) {
        this.id = id;
        this.userId = userId;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.expenseDate = expenseDate;
    }

    // Constructor không có id (dùng khi thêm mới)
    public Expense(int userId, String category, String description,
                   double amount, Date expenseDate) {
        this.userId = userId;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.expenseDate = expenseDate;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Date getExpenseDate() { return expenseDate; }
    public void setExpenseDate(Date expenseDate) { this.expenseDate = expenseDate; }

    @Override
    public String toString() {
        return "Expense{id=" + id + ", category='" + category + "', amount=" + amount + "}";
    }
}
