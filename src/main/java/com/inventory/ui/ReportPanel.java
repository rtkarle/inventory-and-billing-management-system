package com.inventory.ui;

import com.inventory.model.Product;
import com.inventory.model.Sale;
import com.inventory.model.User;
import com.inventory.service.ProductService;
import com.inventory.service.SalesService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Report Panel - Daily/Monthly sales reports, inventory status, CSV export.
 */
public class ReportPanel extends JPanel {

    private final MainFrame mainFrame;
    private final SalesService salesService;
    private final ProductService productService;
    private User currentUser;

    private JTabbedPane tabs;

    // Daily report
    private JSpinner spnDailyDate;
    private JTable tblDaily;
    private DefaultTableModel dailyModel;
    private JLabel lblDailyTotal, lblDailyCount;

    // Monthly report
    private JSpinner spnYear;
    private JComboBox<String> cmbMonth;
    private JTable tblMonthly;
    private DefaultTableModel monthlyModel;
    private JLabel lblMonthlyTotal, lblMonthlyCount;

    // Inventory report
    private JTable tblInventory;
    private DefaultTableModel inventoryModel;
    private JLabel lblInventoryValue, lblLowStockCount;

    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final String[] MONTHS = {
        "January","February","March","April","May","June",
        "July","August","September","October","November","December"
    };

    public ReportPanel(MainFrame mainFrame, SalesService salesService, ProductService productService) {
        this.mainFrame      = mainFrame;
        this.salesService   = salesService;
        this.productService = productService;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("📊  Reports & Analytics");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("📅 Daily Sales",    buildDailyTab());
        tabs.addTab("📆 Monthly Sales",  buildMonthlyTab());
        tabs.addTab("📦 Inventory",      buildInventoryTab());
        add(tabs, BorderLayout.CENTER);
    }

    // ── Daily Sales Tab ───────────────────────────────────────────────────────
    private JPanel buildDailyTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setBackground(new Color(245, 245, 250));

        // Controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);

