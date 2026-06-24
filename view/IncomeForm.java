/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;
import dao.IncomeDAO;
import model.Income;
import model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;        // ← thêm dòng này
import java.util.LinkedHashMap;
/**
 *
 * @author Quỳnh Anh
 */
/**
 * Form quản lý Khoản Thu - CRUD đầy đủ
 */
public class IncomeForm extends JPanel {

    private User currentUser;
    private IncomeDAO incomeDAO;

    private JComboBox<String> cboSource;
    private JTextField txtAmount, txtDate;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1;

    private static final String[] SOURCES = {"Bố mẹ gửi", "Học bổng", "Làm thêm", "Khác"};
    private static final String DATE_FMT = "dd/MM/yyyy";
    private static final DecimalFormat MONEY = new DecimalFormat("#,###");

    public IncomeForm(User user) {
        this.currentUser = user;
        this.incomeDAO   = new IncomeDAO();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ---- FORM NHAP LIEU ----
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
        Font bf = new Font("Segoe UI", Font.BOLD, 13);

        // Title
        JLabel title = new JLabel("THÔNG TIN KHOẢN THU");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(new Color(30, 90, 168));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 6;
        formCard.add(title, g);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(30, 90, 168));
        g.gridy = 1;
        formCard.add(sep, g);

        g.gridwidth = 1;

        // Nguon thu
        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        formCard.add(makeLabel("Nguồn thu:", lf), g);
        cboSource = new JComboBox<>(SOURCES);
        cboSource.setFont(lf);
        styleCombo(cboSource);
        g.gridx = 1; g.weightx = 0.3;
        formCard.add(cboSource, g);

        // So tien
        g.gridx = 2; g.weightx = 0;
        formCard.add(makeLabel("Số tiền (VND):", lf), g);
        txtAmount = makeField(lf);
        g.gridx = 3; g.weightx = 0.3;
        formCard.add(txtAmount, g);

        // Ngay nhan
        g.gridx = 4; g.weightx = 0;
        formCard.add(makeLabel("Ngày nhận:", lf), g);
        txtDate = makeField(lf);
        txtDate.setText(new SimpleDateFormat(DATE_FMT).format(new Date()));
        g.gridx = 5; g.weightx = 0.3;
        formCard.add(txtDate, g);

        add(formCard, BorderLayout.NORTH);

        // ---- NUT BẤM ----
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        btnRow.setBackground(new Color(245, 247, 250));

        btnAdd    = makeBtn("THÊM MỚI",    new Color(39, 139, 74));
        btnUpdate = makeBtn("CẬP NHẬP",    new Color(210, 100, 0));
        btnDelete = makeBtn("XÓA",         new Color(180, 20, 20));
        btnClear  = makeBtn("LÀM MỚI",     new Color(100, 100, 115));

        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);

        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnClear);

        // ---- BANG DU LIEU ----
        String[] cols = {"ID", "Nguồn Thu", "Số Tiền (VND)", "Ngày Nhận"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = buildTable(tableModel, new Color(30, 90, 168));
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(170);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(2, 0, 0, 0),
            BorderFactory.createLineBorder(new Color(200, 210, 230), 1)
        ));

        // Panel giữa = nút + bảng
        JPanel centerPanel = new JPanel(new BorderLayout(0, 4));
        centerPanel.setBackground(new Color(245, 247, 250));
        centerPanel.add(btnRow, BorderLayout.NORTH);

        JLabel tblTitle = new JLabel("  DANH SÁCH KHOẢN THU");
        tblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblTitle.setForeground(new Color(30, 90, 168));
        tblTitle.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        centerPanel.add(tblTitle, BorderLayout.CENTER);
        centerPanel.add(scroll, BorderLayout.SOUTH);

        // Dùng BoxLayout để xếp dọc
        JPanel mid = new JPanel();
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.setBackground(new Color(245, 247, 250));
        mid.add(btnRow);
        mid.add(Box.createVerticalStrut(6));
        mid.add(tblTitle);
        mid.add(scroll);

        add(mid, BorderLayout.CENTER);

        // Su kien
        btnAdd.addActionListener(e -> doAdd());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDelete.addActionListener(e -> doDelete());
        btnClear.addActionListener(e -> clearForm());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    cboSource.setSelectedItem(tableModel.getValueAt(row, 1));
                    txtAmount.setText(tableModel.getValueAt(row, 2).toString().replace(",", ""));
                    txtDate.setText(tableModel.getValueAt(row, 3).toString());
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
        for (Income i : incomeDAO.getAllIncomes(currentUser.getId())) {
            tableModel.addRow(new Object[]{
                i.getId(), i.getSource(),
                MONEY.format(i.getAmount()),
                sdf.format(i.getIncomeDate())
            });
        }
    }

    private void doAdd() {
        Income inc = buildIncome();
        if (inc == null) return;
        if (incomeDAO.addIncome(inc)) {
            JOptionPane.showMessageDialog(this, "Thêm khoản thu thành công!");
            loadData(); clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doUpdate() {
        if (selectedId < 0) return;
        Income inc = buildIncome();
        if (inc == null) return;
        inc.setId(selectedId);
        if (incomeDAO.updateIncome(inc)) {
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            loadData(); clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doDelete() {
        if (selectedId < 0) return;
        int ok = JOptionPane.showConfirmDialog(this, "Xác nhận xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (incomeDAO.deleteIncome(selectedId, currentUser.getId())) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                loadData(); clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Income buildIncome() {
        String src = (String) cboSource.getSelectedItem();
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
            JOptionPane.showMessageDialog(this, "Ngày không hợp lệ! Định dạng: dd/MM/yyyy", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new Income(currentUser.getId(), src, amt, dt);
    }

    private void clearForm() {
        cboSource.setSelectedIndex(0);
        txtAmount.setText("");
        txtDate.setText(new SimpleDateFormat(DATE_FMT).format(new Date()));
        selectedId = -1;
        table.clearSelection();
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        btnAdd.setEnabled(true);
    }

    // ---- HELPERS ----
    private JLabel makeLabel(String text, Font f) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(new Color(60, 60, 70));
        return l;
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

    private void styleCombo(JComboBox<?> cb) {
        cb.setBorder(BorderFactory.createLineBorder(new Color(190, 200, 220), 1));
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setPreferredSize(new Dimension(120, 34));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setContentAreaFilled(true); 
        UIManager.put("Button.disabledText", Color.WHITE);
        return b;
    }

    private JTable buildTable(DefaultTableModel model, Color headerColor) {
        JTable t = new JTable(model);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(30);
        t.setGridColor(new Color(220, 225, 235));
        t.setShowGrid(true);
        t.setSelectionBackground(new Color(210, 228, 255));
        t.setSelectionForeground(Color.BLACK);
        t.getTableHeader().setUI(new javax.swing.plaf.basic.BasicTableHeaderUI());
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(headerColor);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setOpaque(true);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }
}
