/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;
import dao.ExpenseDAO;
import dao.IncomeDAO;
import model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.ArrayList;    
import java.util.Collections;  
import java.util.LinkedHashSet; 
import java.util.List;          
import java.util.Map;           
import java.util.Set;
import java.util.Calendar;
/**
 *
 * @author Quỳnh Anh
 */
/**
 * Form Thống Kê - Tổng thu, tổng chi, số dư
 */
public class StatisticForm extends JPanel {

    private User currentUser;
    private IncomeDAO incomeDAO;
    private ExpenseDAO expenseDAO;

    // Tab 1
    private JLabel lblIncome, lblExpense, lblBalance;
    private DonutChartPanel donutPanel;

    // Tab 2
    private GaugePanel gaugePanel;
    private JLabel lblRemain, lblSpent, JlblBudgetTotal;
    private JTextField txtBudget;
    private JPanel categoryPanel;

    // Tab 3
    private BarChartPanel barPanel;
    private JPanel historyPanel;

    private static final DecimalFormat MONEY = new DecimalFormat("#,###");

    public StatisticForm(User user) {
        this.currentUser = user;
        this.incomeDAO   = new IncomeDAO();
        this.expenseDAO  = new ExpenseDAO();
        initComponents();
        loadStatistics();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 249, 252));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabs.setBackground(new Color(248, 249, 252));

        tabs.addTab("  TỔNG QUAN  ", buildTab1());
        tabs.addTab("  NGÂN SÁCH  ", buildTab2());
        tabs.addTab("  BIẾN ĐỘNG  ", buildTab3());

        tabs.addChangeListener(e -> loadStatistics());
        add(tabs, BorderLayout.CENTER);
    }

    // ================================================================
    //  TAB 1 — Donut chart tổng quan
    // ================================================================
    private JPanel buildTab1() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(new Color(248, 249, 252));
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // 2 cards trên
        lblIncome  = new JLabel("0 VND");
        lblExpense = new JLabel("0 VND");
        lblBalance = new JLabel("0 VND");
        lblIncome.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblIncome.setForeground(new Color(39, 139, 74));
        lblExpense.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblExpense.setForeground(new Color(200, 40, 40));
        lblBalance.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBalance.setForeground(new Color(30, 90, 168));

        JPanel cardsTop = new JPanel(new GridLayout(1, 2, 12, 0));
        cardsTop.setBackground(new Color(248, 249, 252));
        cardsTop.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        cardsTop.add(buildTopCard("Thu nhập", new Color(39,139,74), new Color(235,252,242), lblIncome));
        cardsTop.add(buildTopCard("Chi tiêu", new Color(200,40,40), new Color(255,240,242), lblExpense));
        body.add(cardsTop);
        body.add(Box.createVerticalStrut(14));

        // Donut
        donutPanel = new DonutChartPanel();
        donutPanel.setBackground(new Color(248, 249, 252));
        donutPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        donutPanel.setPreferredSize(new Dimension(480, 260));
        donutPanel.setAlignmentX(CENTER_ALIGNMENT);
        body.add(donutPanel);
        body.add(Box.createVerticalStrut(14));

        // Card số dư
        JPanel cardBal = buildBalanceCard(lblBalance);
        cardBal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        body.add(cardBal);
        body.add(Box.createVerticalStrut(12));

        // Nút
        JPanel btnW = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnW.setBackground(new Color(248, 249, 252));
        btnW.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JButton btn = makeBtn("CẬP NHẬT", new Color(30, 90, 168));
        btn.addActionListener(e -> loadStatistics());
        btnW.add(btn);
        body.add(btnW);

        JScrollPane sp = new JScrollPane(body);
        sp.setBorder(null);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(sp);
        return wrap;
    }

    // ================================================================
    //  TAB 2 — Gauge (nửa vòng tròn) + danh mục
    // ================================================================
    private JPanel buildTab2() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(new Color(248, 249, 252));
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Input ngân sách mặc định
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        inputRow.setBackground(new Color(248, 249, 252));
        inputRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        JLabel lbl = new JLabel("Ngan sach moi thang (VND):");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBudget = new JTextField("5000000", 12);
        txtBudget.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBudget.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(190, 200, 220), 1),
        BorderFactory.createEmptyBorder(4, 8, 4, 8)
     ));
        JButton btnApply = makeBtn("AP DUNG", new Color(39, 139, 74));
        btnApply.setPreferredSize(new Dimension(100, 30));
        btnApply.addActionListener(e -> loadStatistics());
        inputRow.add(lbl);
        inputRow.add(txtBudget);
        inputRow.add(btnApply);
        body.add(inputRow);
        body.add(Box.createVerticalStrut(10));

        // Panel chứa các gauge theo tháng
        categoryPanel = new JPanel();
        categoryPanel.setLayout(new BoxLayout(categoryPanel, BoxLayout.Y_AXIS));
        categoryPanel.setBackground(new Color(248, 249, 252));
        categoryPanel.setAlignmentX(LEFT_ALIGNMENT);
        body.add(categoryPanel);

        JScrollPane sp = new JScrollPane(body);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(10);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(sp);
    return wrap;
    }

    // ================================================================
    //  TAB 3 — Bar chart theo tháng + lịch sử
    // ================================================================
    private JPanel buildTab3() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(new Color(248, 249, 252));
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel t = new JLabel("BIẾN ĐỘNG THU CHI 6 THÁNG GẦN NHẤT");
        t.setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.setForeground(new Color(30, 90, 168));
        t.setAlignmentX(CENTER_ALIGNMENT);
        body.add(t);
        body.add(Box.createVerticalStrut(10));

        // Bar chart
        barPanel = new BarChartPanel();
        barPanel.setBackground(Color.WHITE);
        barPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        barPanel.setPreferredSize(new Dimension(480, 240));
        barPanel.setAlignmentX(CENTER_ALIGNMENT);
        barPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 235), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        body.add(barPanel);
        body.add(Box.createVerticalStrut(14));

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 4));
        legend.setBackground(new Color(248, 249, 252));
        legend.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        legend.add(makeLegend("Thu nhập", new Color(72, 199, 142)));
        legend.add(makeLegend("Chi tiêu", new Color(255, 100, 110)));
        body.add(legend);
        body.add(Box.createVerticalStrut(12));

        // Lịch sử theo tháng
        JLabel hTitle = new JLabel("Lịch sử theo tháng");
        hTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        hTitle.setForeground(new Color(40, 50, 70));
        hTitle.setAlignmentX(LEFT_ALIGNMENT);
        hTitle.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));
        body.add(hTitle);

        historyPanel = new JPanel();
        historyPanel.setLayout(new BoxLayout(historyPanel, BoxLayout.Y_AXIS));
        historyPanel.setBackground(new Color(248, 249, 252));
        historyPanel.setAlignmentX(LEFT_ALIGNMENT);
        body.add(historyPanel);

        JScrollPane sp = new JScrollPane(body);
        sp.setBorder(null);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(sp);
        return wrap;
    }

    // ================================================================
    //  LOAD DATA
    // ================================================================
    public void loadStatistics() {
        double inc = incomeDAO.getTotalIncome(currentUser.getId());
        double exp = expenseDAO.getTotalExpense(currentUser.getId());
        double bal = inc - exp;

        // Tab 1
        lblIncome.setText(MONEY.format(inc) + " VND");
        lblExpense.setText(MONEY.format(exp) + " VND");
        lblBalance.setText(MONEY.format(bal) + " VND");
        lblBalance.setForeground(bal >= 0 ? new Color(30,90,168) : new Color(200,40,40));
        donutPanel.setData(inc, exp);
        donutPanel.repaint();

        // Tab 2 - Gauge theo từng tháng
        double budget = 5_000_000;
        try {
        budget = Double.parseDouble(txtBudget.getText().trim());
        } catch (NumberFormatException ignored) {}

        categoryPanel.removeAll();

        // Lấy 6 tháng gần nhất
        Calendar cal = Calendar.getInstance();
        final double finalBudget = budget;

        for (int i = 0; i < 6; i++) {
        int month = cal.get(Calendar.MONTH) + 1;
        int year  = cal.get(Calendar.YEAR);

        double spent  = expenseDAO.getExpenseByMonth(currentUser.getId(), month, year);
        double remain = Math.max(finalBudget - spent, 0);
        double ratio  = Math.min(spent / finalBudget, 1.0);

        // Panel 1 tháng
        JPanel monthCard = buildMonthGaugeCard(month, year, spent, remain, finalBudget, ratio);
        categoryPanel.add(monthCard);
        categoryPanel.add(Box.createVerticalStrut(12));

        cal.add(Calendar.MONTH, -1); // Lùi 1 tháng
    }

        categoryPanel.revalidate();
        categoryPanel.repaint();

        // Tab 3 - Bar chart
        Map<String, Double> monthInc = incomeDAO.getMonthlyIncome(currentUser.getId());
        Map<String, Double> monthExp = expenseDAO.getMonthlyExpense(currentUser.getId());

        // Gộp keys
        Set<String> allMonths = new LinkedHashSet<>();
        allMonths.addAll(monthExp.keySet());
        allMonths.addAll(monthInc.keySet());
        List<String> months = new ArrayList<>(allMonths);
        Collections.reverse(months);

        double[] incArr = new double[months.size()];
        double[] expArr = new double[months.size()];
        for (int i = 0; i < months.size(); i++) {
            incArr[i] = monthInc.getOrDefault(months.get(i), 0.0);
            expArr[i] = monthExp.getOrDefault(months.get(i), 0.0);
        }
        barPanel.setData(months.toArray(new String[0]), incArr, expArr);
        barPanel.repaint();

        // Lịch sử tháng
        historyPanel.removeAll();
        for (int i = 0; i < months.size(); i++) {
            String m = months.get(i);
            double mInc = monthInc.getOrDefault(m, 0.0);
            double mExp = monthExp.getOrDefault(m, 0.0);
            double mBal = mInc - mExp;
            historyPanel.add(buildHistoryRow(m, mInc, mExp, mBal));
            historyPanel.add(Box.createVerticalStrut(6));
        }
        historyPanel.revalidate();
        historyPanel.repaint();
    }

    // ================================================================
    //  UI HELPERS
    // ================================================================
    private JPanel buildTopCard(String title, Color accent, Color bg, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),80),1),
            BorderFactory.createEmptyBorder(10,14,10,14)
        ));
        JLabel lTitle = new JLabel(title);
        lTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lTitle.setForeground(new Color(120,125,135));
        JPanel inner = new JPanel(new GridLayout(2,1,0,4));
        inner.setBackground(bg);
        inner.add(lTitle); inner.add(valueLabel);
        card.add(inner, BorderLayout.CENTER);
        JPanel bar = new JPanel();
        bar.setBackground(accent);
        bar.setPreferredSize(new Dimension(4,0));
        card.add(bar, BorderLayout.WEST);
        return card;
    }
    private JPanel buildMonthGaugeCard(int month, int year,
                                    double spent, double remain,
                                    double budget, double ratio) {
    JPanel card = new JPanel(new BorderLayout(10, 0));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 225, 235), 1),
        BorderFactory.createEmptyBorder(12, 16, 12, 16)
    ));
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

    // Bên trái - Tháng
    JPanel leftPanel = new JPanel(new GridLayout(2, 1, 0, 2));
    leftPanel.setBackground(Color.WHITE);
    leftPanel.setPreferredSize(new Dimension(70, 0));

    JLabel lblMonth = new JLabel("T" + month, SwingConstants.CENTER);
    lblMonth.setFont(new Font("Segoe UI", Font.BOLD, 22));
    lblMonth.setForeground(new Color(30, 90, 168));

    JLabel lblYear = new JLabel(String.valueOf(year), SwingConstants.CENTER);
    lblYear.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    lblYear.setForeground(new Color(150, 155, 165));

    leftPanel.add(lblMonth);
    leftPanel.add(lblYear);
    card.add(leftPanel, BorderLayout.WEST);

    // Giữa - Progress bar + số tiền
    JPanel midPanel = new JPanel(new BorderLayout(0, 6));
    midPanel.setBackground(Color.WHITE);

    // Progress bar
    JProgressBar bar = new JProgressBar(0, 100);
    bar.setValue((int)(ratio * 100));
    bar.setStringPainted(false);
    boolean over = spent > budget;
    bar.setForeground(over ? new Color(255, 100, 110) : new Color(72, 199, 142));
    bar.setBackground(new Color(235, 238, 245));
    bar.setBorder(null);
    bar.setPreferredSize(new Dimension(0, 10));

    // Số tiền
    JPanel numRow = new JPanel(new GridLayout(1, 3, 8, 0));
    numRow.setBackground(Color.WHITE);

    JLabel lSpent = makeStatLabel("Da chi", MONEY.format(spent),
        new Color(255, 100, 110));
    JLabel lRemain = makeStatLabel("Con lai", MONEY.format(remain),
        new Color(72, 199, 142));
    JLabel lBudget = makeStatLabel("Ngan sach", MONEY.format(budget),
        new Color(30, 90, 168));

    numRow.add(lSpent);
    numRow.add(lRemain);
    numRow.add(lBudget);

    midPanel.add(bar, BorderLayout.CENTER);
    midPanel.add(numRow, BorderLayout.SOUTH);
    card.add(midPanel, BorderLayout.CENTER);

    // Bên phải - %
    JLabel lblPct = new JLabel(String.format("%.0f%%", ratio * 100),
        SwingConstants.CENTER);
    lblPct.setFont(new Font("Segoe UI", Font.BOLD, 18));
    lblPct.setForeground(over ? new Color(255, 100, 110) : new Color(72, 199, 142));
    lblPct.setPreferredSize(new Dimension(55, 0));
    card.add(lblPct, BorderLayout.EAST);

    return card;
}

