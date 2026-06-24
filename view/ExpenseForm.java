/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;
import dao.ExpenseDAO;
import model.Expense;
import model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;     
import java.util.LinkedHashMap;
/**
 *
 * @author Quỳnh Anh
 */
/**
 * Form quản lý Khoản Chi - CRUD + Tìm kiếm theo danh mục
 */
public class ExpenseForm extends JPanel {

    private User currentUser;
    private ExpenseDAO expenseDAO;

    private JComboBox<String> cboCategory, cboSearch;
    private JTextField txtDesc, txtAmount, txtDate;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnAll;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1;

    private static final String[] CATS   = {"Ăn uống", "Học tập", "Đi lại", "Giải trí", "Khác"};
    private static final String[] SEARCH = {"-- Tất cả --", "Ăn uống", "Học tập", "Đi lại", "Giải trí", "Khác"};
    private static final String DATE_FMT = "dd/MM/yyyy";
    private static final DecimalFormat MONEY = new DecimalFormat("#,###");

    public ExpenseForm(User user) {
        this.currentUser = user;
        this.expenseDAO  = new ExpenseDAO();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ---- FORM ----
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 210, 230), 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 8, 6, 8);

        Font lf = new Font("Segoe UI", Font.PLAIN, 13);

        JLabel title = new JLabel("THÔNG TIN KHOẢN CHI");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(new Color(180, 60, 20));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 6;
        formCard.add(title, g);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(180, 60, 20));
        g.gridy = 1; formCard.add(sep, g);

        g.gridwidth = 1;

        // Danh muc
        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        formCard.add(makeLabel("Danh mục:", lf), g);
        cboCategory = new JComboBox<>(CATS);
        cboCategory.setFont(lf);
        g.gridx = 1; g.weightx = 0.25;
        formCard.add(cboCategory, g);

        // So tien
        g.gridx = 2; g.weightx = 0;
        formCard.add(makeLabel("Số tiền (VND):", lf), g);
        txtAmount = makeField(lf);
        g.gridx = 3; g.weightx = 0.25;
        formCard.add(txtAmount, g);

        // Ngay chi
        g.gridx = 4; g.weightx = 0;
        formCard.add(makeLabel("Ngày chi:", lf), g);
        txtDate = makeField(lf);
        txtDate.setText(new SimpleDateFormat(DATE_FMT).format(new Date()));
        g.gridx = 5; g.weightx = 0.25;
        formCard.add(txtDate, g);

        // Noi dung
        g.gridx = 0; g.gridy = 3; g.weightx = 0;
        formCard.add(makeLabel("Nội dung:", lf), g);
        txtDesc = makeField(lf);
        g.gridx = 1; g.gridwidth = 5; g.weightx = 1.0;
        formCard.add(txtDesc, g);
        g.gridwidth = 1;

        add(formCard, BorderLayout.NORTH);

        // ---- SEARCH ----
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchBar.setBackground(new Color(235, 242, 255));
        searchBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 230), 1),
            BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));

        JLabel lblS = new JLabel("Tìm kiếm theo danh mục:");
        lblS.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblS.setForeground(new Color(30, 90, 168));
        cboSearch = new JComboBox<>(SEARCH);
        cboSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cboSearch.setPreferredSize(new Dimension(150, 28));
        btnSearch = makeBtn("TÌM KIẾM", new Color(30, 90, 168));
        btnSearch.setPreferredSize(new Dimension(100, 28));
        btnAll    = makeBtn("TẤT CẢ",   new Color(100, 100, 115));
        btnAll.setPreferredSize(new Dimension(90, 28));

        searchBar.add(lblS);
        searchBar.add(cboSearch);
        searchBar.add(btnSearch);
        searchBar.add(btnAll);

        // ---- BUTTONS ----
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        btnRow.setBackground(new Color(245, 247, 250));
        btnAdd    = makeBtn("THÊM MỚI", new Color(39, 139, 74));
        btnUpdate = makeBtn("CẬP NHẬP", new Color(210, 100, 0));
        btnDelete = makeBtn("XÓA",      new Color(180, 20, 20));
        btnClear  = makeBtn("LÀM MỚI",  new Color(100, 100, 115));
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        btnRow.add(btnAdd); btnRow.add(btnUpdate); btnRow.add(btnDelete); btnRow.add(btnClear);

        // ---- TABLE ----
        String[] cols = {"ID", "Danh Mục", "Nội Dung", "Số Tiền (VND)", "Ngày Chi"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildTable(tableModel, new Color(30, 90, 168));
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(260);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 210, 230), 1));

        JLabel tblTitle = new JLabel("  DANH SÁCH KHOẢN CHI");
        tblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblTitle.setForeground(new Color(30, 90, 168));
        tblTitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        JPanel mid = new JPanel();
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.setBackground(new Color(245, 247, 250));
        mid.add(searchBar);
        mid.add(Box.createVerticalStrut(4));
        mid.add(btnRow);
        mid.add(Box.createVerticalStrut(4));
        mid.add(tblTitle);
        mid.add(scroll);

        add(mid, BorderLayout.CENTER);

        // Su kien
        btnAdd.addActionListener(e -> doAdd());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDelete.addActionListener(e -> doDelete());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> doSearch());
        btnAll.addActionListener(e -> { loadData(); cboSearch.setSelectedIndex(0); });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    cboCategory.setSelectedItem(tableModel.getValueAt(row, 1));
                    txtDesc.setText(tableModel.getValueAt(row, 2).toString());
                    txtAmount.setText(tableModel.getValueAt(row, 3).toString().replace(",", ""));
                    txtDate.setText(tableModel.getValueAt(row, 4).toString());
                    btnUpdate.setEnabled(true);
                    btnDelete.setEnabled(true);
                    btnAdd.setEnabled(false);
                }
            }
        });
    }

    public void loadData() {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FMT);
        for (Expense e : expenseDAO.getAllExpenses(currentUser.getId())) {
            tableModel.addRow(new Object[]{
                e.getId(), e.getCategory(), e.getDescription(),
                MONEY.format(e.getAmount()), sdf.format(e.getExpenseDate())
            });
        }
    }

    private void doAdd() {
        Expense ex = build();
        if (ex == null) return;
        if (expenseDAO.addExpense(ex)) { JOptionPane.showMessageDialog(this, "Thêm thành công!"); loadData(); clearForm(); }
        else JOptionPane.showMessageDialog(this, "Thêm thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private void doUpdate() {
        if (selectedId < 0) return;
        Expense ex = build();
        if (ex == null) return;
        ex.setId(selectedId);
        if (expenseDAO.updateExpense(ex)) { JOptionPane.showMessageDialog(this, "Cập nhật thành công!"); loadData(); clearForm(); }
        else JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private void doDelete() {
        if (selectedId < 0) return;
        if (JOptionPane.showConfirmDialog(this, "Xác nhận xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (expenseDAO.deleteExpense(selectedId, currentUser.getId())) { JOptionPane.showMessageDialog(this, "Xóa thành công!"); loadData(); clearForm(); }
            else JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doSearch() {
        String cat = (String) cboSearch.getSelectedItem();
        if (cat == null || cat.startsWith("--")) { loadData(); return; }
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FMT);
        List<Expense> list = expenseDAO.searchByCategory(currentUser.getId(), cat);
        for (Expense e : list) {
            tableModel.addRow(new Object[]{
                e.getId(), e.getCategory(), e.getDescription(),
                MONEY.format(e.getAmount()), sdf.format(e.getExpenseDate())
            });
        }
        if (list.isEmpty())
            JOptionPane.showMessageDialog(this, "Không tìm thấy kết quả!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private Expense build() {
        String cat = (String) cboCategory.getSelectedItem();
        String desc = txtDesc.getText().trim();
        String amtStr = txtAmount.getText().trim();
        String dtStr  = txtDate.getText().trim();

        if (amtStr.isEmpty() || dtStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        double amt;
        try { amt = Double.parseDouble(amtStr); if (amt <= 0) throw new NumberFormatException(); }
        catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Date dt;
        try { SimpleDateFormat s = new SimpleDateFormat(DATE_FMT); s.setLenient(false); dt = s.parse(dtStr); }
        catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày không hợp lệ! dd/MM/yyyy", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new Expense(currentUser.getId(), cat, desc, amt, dt);
    }

    private void clearForm() {
        cboCategory.setSelectedIndex(0);
        txtDesc.setText(""); txtAmount.setText("");
        txtDate.setText(new SimpleDateFormat(DATE_FMT).format(new Date()));
        selectedId = -1;
        table.clearSelection();
        btnUpdate.setEnabled(false); btnDelete.setEnabled(false); btnAdd.setEnabled(true);
    }

    private JLabel makeLabel(String t, Font f) {
        JLabel l = new JLabel(t); l.setFont(f); l.setForeground(new Color(60, 60, 70)); return l;
    }

    private JTextField makeField(Font f) {
        JTextField tf = new JTextField();
        tf.setFont(f);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 200, 220), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setPreferredSize(new Dimension(115, 32));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setOpaque(true); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setContentAreaFilled(true); 
        UIManager.put("Button.disabledText", Color.WHITE);
        return b;
    }

    private JTable buildTable(DefaultTableModel model, Color hColor) {
        JTable t = new JTable(model);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(30);
        t.setGridColor(new Color(220, 225, 235));
        t.setShowGrid(true);
        t.setSelectionBackground(new Color(255, 220, 190));
        t.setSelectionForeground(Color.BLACK);
        t.getTableHeader().setUI(new javax.swing.plaf.basic.BasicTableHeaderUI());
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(hColor);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setOpaque(true);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }
}
    