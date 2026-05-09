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
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Billing Panel - Cart management, product search, real-time total, payment processing.
 */
public class BillingPanel extends JPanel {

    private final MainFrame mainFrame;
    private final ProductService productService;
    private final SalesService salesService;
    private User currentUser;

    // Cart data: productId -> {product, quantity}
    private final Map<Integer, Object[]> cart = new HashMap<>();

    // Product search
    private JTextField txtProductSearch;
    private JList<String> productList;
    private DefaultListModel<String> productListModel;
    private List<Product> allProducts;

    // Cart table
    private JTable cartTable;
    private DefaultTableModel cartModel;

    // Totals & payment
    private JLabel lblSubtotal, lblTax, lblTotal, lblChange;
    private JTextField txtAmountPaid;
    private JComboBox<String> cmbPayment;
    private JButton btnGenerateBill, btnClearCart;
    private JSpinner spnQty;

    public BillingPanel(MainFrame mainFrame, ProductService productService, SalesService salesService) {
        this.mainFrame      = mainFrame;
        this.productService = productService;
        this.salesService   = salesService;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // Title
        JLabel title = new JLabel("🧾  Billing System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // Left: product search
        add(buildProductSearchPanel(), BorderLayout.WEST);

        // Center: cart
        add(buildCartPanel(), BorderLayout.CENTER);

        // Right: payment
        add(buildPaymentPanel(), BorderLayout.EAST);
    }

    // ── Product Search ────────────────────────────────────────────────────────
    private JPanel buildProductSearchPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 230)),
                new EmptyBorder(12, 12, 12, 12)));
        p.setPreferredSize(new Dimension(260, 0));

        JLabel lbl = new JLabel("Search Products");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));

        txtProductSearch = new JTextField();
        txtProductSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtProductSearch.putClientProperty("JTextField.placeholderText", "Type to search...");
        txtProductSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filterProducts(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filterProducts(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterProducts(); }
        });

        productListModel = new DefaultListModel<>();
        productList = new JList<>(productListModel);
        productList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(productList);
        scroll.setPreferredSize(new Dimension(236, 300));

        // Quantity spinner
        JLabel lblQty = new JLabel("Quantity:");
        lblQty.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        spnQty.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton btnAddToCart = new JButton("➕ Add to Cart");
        btnAddToCart.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAddToCart.setBackground(new Color(25, 135, 84));
        btnAddToCart.setForeground(Color.WHITE);
        btnAddToCart.setFocusPainted(false);
        btnAddToCart.setBorderPainted(false);
        btnAddToCart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnAddToCart.addActionListener(e -> addSelectedToCart());

        JPanel qtyRow = new JPanel(new BorderLayout(6, 0));
        qtyRow.setOpaque(false);
        qtyRow.add(lblQty, BorderLayout.WEST);
        qtyRow.add(spnQty, BorderLayout.CENTER);

        p.add(lbl,          BorderLayout.NORTH);
        p.add(txtProductSearch, BorderLayout.AFTER_LAST_LINE);

        JPanel inner = new JPanel(new BorderLayout(0, 6));
        inner.setOpaque(false);
        inner.add(txtProductSearch, BorderLayout.NORTH);
        inner.add(scroll,           BorderLayout.CENTER);
        inner.add(qtyRow,           BorderLayout.SOUTH);

        p.add(inner,       BorderLayout.CENTER);
        p.add(btnAddToCart, BorderLayout.SOUTH);
        return p;
    }

    // ── Cart ──────────────────────────────────────────────────────────────────
    private JPanel buildCartPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);

        JLabel lbl = new JLabel("Shopping Cart");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));

        String[] cols = {"#", "Product", "Unit Price", "Qty", "Subtotal", "Remove"};
        cartModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 3; }
        };

        cartTable = new JTable(cartModel);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cartTable.setRowHeight(30);
        cartTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        cartTable.getTableHeader().setBackground(new Color(33, 37, 41));
        cartTable.getTableHeader().setForeground(Color.WHITE);
        cartTable.setGridColor(new Color(230, 230, 235));
        cartTable.setSelectionBackground(new Color(200, 220, 255));

        // Column widths
        int[] widths = {30, 200, 100, 60, 100, 70};
        for (int i = 0; i < widths.length; i++) {
            cartTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Quantity edit listener
        cartModel.addTableModelListener(e -> {
            if (e.getColumn() == 3) recalculateCart();
        });

        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 230)));

        btnClearCart = new JButton("🗑 Clear Cart");
        btnClearCart.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnClearCart.setBackground(new Color(220, 53, 69));
        btnClearCart.setForeground(Color.WHITE);
        btnClearCart.setFocusPainted(false);
        btnClearCart.setBorderPainted(false);
        btnClearCart.addActionListener(e -> clearCart());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(btnClearCart);

        p.add(lbl,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // ── Payment ───────────────────────────────────────────────────────────────
    private JPanel buildPaymentPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 230)),
                new EmptyBorder(16, 16, 16, 16)));
        p.setPreferredSize(new Dimension(220, 0));

        JLabel title = new JLabel("Payment Summary");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblSubtotal = summaryLabel("₹0.00");
        lblTax      = summaryLabel("₹0.00");
        lblTotal    = summaryLabel("₹0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotal.setForeground(new Color(25, 135, 84));

        lblChange = new JLabel("Change: ₹0.00");
        lblChange.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblChange.setForeground(new Color(13, 110, 253));
        lblChange.setAlignmentX(Component.LEFT_ALIGNMENT);

        cmbPayment = new JComboBox<>(new String[]{"Cash", "Card", "Online"});
        cmbPayment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbPayment.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        txtAmountPaid = new JTextField("0.00");
        txtAmountPaid.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtAmountPaid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtAmountPaid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 210)),
                new EmptyBorder(4, 8, 4, 8)));
        txtAmountPaid.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updateChange(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updateChange(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateChange(); }
        });

        btnGenerateBill = new JButton("🧾 Generate Bill");
        btnGenerateBill.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGenerateBill.setBackground(new Color(13, 110, 253));
        btnGenerateBill.setForeground(Color.WHITE);
        btnGenerateBill.setFocusPainted(false);
        btnGenerateBill.setBorderPainted(false);
        btnGenerateBill.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnGenerateBill.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGenerateBill.addActionListener(e -> generateBill());

        p.add(title);
        p.add(Box.createVerticalStrut(14));
        p.add(summaryRow("Subtotal:", lblSubtotal));
        p.add(Box.createVerticalStrut(6));
        p.add(summaryRow("Tax (0%):", lblTax));
        p.add(Box.createVerticalStrut(6));
        p.add(new JSeparator());
        p.add(Box.createVerticalStrut(6));
        p.add(summaryRow("TOTAL:", lblTotal));
        p.add(Box.createVerticalStrut(16));
        p.add(fieldLabel("Payment Method:"));
        p.add(cmbPayment);
        p.add(Box.createVerticalStrut(8));
        p.add(fieldLabel("Amount Paid (₹):"));
        p.add(txtAmountPaid);
        p.add(Box.createVerticalStrut(8));
        p.add(lblChange);
        p.add(Box.createVerticalStrut(16));
        p.add(btnGenerateBill);
        return p;
    }

    // ── Logic ─────────────────────────────────────────────────────────────────
    private void addSelectedToCart() {
        int idx = productList.getSelectedIndex();
        if (idx < 0 || allProducts == null || idx >= allProducts.size()) {
            JOptionPane.showMessageDialog(mainFrame, "Select a product first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Product product = allProducts.get(idx);
        int qty = (int) spnQty.getValue();

        if (product.getQuantity() < qty) {
            JOptionPane.showMessageDialog(mainFrame,
                    "Insufficient stock! Available: " + product.getQuantity(),
                    "Stock Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (cart.containsKey(product.getId())) {
            Object[] existing = cart.get(product.getId());
            int newQty = (int) existing[1] + qty;
            if (product.getQuantity() < newQty) {
                JOptionPane.showMessageDialog(mainFrame, "Not enough stock!", "Stock Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            existing[1] = newQty;
        } else {
            cart.put(product.getId(), new Object[]{product, qty});
        }
        refreshCartTable();
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        int row = 1;
        for (Map.Entry<Integer, Object[]> entry : cart.entrySet()) {
            Product p = (Product) entry.getValue()[0];
            int qty   = (int) entry.getValue()[1];
            BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(qty));
            cartModel.addRow(new Object[]{
                    row++, p.getName(),
                    String.format("₹%.2f", p.getPrice().doubleValue()),
                    qty,
                    String.format("₹%.2f", subtotal.doubleValue()),
                    "❌"
            });
        }
        recalculateCart();
    }

    private void recalculateCart() {
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] entry : cart.values()) {
            Product p = (Product) entry[0];
            int qty   = (int) entry[1];
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(qty)));
        }
        lblSubtotal.setText(String.format("₹%.2f", total.doubleValue()));
        lblTax.setText("₹0.00");
        lblTotal.setText(String.format("₹%.2f", total.doubleValue()));
        updateChange();
    }

    private void updateChange() {
        try {
            BigDecimal paid  = new BigDecimal(txtAmountPaid.getText().trim());
            BigDecimal total = parseAmount(lblTotal.getText());
            BigDecimal change = paid.subtract(total);
            lblChange.setText(String.format("Change: ₹%.2f", change.doubleValue()));
            lblChange.setForeground(change.compareTo(BigDecimal.ZERO) >= 0
                    ? new Color(25, 135, 84) : new Color(220, 53, 69));
        } catch (Exception ignored) {
            lblChange.setText("Change: ₹0.00");
        }
    }

    private void generateBill() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "Cart is empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (currentUser == null) {
            JOptionPane.showMessageDialog(mainFrame, "Not logged in!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        BigDecimal total = parseAmount(lblTotal.getText());
        BigDecimal paid;
        try {
            paid = new BigDecimal(txtAmountPaid.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame, "Enter valid payment amount.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (paid.compareTo(total) < 0) {
            JOptionPane.showMessageDialog(mainFrame, "Insufficient payment amount!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Map<Integer, Integer> items = new HashMap<>();
        for (Map.Entry<Integer, Object[]> entry : cart.entrySet()) {
            items.put(entry.getKey(), (int) entry.getValue()[1]);
        }

        btnGenerateBill.setEnabled(false);
        SwingWorker<Sale, Void> worker = new SwingWorker<>() {
            @Override
            protected Sale doInBackground() throws Exception {
                return salesService.createSale(currentUser.getId(), items, paid);
            }
            @Override
            protected void done() {
                btnGenerateBill.setEnabled(true);
                try {
                    Sale sale = get();
                    BigDecimal change = paid.subtract(total);
                    showBillReceipt(sale, change);
                    clearCart();
                    mainFrame.setStatus("✅ Bill generated: " + sale.getBillNumber());
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(mainFrame, "Error: " + cause.getMessage(),
                            "Bill Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void showBillReceipt(Sale sale, BigDecimal change) {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════╗\n");
        sb.append("║     INVENTORY MANAGEMENT SYSTEM      ║\n");
        sb.append("╠══════════════════════════════════════╣\n");
        sb.append(String.format("  Bill No : %s%n", sale.getBillNumber()));
        sb.append(String.format("  Date    : %s%n", new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(sale.getSaleDate())));
        sb.append(String.format("  Cashier : %s%n", currentUser.getUsername()));
        sb.append("──────────────────────────────────────\n");
        sb.append(String.format("  %-20s %8s%n", "ITEM", "AMOUNT"));
        sb.append("──────────────────────────────────────\n");
        for (Map.Entry<Integer, Object[]> entry : cart.entrySet()) {
            Product p = (Product) entry.getValue()[0];
            int qty   = (int) entry.getValue()[1];
            BigDecimal sub = p.getPrice().multiply(BigDecimal.valueOf(qty));
            sb.append(String.format("  %-20s %8.2f%n", p.getName() + " x" + qty, sub.doubleValue()));
        }
        sb.append("──────────────────────────────────────\n");
        sb.append(String.format("  %-20s %8.2f%n", "TOTAL:", sale.getTotalAmount().doubleValue()));
        sb.append(String.format("  %-20s %8.2f%n", "PAID:", sale.getTotalAmount().add(change).doubleValue()));
        sb.append(String.format("  %-20s %8.2f%n", "CHANGE:", change.doubleValue()));
        sb.append("╚══════════════════════════════════════╝\n");
        sb.append("       Thank you for your purchase!     \n");

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);
        area.setBackground(new Color(250, 250, 250));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(420, 380));

        JOptionPane.showMessageDialog(mainFrame, scroll, "✅ Bill Generated", JOptionPane.PLAIN_MESSAGE);
    }

    private void clearCart() {
        cart.clear();
        cartModel.setRowCount(0);
        lblSubtotal.setText("₹0.00");
        lblTax.setText("₹0.00");
        lblTotal.setText("₹0.00");
        lblChange.setText("Change: ₹0.00");
        txtAmountPaid.setText("0.00");
    }

    private void filterProducts() {
        if (allProducts == null) return;
        String query = txtProductSearch.getText().trim().toLowerCase();
        productListModel.clear();
        for (Product p : allProducts) {
            if (query.isEmpty() || p.getName().toLowerCase().contains(query)) {
                productListModel.addElement(String.format("[%d] %s  (Qty:%d  ₹%.2f)",
                        p.getId(), p.getName(), p.getQuantity(), p.getPrice().doubleValue()));
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private BigDecimal parseAmount(String text) {
        try { return new BigDecimal(text.replace("₹", "").trim()); }
        catch (Exception e) { return BigDecimal.ZERO; }
    }

    private JLabel summaryLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel summaryRow(String labelText, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        row.add(lbl,        BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        return row;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // ── Public API ────────────────────────────────────────────────────────────
    public void setCurrentUser(User user) { this.currentUser = user; }

    public void refreshProducts() {
        SwingWorker<List<Product>, Void> worker = new SwingWorker<>() {
            @Override protected List<Product> doInBackground() { return productService.getAllProducts(); }
            @Override protected void done() {
                try {
                    allProducts = get();
                    filterProducts();
                } catch (Exception ignored) {}
            }
        };
        worker.execute();
    }
}