// Helper tạo label stat nhỏ
private JLabel makeStatLabel(String title, String value, Color color) {
    JLabel l = new JLabel(
        "<html><center><span style='color:#909090;font-size:9px'>" + title +
        "</span><br><b style='color:" + colorToHex(color) + "'>" + value +
        "</b></center></html>",
        SwingConstants.CENTER
    );
    l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    return l;
}

private String colorToHex(Color c) {
    return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
}
    private JPanel buildBalanceCard(JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(230,240,255));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(30,90,168,80),1),
            BorderFactory.createEmptyBorder(10,16,10,16)
        ));
        JLabel lTitle = new JLabel("SỐ DƯ HIỆN TẠI");
        lTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lTitle.setForeground(new Color(120,125,135));
        JLabel lNote = new JLabel("Thu nhập  -  Chi tiêu  =  Số dư");
        lNote.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        lNote.setForeground(new Color(150,155,165));
        JPanel right = new JPanel(new GridLayout(2,1,0,2));
        right.setBackground(new Color(230,240,255));
        right.add(valueLabel); right.add(lNote);
        JPanel inner = new JPanel(new GridLayout(2,1,0,4));
        inner.setBackground(new Color(230,240,255));
        inner.add(lTitle); inner.add(right);
        card.add(inner, BorderLayout.CENTER);
        JPanel bar = new JPanel();
        bar.setBackground(new Color(30,90,168));
        bar.setPreferredSize(new Dimension(4,0));
        card.add(bar, BorderLayout.WEST);
        return card;
    }

    private JPanel buildMiniCard(String title, Color bg, JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2,1,0,2));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,210,225),1),
            BorderFactory.createEmptyBorder(8,10,8,10)
        ));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        t.setForeground(new Color(120,125,135));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(t); card.add(valueLabel);
        return card;
    }

    private JPanel buildCategoryRow(String name, double amount, double pct, Color color) {
        JPanel row = new JPanel(new BorderLayout(10, 4));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230,234,240),1),
            BorderFactory.createEmptyBorder(10,14,10,14)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        // Chấm màu + tên
        JPanel left = new JPanel(new BorderLayout(8,0));
        left.setBackground(Color.WHITE);
        JPanel dot = new JPanel();
        dot.setBackground(color);
        dot.setPreferredSize(new Dimension(4, 40));
        JLabel lblName = new JLabel(name);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblName.setForeground(new Color(40,50,70));
        JLabel lblAmt = new JLabel(MONEY.format(amount) + " VND");
        lblAmt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAmt.setForeground(new Color(120,125,135));
        JPanel namePanel = new JPanel(new GridLayout(2,1,0,2));
        namePanel.setBackground(Color.WHITE);
        namePanel.add(lblName); namePanel.add(lblAmt);
        left.add(dot, BorderLayout.WEST);
        left.add(namePanel, BorderLayout.CENTER);

        // Progress bar
        JProgressBar progress = new JProgressBar(0, 100);
        progress.setValue((int)(pct * 100));
        progress.setStringPainted(false);
        progress.setForeground(color);
        progress.setBackground(new Color(240,242,246));
        progress.setBorder(null);
        progress.setPreferredSize(new Dimension(0, 6));

        JLabel lblPct = new JLabel(String.format("%.0f%%", pct*100), SwingConstants.RIGHT);
        lblPct.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPct.setForeground(color);
        lblPct.setPreferredSize(new Dimension(50, 20));

        JPanel right2 = new JPanel(new BorderLayout(6,0));
        right2.setBackground(Color.WHITE);
        right2.add(progress, BorderLayout.CENTER);
        right2.add(lblPct, BorderLayout.EAST);

        row.add(left, BorderLayout.CENTER);
        row.add(right2, BorderLayout.SOUTH);
        return row;
    }

    private JPanel buildHistoryRow(String month, double inc, double exp, double bal) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230,234,240),1),
            BorderFactory.createEmptyBorder(10,14,10,14)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        // Tháng bên trái
        JLabel lblMonth = new JLabel(month, SwingConstants.CENTER);
        lblMonth.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMonth.setForeground(new Color(30,90,168));
        lblMonth.setPreferredSize(new Dimension(70,40));

        // Thu / Chi giữa
        JPanel mid = new JPanel(new GridLayout(2,1,0,2));
        mid.setBackground(Color.WHITE);
        JLabel lInc = new JLabel("Thu  " + MONEY.format(inc) + " VND");
        lInc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lInc.setForeground(new Color(39,139,74));
        JLabel lExp = new JLabel("Chi  " + MONEY.format(exp) + " VND");
        lExp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lExp.setForeground(new Color(200,40,40));
        mid.add(lInc); mid.add(lExp);

        // Số dư bên phải
        JPanel right2 = new JPanel(new BorderLayout());
        right2.setBackground(Color.WHITE);
        JLabel lNote = new JLabel("Còn lại", SwingConstants.RIGHT);
        lNote.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lNote.setForeground(new Color(150,155,165));
        JLabel lBal = new JLabel(MONEY.format(bal) + " VND", SwingConstants.RIGHT);
        lBal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lBal.setForeground(bal >= 0 ? new Color(30,90,168) : new Color(200,40,40));
        right2.add(lNote, BorderLayout.NORTH);
        right2.add(lBal, BorderLayout.CENTER);

        row.add(lblMonth, BorderLayout.WEST);
        row.add(mid, BorderLayout.CENTER);
        row.add(right2, BorderLayout.EAST);
        return row;
    }

    private JPanel makeLegend(String text, Color color) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setBackground(new Color(248,249,252));
        JPanel dot = new JPanel();
        dot.setBackground(color);
        dot.setPreferredSize(new Dimension(12,12));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(80,85,95));
        p.add(dot); p.add(lbl);
        return p;
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setPreferredSize(new Dimension(170, 34));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setOpaque(true); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ================================================================
    //  INNER CLASS 1 — Donut Chart
    // ================================================================
    static class DonutChartPanel extends JPanel {
        private double income = 0, expense = 0;
        private static final Color C_INC = new Color(72,199,142);
        private static final Color C_EXP = new Color(255,100,110);
        private static final Color C_EMPTY = new Color(215,220,230);
        private static final DecimalFormat MONEY = new DecimalFormat("#,###");

        public void setData(double i, double e) { income=i; expense=e; }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w=getWidth(), h=getHeight();
            int diam = Math.min(w-180, h-50);
            if (diam < 100) diam = 150;
            int thick = diam/4, cx=w/2, cy=h/2;
            int x=cx-diam/2, y=cy-diam/2;
            double total = income+expense;

            if (total==0) {
                drawSlice(g2,x,y,diam,thick,0,360,C_EMPTY);
                drawCenterText(g2,cx,cy,"Chưa có","dữ liệu",new Color(140,148,162),new Color(140,148,162));
            } else {
                int incArc = (int)((income/total)*360);
                drawSlice(g2,x,y,diam,thick,90,-(360-incArc),C_EXP);
                drawSlice(g2,x,y,diam,thick,90-( 360-incArc),-incArc,C_INC);
                g2.setColor(new Color(248,249,252));
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(x,y,diam,diam);
                g2.drawOval(x+thick,y+thick,diam-2*thick,diam-2*thick);

                drawCenterText(g2,cx,cy,"Tổng",MONEY.format(total)+" VND",
                    new Color(140,148,162), new Color(30,90,168));

                double pI=income/total*100, pE=expense/total*100;
                drawLegendSide(g2,x-10,cy,C_EXP,String.format("%.0f%%",pE),"Chi tiêu",false);
                drawLegendSide(g2,x+diam+10,cy,C_INC,String.format("%.0f%%",pI),"Thu nhập",true);
            }
        }

        private void drawSlice(Graphics2D g2,int x,int y,int d,int t,int s,int a,Color c){
            Area ar=new Area(new Arc2D.Double(x,y,d,d,s,a,Arc2D.PIE));
            ar.subtract(new Area(new Ellipse2D.Double(x+t,y+t,d-2.0*t,d-2.0*t)));
            g2.setColor(c); g2.fill(ar);
        }

        private void drawCenterText(Graphics2D g2,int cx,int cy,
                                     String top,String bot,Color c1,Color c2){
            g2.setFont(new Font("Segoe UI",Font.PLAIN,11));
            g2.setColor(c1);
            FontMetrics fm=g2.getFontMetrics();
            g2.drawString(top,cx-fm.stringWidth(top)/2,cy-4);
            g2.setFont(new Font("Segoe UI",Font.BOLD,13));
            g2.setColor(c2);
            fm=g2.getFontMetrics();
            g2.drawString(bot,cx-fm.stringWidth(bot)/2,cy+13);
        }

        private void drawLegendSide(Graphics2D g2,int bx,int by,Color color,
                                     String pct,String label,boolean left){
            g2.setFont(new Font("Segoe UI",Font.BOLD,16));
            FontMetrics fm=g2.getFontMetrics();
            int pw=fm.stringWidth(pct);
            g2.setFont(new Font("Segoe UI",Font.PLAIN,11));
            FontMetrics fm2=g2.getFontMetrics();
            int lw=fm2.stringWidth(label);
            int maxW=Math.max(pw,lw);
            int tx=left?bx+14:bx-maxW-14;
            g2.setColor(color);
            g2.fillOval(left?bx:bx-10,by-6,10,10);
            g2.setFont(new Font("Segoe UI",Font.BOLD,16));
            g2.drawString(pct,tx,by+6);
            g2.setFont(new Font("Segoe UI",Font.PLAIN,11));
            g2.setColor(new Color(120,125,135));
            g2.drawString(label,left?bx+14:bx-lw-14,by+22);
        }
    }

    // ================================================================
    //  INNER CLASS 2 — Gauge (nửa vòng tròn)
    // ================================================================
    static class GaugePanel extends JPanel {
        private double spent=0, budget=1;
        private static final Color C_USED  = new Color(255, 130, 150);
        private static final Color C_OVER  = new Color(255,100,110);
        private static final Color C_TRACK = new Color(72, 199, 142);

        public void setData(double spent, double budget) {
            this.spent=spent; this.budget=Math.max(budget,1);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w=getWidth(), h=getHeight();
            int diam=Math.min(w-60, (h-40)*2);
            if(diam<120) diam=120;
            int thick=diam/6;
            int cx=w/2, cy=h-20;
            int x=cx-diam/2, y=cy-diam;

            double ratio=Math.min(spent/budget,1.0);
            int usedArc=(int)(ratio*180);
            boolean over=spent>budget;

            // Track (nền xám)
            g2.setColor(C_TRACK);
            g2.setStroke(new BasicStroke(thick, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(x+thick/2, y+thick/2, diam-thick, diam-thick, 180, 180);

            // Phần đã dùng
            Color fillColor = over ? C_OVER : C_USED;
            g2.setColor(fillColor);
            g2.drawArc(x+thick/2, y+thick/2, diam-thick, diam-thick, 180, usedArc);

            // Chữ giữa
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.setColor(new Color(60, 65, 80));
            FontMetrics fm = g2.getFontMetrics();
            String pctStr = String.format("%.0f%%", ratio * 100);
            g2.drawString(pctStr, cx - fm.stringWidth(pctStr)/2, cy - 10);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(new Color(100, 105, 115));
            fm = g2.getFontMetrics();
            String subStr = over ? "Đã vượt ngân sách!" : "Đã sử dụng";
            g2.drawString(subStr, cx - fm.stringWidth(subStr)/2, cy + 12);
        }
    }

    // ================================================================
    //  INNER CLASS 3 — Bar Chart
    // ================================================================
    static class BarChartPanel extends JPanel {
        private String[] labels = {};
        private double[] incomes = {}, expenses = {};
        private static final Color C_INC = new Color(72,199,142);
        private static final Color C_EXP = new Color(255,100,110);

        public void setData(String[] labels, double[] inc, double[] exp) {
            this.labels=labels; this.incomes=inc; this.expenses=exp;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (labels.length==0) return;
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w=getWidth(), h=getHeight();
            int padL=40, padR=16, padT=16, padB=36;
            int chartW=w-padL-padR, chartH=h-padT-padB;

            // Max value
            double maxVal=1;
            for(double v:incomes) maxVal=Math.max(maxVal,v);
            for(double v:expenses) maxVal=Math.max(maxVal,v);
            maxVal *= 1.15;

            // Đường kẻ ngang
            g2.setColor(new Color(235,238,245));
            g2.setStroke(new BasicStroke(1));
            int gridLines=4;
            for(int i=0;i<=gridLines;i++){
                int gy=padT+chartH-(int)(chartH*(double)i/gridLines);
                g2.drawLine(padL,gy,padL+chartW,gy);
                long val=(long)(maxVal*i/gridLines);
                String s=val>=1000?(val/1000)+"K":String.valueOf(val);
                g2.setFont(new Font("Segoe UI",Font.PLAIN,9));
                g2.setColor(new Color(160,165,175));
                g2.drawString(s,2,gy+4);
                g2.setColor(new Color(235,238,245));
            }

            // Cột
            int n=labels.length;
            int groupW=chartW/n;
            int barW=Math.min(groupW/3,24);
            int gap=4;

            for(int i=0;i<n;i++){
                int gx=padL+i*groupW+groupW/2;

                // Cột thu
                int incH=(int)(chartH*(incomes[i]/maxVal));
                int incX=gx-barW-gap/2;
                int incY=padT+chartH-incH;
                g2.setColor(C_INC);
                g2.fillRoundRect(incX,incY,barW,incH,6,6);

                // Cột chi
                int expH=(int)(chartH*(expenses[i]/maxVal));
                int expX=gx+gap/2;
                int expY=padT+chartH-expH;
                g2.setColor(C_EXP);
                g2.fillRoundRect(expX,expY,barW,expH,6,6);

                // Label tháng
                g2.setFont(new Font("Segoe UI",Font.PLAIN,10));
                g2.setColor(new Color(100,105,115));
                FontMetrics fm=g2.getFontMetrics();
                String lbl=labels[i];
                g2.drawString(lbl,gx-fm.stringWidth(lbl)/2,h-padB+16);
            }

            // Trục X
            g2.setColor(new Color(200,205,215));
            g2.setStroke(new BasicStroke(1));
            g2.drawLine(padL,padT+chartH,padL+chartW,padT+chartH);
        }
    }
}