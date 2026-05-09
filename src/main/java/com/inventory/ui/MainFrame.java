package com.inventory.ui;

import com.inventory.dao.ProductDAO;
import com.inventory.dao.ProductDAOImpl;
import com.inventory.dao.SalesDAO;
import com.inventory.dao.SalesDAOImpl;
import com.inventory.dao.UserDAO;
import com.inventory.dao.UserDAOImpl;
import com.inventory.model.User;
import com.inventory.service.AuthService;
import com.inventory.service.AuthServiceImpl;
import com.inventory.service.ProductService;
import com.inventory.service.ProductServiceImpl;
import com.inventory.service.SalesService;
import com.inventory.service.SalesServiceImpl;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application frame using CardLayout for screen navigation.
 * Manages all panels and provides role-based menu bar.
 */
public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JLabel statusLabel;
    private JLabel userLabel;
    private User currentUser;

    // Panel names for CardLayout
    public static final String LOGIN_PANEL     = "LOGIN";
    public static final String DASHBOARD_PANEL = "DASHBOARD";
    public static final String PRODUCT_PANEL   = "PRODUCTS";
    public static final String BILLING_PANEL   = "BILLING";
    public static final String REPORT_PANEL    = "REPORTS";

    // Services
    private AuthService authService;
    private ProductService productService;
    private SalesService salesService;

    // Panels
    private LoginPanel loginPanel;
    private DashboardPanel dashboardPanel;
    private ProductManagementPanel productPanel;
    private BillingPanel billingPanel;
    private ReportPanel reportPanel;

    // Menu items (shown/hidden based on role)
    private JMenuBar menuBar;
    private JMenuItem miProducts;
    private JMenuItem miBilling;
    private JMenuItem miReports;
    private JMenuItem miUsers;
    private JMenuItem miLogout;

    public MainFrame() {
        initServices();
        initComponents();
        initMenuBar();
        initStatusBar();
        showPanel(LOGIN_PANEL);
    }

    private void initServices() {
        UserDAO userDAO         = new UserDAOImpl();
        ProductDAO productDAO   = new ProductDAOImpl();
        SalesDAO salesDAO       = new SalesDAOImpl();

        authService    = new AuthServiceImpl(userDAO);
        productService = new ProductServiceImpl(productDAO);
        salesService   = new SalesServiceImpl(salesDAO, productDAO, productService);
    }

    private void initComponents() {
        setTitle("Inventory & Billing Management System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(245, 245, 250));

        // Create panels
        loginPanel   = new LoginPanel(this, authService);
        dashboardPanel = new DashboardPanel(this, productService, salesService);
        productPanel = new ProductManagementPanel(this, productService);
        billingPanel = new BillingPanel(this, productService, salesService);
        reportPanel  = new ReportPanel(this, salesService, productService);

        mainPanel.add(loginPanel,    LOGIN_PANEL);
        mainPanel.add(dashboardPanel, DASHBOARD_PANEL);
        mainPanel.add(productPanel,  PRODUCT_PANEL);
        mainPanel.add(billingPanel,  BILLING_PANEL);
        mainPanel.add(reportPanel,   REPORT_PANEL);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void initMenuBar() {
        menuBar = new JMenuBar();
        menuBar.setBackground(new Color(33, 37, 41));
        menuBar.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));

        // Navigation menu
        JMenu navMenu = createStyledMenu("Navigation");

        JMenuItem miDashboard = createStyledMenuItem("Dashboard", "🏠");
        miDashboard.addActionListener(e -> showPanel(DASHBOARD_PANEL));

        miProducts = createStyledMenuItem("Products", "📦");
        miProducts.addActionListener(e -> showPanel(PRODUCT_PANEL));

        miBilling = createStyledMenuItem("Billing", "🧾");
        miBilling.addActionListener(e -> showPanel(BILLING_PANEL));

        miReports = createStyledMenuItem("Reports", "📊");
        miReports.addActionListener(e -> showPanel(REPORT_PANEL));

        navMenu.add(miDashboard);
        navMenu.add(miProducts);
        navMenu.add(miBilling);
        navMenu.add(miReports);

        // Admin menu
        JMenu adminMenu = createStyledMenu("Admin");
        miUsers = createStyledMenuItem("Manage Users", "👥");
        miUsers.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "User management coming soon!", "Info", JOptionPane.INFORMATION_MESSAGE));
        adminMenu.add(miUsers);

        // Account menu
        JMenu accountMenu = createStyledMenu("Account");
        miLogout = createStyledMenuItem("Logout", "🚪");
        miLogout.addActionListener(e -> logout());
        accountMenu.add(miLogout);

        menuBar.add(navMenu);
        menuBar.add(adminMenu);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(accountMenu);

        setJMenuBar(menuBar);
        menuBar.setVisible(false); // Hidden until login
    }

    private void initStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(33, 37, 41));
        statusBar.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        statusBar.setPreferredSize(new Dimension(0, 28));

        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(Color.LIGHT_GRAY);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        userLabel = new JLabel("");
        userLabel.setForeground(new Color(100, 200, 100));
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(userLabel,   BorderLayout.EAST);

        add(statusBar, BorderLayout.SOUTH);
    }

    // ── Public API ──────────────────────────────────────────────────────────

    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
        setStatus("Viewing: " + panelName.toLowerCase());

        // Refresh data when switching panels
        if (DASHBOARD_PANEL.equals(panelName) && dashboardPanel != null) {
            dashboardPanel.refreshData();
        } else if (PRODUCT_PANEL.equals(panelName) && productPanel != null) {
            productPanel.refreshData();
        } else if (BILLING_PANEL.equals(panelName) && billingPanel != null) {
            billingPanel.refreshProducts();
        } else if (REPORT_PANEL.equals(panelName) && reportPanel != null) {
            reportPanel.refreshData();
        }
    }

    public void onLoginSuccess(User user) {
        this.currentUser = user;
        menuBar.setVisible(true);

        // Role-based menu visibility
        boolean isAdmin = "ADMIN".equals(user.getRole());
        miUsers.setEnabled(isAdmin);
        miProducts.setEnabled(isAdmin);

        userLabel.setText("👤 " + user.getUsername() + "  [" + user.getRole() + "]  ");
        setStatus("Welcome, " + user.getUsername() + "!");

        // Pass user to panels
        dashboardPanel.setCurrentUser(user);
        productPanel.setCurrentUser(user);
        billingPanel.setCurrentUser(user);
        reportPanel.setCurrentUser(user);

        showPanel(DASHBOARD_PANEL);
    }

    public void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Confirm Logout",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            currentUser = null;
            menuBar.setVisible(false);
            userLabel.setText("");
            loginPanel.clearFields();
            showPanel(LOGIN_PANEL);
            setStatus("Logged out.");
        }
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    public User getCurrentUser() { return currentUser; }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private JMenu createStyledMenu(String text) {
        JMenu menu = new JMenu(text);
        menu.setForeground(Color.WHITE);
        menu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return menu;
    }

    private JMenuItem createStyledMenuItem(String text, String icon) {
        JMenuItem item = new JMenuItem(icon + "  " + text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return item;
    }

    private void confirmExit() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit?", "Confirm Exit",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // ── Entry point ──────────────────────────────────────────────────────────

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
