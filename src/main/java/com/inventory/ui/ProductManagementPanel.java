package com.inventory.ui;

import com.inventory.model.Product;
import com.inventory.model.User;
import com.inventory.model.exceptions.ValidationException;
import com.inventory.service.ProductService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Product Management Panel - Add, Edit, Delete, Search products with JTable.
 */
public class ProductManagementPanel extends JPanel {

    private final MainFrame mainFrame;
    private final ProductService productService;
    private User currentUser;

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField txtSearch;
    private JLabel lblStatus;

    // Form fields
    private JTextField txtName, txtPrice, txtQuantity, txtCategoryId, txtSupplierId;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private int selectedProductId = -1;

    public ProductManagementPanel(MainFrame mainFrame, ProductService productService) {
        this.mainFrame      = mainFrame;
        this.productService = productService;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        add(buildHeader(),    BorderLayout.NORTH);
        add(buildCenter(),    BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.EAST);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    // ── Header ───────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel title = new JLabel("📦  Product Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.putClientProperty("JTextField.placeholderText", "Search products...");
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filterTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filterTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
        });

        JButton btnRefresh = new JButton("⟳ Refresh");
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> refreshData());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(new JLabel("🔍"));
        right.add(txtSearch);
        right.add(btnRefresh);

        p.add(title, BorderLayout.WEST);
        p.add(right,  BorderLayout.EAST);
        return p;
    }

    // ── Table ────────────────────────────────────────────────────────────────
    private JPanel buildCenter() {
        String[] cols = {"ID", "Name", "Category ID", "Supplier ID", "Price (₹)", "Qty", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 0 || c == 2 || c == 3 || c == 5 ? Integer.class : String.class;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(33, 37, 41));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setGridColor(new Color(230, 230, 235));
        table.setSelectionBackground(new Color(200, 220, 255));

        // Column widths
        int[] widths = {50, 200, 90, 90, 100, 60, 80};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateFormFromSelection();
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 230)));

        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ── Form ─────────────────────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 230)),
                new EmptyBorder(16, 16, 16, 16)));
        form.setPreferredSize(new Dimension(260, 0));

        JLabel title = new JLabel("Product Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtName       = formField();
        txtPrice      = formField();
        txtQuantity   = formField();
        txtCategoryId = formField();
        txtSupplierId = formField();

        btnAdd    = actionBtn("➕ Add",    new Color(25, 135, 84));
        btnUpdate = actionBtn("✏ Update", new Color(13, 110, 253));
        btnDelete = actionBtn("🗑 Delete", new Color(220, 53, 69));
        btnClear  = actionBtn("✖ Clear",  new Color(108, 117, 125));

        btnAdd.addActionListener(e    -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e  -> clearForm());

        JPanel btnRow1 = new JPanel(new GridLayout(1, 2, 6, 0));
        btnRow1.setOpaque(false);
        btnRow1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnRow1.add(btnAdd);
        btnRow1.add(btnUpdate);

        JPanel btnRow2 = new JPanel(new GridLayout(1, 2, 6, 0));
        btnRow2.setOpaque(false);
        btnRow2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnRow2.add(btnDelete);
        btnRow2.add(btnClear);

        form.add(title);
        form.add(Box.createVerticalStrut(12));
        form.add(formLabel("Product Name *"));
        form.add(txtName);
        form.add(Box.createVerticalStrut(8));
        form.add(formLabel("Price (₹) *"));
        form.add(txtPrice);
        form.add(Box.createVerticalStrut(8));
        form.add(formLabel("Quantity *"));
        form.add(txtQuantity);
        form.add(Box.createVerticalStrut(8));
        form.add(formLabel("Category ID *"));
        form.add(txtCategoryId);
        form.add(Box.createVerticalStrut(8));
        form.add(formLabel("Supplier ID *"));
        form.add(txtSupplierId);
        form.add(Box.createVerticalStrut(16));
        form.add(btnRow1);
        form.add(Box.createVerticalStrut(6));
        form.add(btnRow2);

        return form;
    }

    private JPanel buildStatusBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setOpaque(false);
        lblStatus = new JLabel("Ready");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatus.setForeground(Color.GRAY);
        p.add(lblStatus);
        return p;
    }

    // ── CRUD operations ──────────────────────────────────────────────────────
    private void addProduct() {
        if (!validateForm()) return;
        try {
            Product p = buildProductFromForm();
            productService.addProduct(p);
            setStatus("✅ Product added: " + p.getName());
            clearForm();
            refreshData();
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateProduct() {
        if (selectedProductId < 0) { showError("Select a product to update."); return; }
        if (!validateForm()) return;
        try {
            Product p = buildProductFromForm();
            p.setId(selectedProductId);
            productService.updateProduct(p);
            setStatus("✅ Product updated.");
            clearForm();
            refreshData();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteProduct() {
        if (selectedProductId < 0) { showError("Select a product to delete."); return; }
        int confirm = JOptionPane.showConfirmDialog(mainFrame,
                "Delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            productService.deleteProduct(selectedProductId);
            setStatus("✅ Product deleted.");
            clearForm();
            refreshData();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private boolean validateForm() {
        if (txtName.getText().trim().isEmpty()) { showError("Name is required."); return false; }
        try { new BigDecimal(txtPrice.getText().trim()); } catch (Exception e) { showError("Invalid price."); return false; }
        try { Integer.parseInt(txtQuantity.getText().trim()); } catch (Exception e) { showError("Invalid quantity."); return false; }
        try { Integer.parseInt(txtCategoryId.getText().trim()); } catch (Exception e) { showError("Invalid category ID."); return false; }
        try { Integer.parseInt(txtSupplierId.getText().trim()); } catch (Exception e) { showError("Invalid supplier ID."); return false; }
        return true;
    }

    private Product buildProductFromForm() {
        Product p = new Product();
        p.setName(txtName.getText().trim());
        p.setPrice(new BigDecimal(txtPrice.getText().trim()));
        p.setQuantity(Integer.parseInt(txtQuantity.getText().trim()));
        p.setCategoryId(Integer.parseInt(txtCategoryId.getText().trim()));
        p.setSupplierId(Integer.parseInt(txtSupplierId.getText().trim()));
        return p;
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int modelRow = table.convertRowIndexToModel(row);
        selectedProductId = (int) tableModel.getValueAt(modelRow, 0);
        txtName.setText((String) tableModel.getValueAt(modelRow, 1));
        txtCategoryId.setText(String.valueOf(tableModel.getValueAt(modelRow, 2)));
        txtSupplierId.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
        String priceStr = ((String) tableModel.getValueAt(modelRow, 4)).replace("₹", "").trim();
        txtPrice.setText(priceStr);
        txtQuantity.setText(String.valueOf(tableModel.getValueAt(modelRow, 5)));
    }

    private void clearForm() {
        selectedProductId = -1;
        txtName.setText(""); txtPrice.setText(""); txtQuantity.setText("");
        txtCategoryId.setText(""); txtSupplierId.setText("");
        table.clearSelection();
    }

    private void filterTable() {
        String text = txtSearch.getText().trim();
        if (text.isEmpty()) { sorter.setRowFilter(null); }
        else { sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text)); }
    }

    private JTextField formField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 210)),
                new EmptyBorder(4, 8, 4, 8)));
        return f;
    }

    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(Color.DARK_GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JButton actionBtn(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        return b;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(mainFrame, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void setStatus(String msg) { lblStatus.setText(msg); }

    // ── Public API ───────────────────────────────────────────────────────────
    public void setCurrentUser(User user) { this.currentUser = user; }

    public void refreshData() {
        SwingWorker<List<Product>, Void> worker = new SwingWorker<>() {
            @Override protected List<Product> doInBackground() { return productService.getAllProducts(); }
            @Override protected void done() {
                try {
                    List<Product> products = get();
                    tableModel.setRowCount(0);
                    for (Product p : products) {
                        String status = p.getQuantity() == 0 ? "Out of Stock"
                                : p.getQuantity() <= 10 ? "Low Stock" : "In Stock";
                        tableModel.addRow(new Object[]{
                                p.getId(), p.getName(), p.getCategoryId(), p.getSupplierId(),
                                String.format("₹%.2f", p.getPrice().doubleValue()),
                                p.getQuantity(), status
                        });
                    }
                    setStatus("Loaded " + products.size() + " products.");
                } catch (Exception ex) {
                    setStatus("Error loading products.");
                }
            }
        };
        worker.execute();
    }
}
