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
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dashboard panel showing key metrics and recent sales.
 */
public class DashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final ProductService productService;
    private final SalesService salesService;
    private User currentUser;

    private JLabel lblTotalProducts;
    private JLabel lblTodaySales;
    private JLabel lblTodayRevenue;
    private JLabel lblLowStock;
    private JTable tblRecentSales;
    private DefaultTableModel tableModel;
    private JLabel lblWelcome;

    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    public DashboardPanel(MainFrame mainFrame, ProductService productService, SalesService salesService) {
        this.mainFrame      = mainFrame;
        this.productService = productService;
        this.salesService   = salesService;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ── Header ──────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        lblWelcome = new JLabel("Welcome back!");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(new Color(33, 37, 41));

        JLabel lblDate = new JLabel(new SimpleDateFormat("EEEE, dd MMMM yyyy").format(new java.util.Date()));
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDate.setForeground(Color.GRAY);

        JButton btnRefresh = new JButton("⟳ Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> refreshData());

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerRight.setOpaque(false);
        headerRight.add(btnRefresh);

        JPanel headerLeft = new JPanel(new GridLayout(2, 1));
        headerLeft.setOpaque(false);
        headerLeft.add(lblWelcome);
        headerLeft.add(lblDate);

        header.add(headerLeft,  BorderLayout.WEST);
        header.add(headerRight, BorderLayout.EAST);

        // ── Stat cards ──────────────────────────────────────────────────────
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);

        lblTotalProducts = new JLabel("0");
        lblTodaySales    = new JLabel("0");
        lblTodayRevenue  = new JLabel("₹0");
        lblLowStock      = new JLabel("0");

        statsPanel.add(createStatCard("📦 Total Products", lblTotalProducts, new Color(13, 110, 253)));
        statsPanel.add(createStatCard("🧾 Today's Sales",  lblTodaySales,    new Color(25, 135, 84)));
        statsPanel.add(createStatCard("💰 Today's Revenue", lblTodayRevenue, new Color(255, 153, 0)));
        statsPanel.add(createStatCard("⚠ Low Stock Items", lblLowStock,     new Color(220, 53, 69)));

        // ── Quick actions ────────────────────────────────────────────────────
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionsPanel.setOpaque(false);

        JLabel lblActions = new JLabel("Quick Actions:");
        lblActions.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JButton btnNewSale    = createActionButton("🧾 New Sale",       new Color(25, 135, 84));
        JButton btnAddProduct = createActionButton("➕ Add Product",    new Color(13, 110, 253));
        JButton btnReports    = createActionButton("📊 View Reports",   new Color(108, 117, 125));
        JButton btnLowStock   = createActionButton("⚠ Low Stock Alert", new Color(220, 53, 69));

        btnNewSale.addActionListener(e    -> mainFrame.showPanel(MainFrame.BILLING_PANEL));
        btnAddProduct.addActionListener(e -> mainFrame.showPanel(MainFrame.PRODUCT_PANEL));
        btnReports.addActionListener(e    -> mainFrame.showPanel(MainFrame.REPORT_PANEL));
        btnLowStock.addActionListener(e   -> showLowStockDialog());

        actionsPanel.add(lblActions);
        actionsPanel.add(Box.createHorizontalStrut(10));
        actionsPanel.add(btnNewSale);
        actionsPanel.add(btnAddProduct);
        actionsPanel.add(btnReports);
        actionsPanel.add(btnLowStock);

        // ── Recent sales table ───────────────────────────────────────────────
        JPanel tablePanel = new JPanel(new BorderLayout(0, 8));
        tablePanel.setOpaque(false);

        JLabel lblRecent = new JLabel("Recent Sales");
        lblRecent.setFont(new Font("Segoe UI", Font.BOLD, 16));

        String[] cols = {"Bill Number", "Date & Time", "Amount", "Payment", "Cashier"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tblRecentSales = new JTable(tableModel);
        tblRecentSales.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblRecentSales.setRowHeight(30);
        tblRecentSales.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblRecentSales.getTableHeader().setBackground(new Color(33, 37, 41));
        tblRecentSales.getTableHeader().setForeground(Color.WHITE);
        tblRecentSales.setSelectionBackground(new Color(200, 220, 255));
        tblRecentSales.setGridColor(new Color(230, 230, 235));
        tblRecentSales.setShowGrid(true);

        JScrollPane scrollPane = new JScrollPane(tblRecentSales);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 230)));

        tablePanel.add(lblRecent,  BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // ── Layout ──────────────────────────────────────────────────────────
        JPanel topSection = new JPanel(new GridLayout(3, 1, 0, 12));
        topSection.setOpaque(false);
        topSection.add(header);
        topSection.add(statsPanel);
        topSection.add(actionsPanel);

        add(topSection,  BorderLayout.NORTH);
        add(tablePanel,  BorderLayout.CENTER);
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                new EmptyBorder(16, 16, 16, 16)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(Color.GRAY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(accentColor);

        card.add(lblTitle,   BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JButton createActionButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    private void showLowStockDialog() {
        List<Product> lowStock = productService.getLowStockProducts(10);
        if (lowStock.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No low stock items!", "Low Stock", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("Low Stock Products:\n\n");
        for (Product p : lowStock) {
            sb.append(String.format("• %-25s  Qty: %d\n", p.getName(), p.getQuantity()));
        }
        JOptionPane.showMessageDialog(mainFrame, sb.toString(), "⚠ Low Stock Alert", JOptionPane.WARNING_MESSAGE);
    }

    // ── Public API ──────────────────────────────────────────────────────────

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (user != null) {
            lblWelcome.setText("Welcome back, " + user.getUsername() + "!");
        }
    }

    public void refreshData() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int totalProducts, todaySalesCount, lowStockCount;
            double todayRevenue;
            List<Sale> recentSales;

            @Override
            protected Void doInBackground() {
                totalProducts  = productService.getProductCount();
                recentSales    = salesService.getTodaySales();
                todaySalesCount = recentSales.size();
                todayRevenue   = recentSales.stream()
                        .mapToDouble(s -> s.getTotalAmount().doubleValue()).sum();
                lowStockCount  = productService.getLowStockProducts(10).size();
                return null;
            }

            @Override
            protected void done() {
                lblTotalProducts.setText(String.valueOf(totalProducts));
                lblTodaySales.setText(String.valueOf(todaySalesCount));
                lblTodayRevenue.setText(String.format("₹%.2f", todayRevenue));
                lblLowStock.setText(String.valueOf(lowStockCount));

                tableModel.setRowCount(0);
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                int limit = Math.min(recentSales.size(), 20);
                for (int i = 0; i < limit; i++) {
                    Sale s = recentSales.get(i);
                    tableModel.addRow(new Object[]{
                            s.getBillNumber(),
                            sdf.format(s.getSaleDate()),
                            String.format("₹%.2f", s.getTotalAmount().doubleValue()),
                            "Cash",
                            "User #" + s.getUserId()
                    });
                }
            }
        };
        worker.execute();
    }
}