        spnDailyDate = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spnDailyDate, "dd/MM/yyyy");
        spnDailyDate.setEditor(dateEditor);
        spnDailyDate.setValue(new Date());
        spnDailyDate.setPreferredSize(new Dimension(130, 30));

        JButton btnLoad = actionBtn("Load Report", new Color(13, 110, 253));
        btnLoad.addActionListener(e -> loadDailyReport());

        JButton btnExport = actionBtn("Export CSV", new Color(25, 135, 84));
        btnExport.addActionListener(e -> exportDailyCSV());

        controls.add(new JLabel("Date:"));
        controls.add(spnDailyDate);
        controls.add(btnLoad);
        controls.add(btnExport);

        // Summary
        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        summary.setOpaque(false);
        lblDailyTotal = summaryLabel("Total: ₹0.00", new Color(25, 135, 84));
        lblDailyCount = summaryLabel("Transactions: 0", new Color(13, 110, 253));
        summary.add(lblDailyTotal);
        summary.add(lblDailyCount);

        // Table
        String[] cols = {"Bill No", "Time", "Items", "Total (₹)", "Payment"};
        dailyModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDaily = styledTable(dailyModel);

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 6));
        top.setOpaque(false);
        top.add(controls);
        top.add(summary);

        p.add(top,                    BorderLayout.NORTH);
        p.add(new JScrollPane(tblDaily), BorderLayout.CENTER);
        return p;
    }

    // ── Monthly Sales Tab ─────────────────────────────────────────────────────
    private JPanel buildMonthlyTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setBackground(new Color(245, 245, 250));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);

        Calendar cal = Calendar.getInstance();
        spnYear = new JSpinner(new SpinnerNumberModel(cal.get(Calendar.YEAR), 2000, 2100, 1));
        spnYear.setPreferredSize(new Dimension(80, 30));

        cmbMonth = new JComboBox<>(MONTHS);
        cmbMonth.setSelectedIndex(cal.get(Calendar.MONTH));
        cmbMonth.setPreferredSize(new Dimension(120, 30));

        JButton btnLoad   = actionBtn("Load Report", new Color(13, 110, 253));
        JButton btnExport = actionBtn("Export CSV",  new Color(25, 135, 84));
        btnLoad.addActionListener(e   -> loadMonthlyReport());
        btnExport.addActionListener(e -> exportMonthlyCSV());

        controls.add(new JLabel("Year:"));
        controls.add(spnYear);
        controls.add(new JLabel("Month:"));
        controls.add(cmbMonth);
        controls.add(btnLoad);
        controls.add(btnExport);

        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        summary.setOpaque(false);
        lblMonthlyTotal = summaryLabel("Total: ₹0.00", new Color(25, 135, 84));
        lblMonthlyCount = summaryLabel("Transactions: 0", new Color(13, 110, 253));
        summary.add(lblMonthlyTotal);
        summary.add(lblMonthlyCount);

        String[] cols = {"Bill No", "Date", "Items", "Total (₹)", "Payment"};
        monthlyModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblMonthly = styledTable(monthlyModel);

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 6));
        top.setOpaque(false);
        top.add(controls);
        top.add(summary);

        p.add(top,                      BorderLayout.NORTH);
        p.add(new JScrollPane(tblMonthly), BorderLayout.CENTER);
        return p;
    }

    // ── Inventory Tab ─────────────────────────────────────────────────────────
    private JPanel buildInventoryTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setBackground(new Color(245, 245, 250));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);

        JButton btnLoad   = actionBtn("Refresh",    new Color(13, 110, 253));
        JButton btnExport = actionBtn("Export CSV", new Color(25, 135, 84));
        btnLoad.addActionListener(e   -> loadInventoryReport());
        btnExport.addActionListener(e -> exportInventoryCSV());

        controls.add(btnLoad);
        controls.add(btnExport);

        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        summary.setOpaque(false);
        lblInventoryValue  = summaryLabel("Total Value: ₹0.00", new Color(25, 135, 84));
        lblLowStockCount   = summaryLabel("Low Stock: 0",        new Color(220, 53, 69));
        summary.add(lblInventoryValue);
        summary.add(lblLowStockCount);

        String[] cols = {"ID", "Product Name", "Category", "Price (₹)", "Qty", "Value (₹)", "Status"};
        inventoryModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblInventory = styledTable(inventoryModel);

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 6));
        top.setOpaque(false);
        top.add(controls);
        top.add(summary);

        p.add(top,                        BorderLayout.NORTH);
        p.add(new JScrollPane(tblInventory), BorderLayout.CENTER);
        return p;
    }

    // ── Data loading ──────────────────────────────────────────────────────────
    private void loadDailyReport() {
        Date date = (Date) spnDailyDate.getValue();
        SwingWorker<List<Sale>, Void> worker = new SwingWorker<>() {
            @Override protected List<Sale> doInBackground() {
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0);
                Date start = cal.getTime();
                cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59); cal.set(Calendar.SECOND, 59);
                Date end = cal.getTime();
                return salesService.getSalesByDateRange(start, end);
            }
            @Override protected void done() {
                try {
                    List<Sale> sales = get();
                    dailyModel.setRowCount(0);
                    BigDecimal total = BigDecimal.ZERO;
                    for (Sale s : sales) {
                        dailyModel.addRow(new Object[]{
                                s.getBillNumber(),
                                DATE_FMT.format(s.getSaleDate()),
                                s.getItems() != null ? s.getItems().size() : 0,
                                String.format("%.2f", s.getTotalAmount().doubleValue()),
                                "Cash"
                        });
                        total = total.add(s.getTotalAmount());
                    }
                    lblDailyTotal.setText(String.format("Total: ₹%.2f", total.doubleValue()));
                    lblDailyCount.setText("Transactions: " + sales.size());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(mainFrame, "Error loading report: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void loadMonthlyReport() {
        int year  = (int) spnYear.getValue();
        int month = cmbMonth.getSelectedIndex() + 1;
        SwingWorker<List<Sale>, Void> worker = new SwingWorker<>() {
            @Override protected List<Sale> doInBackground() {
                Calendar cal = Calendar.getInstance();
                cal.set(year, month - 1, 1, 0, 0, 0);
                Date start = cal.getTime();
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59); cal.set(Calendar.SECOND, 59);
                Date end = cal.getTime();
                return salesService.getSalesByDateRange(start, end);
            }
            @Override protected void done() {
                try {
                    List<Sale> sales = get();
                    monthlyModel.setRowCount(0);
                    BigDecimal total = BigDecimal.ZERO;
                    for (Sale s : sales) {
                        monthlyModel.addRow(new Object[]{
                                s.getBillNumber(),
                                DATE_FMT.format(s.getSaleDate()),
                                s.getItems() != null ? s.getItems().size() : 0,
                                String.format("%.2f", s.getTotalAmount().doubleValue()),
                                "Cash"
                        });
                        total = total.add(s.getTotalAmount());
                    }
                    lblMonthlyTotal.setText(String.format("Total: ₹%.2f", total.doubleValue()));
                    lblMonthlyCount.setText("Transactions: " + sales.size());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(mainFrame, "Error loading report: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void loadInventoryReport() {
        SwingWorker<List<Product>, Void> worker = new SwingWorker<>() {
            @Override protected List<Product> doInBackground() { return productService.getAllProducts(); }
            @Override protected void done() {
                try {
                    List<Product> products = get();
                    inventoryModel.setRowCount(0);
                    BigDecimal totalValue = BigDecimal.ZERO;
                    int lowCount = 0;
                    for (Product p : products) {
                        BigDecimal value = p.getPrice().multiply(BigDecimal.valueOf(p.getQuantity()));
                        String status = p.getQuantity() == 0 ? "Out of Stock"
                                : p.getQuantity() <= 10 ? "Low Stock" : "In Stock";
                        if (p.getQuantity() <= 10) lowCount++;
                        inventoryModel.addRow(new Object[]{
                                p.getId(), p.getName(), p.getCategoryId(),
                                String.format("%.2f", p.getPrice().doubleValue()),
                                p.getQuantity(),
                                String.format("%.2f", value.doubleValue()),
                                status
                        });
                        totalValue = totalValue.add(value);
                    }
                    lblInventoryValue.setText(String.format("Total Value: ₹%.2f", totalValue.doubleValue()));
                    lblLowStockCount.setText("Low Stock: " + lowCount);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(mainFrame, "Error loading inventory: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    // ── CSV Export ────────────────────────────────────────────────────────────
    private void exportDailyCSV() { exportTableToCSV(dailyModel, "daily_report"); }
    private void exportMonthlyCSV() { exportTableToCSV(monthlyModel, "monthly_report"); }
    private void exportInventoryCSV() { exportTableToCSV(inventoryModel, "inventory_report"); }

    private void exportTableToCSV(DefaultTableModel model, String prefix) {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(mainFrame, "No data to export. Load report first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(prefix + "_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv"));
        if (chooser.showSaveDialog(mainFrame) != JFileChooser.APPROVE_OPTION) return;

        try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
            // Header
            for (int c = 0; c < model.getColumnCount(); c++) {
                fw.write(model.getColumnName(c));
                if (c < model.getColumnCount() - 1) fw.write(",");
            }
            fw.write("\n");
            // Rows
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object val = model.getValueAt(r, c);
                    fw.write(val != null ? val.toString() : "");
                    if (c < model.getColumnCount() - 1) fw.write(",");
                }
                fw.write("\n");
            }
            JOptionPane.showMessageDialog(mainFrame, "✅ Exported to: " + chooser.getSelectedFile().getName(),
                    "Export Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(mainFrame, "Export failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(28);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(33, 37, 41));
        t.getTableHeader().setForeground(Color.WHITE);
        t.setGridColor(new Color(230, 230, 235));
        t.setSelectionBackground(new Color(200, 220, 255));
        return t;
    }

    private JButton actionBtn(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JLabel summaryLabel(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(color);
        return l;
    }

    // ── Public API ────────────────────────────────────────────────────────────
    public void setCurrentUser(User user) { this.currentUser = user; }

    public void refreshData() {
        loadDailyReport();
        loadInventoryReport();
    }
}
