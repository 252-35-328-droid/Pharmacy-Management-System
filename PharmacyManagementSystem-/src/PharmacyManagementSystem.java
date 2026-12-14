import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PharmacyManagementSystem extends JFrame {

    private List<Medicine> medicineList;
    private DefaultTableModel inventoryModel;
    private JTable inventoryTable;

    // Inventory Form Fields
    private JTextField txtId, txtName, txtPrice, txtQty, txtExpiry, txtSearch;
    private JComboBox<String> cmbCategory;

    // Billing / POS Fields
    private JComboBox<String> cmbSelectMed;
    private JTextField txtCustomerName, txtSellQty;
    private DefaultTableModel cartModel;
    private JLabel lblGrandTotal, lblStatsTotalMed, lblStatsLowStock, lblStatsExpiring;
    private JTextArea txtSalesLogArea;
    private double grandTotal = 0.0;

    public PharmacyManagementSystem() {
        medicineList = FileHandler.loadMedicines();

        setTitle("Pharmacy Management System (Text-File Storage)");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Container
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(new Color(240, 244, 248));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(root);

        // Top Header + Dashboard Summary
        root.add(createHeaderPanel(), BorderLayout.NORTH);

        // Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.addTab("  Inventory Management  ", createInventoryPanel());
        tabbedPane.addTab("  Billing & POS  ", createBillingPanel());
        tabbedPane.addTab("  Sales History (sales.txt)  ", createSalesHistoryPanel());

        root.add(tabbedPane, BorderLayout.CENTER);

        refreshInventoryTable("");
        refreshMedicineDropdown();
        updateDashboardStats();
        refreshSalesHistory();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(15, 10));
        header.setBackground(new Color(20, 65, 95));
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("PHARMACY MANAGEMENT SYSTEM");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Data Storage: data/medicines.txt & data/sales.txt");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(180, 220, 240));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(subtitle);

        // Stats Cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        statsPanel.setOpaque(false);

        lblStatsTotalMed = createStatLabel("Total Medicines: 0", new Color(46, 134, 193));
        lblStatsLowStock = createStatLabel("Low Stock (<15): 0", new Color(214, 137, 16));
        lblStatsExpiring = createStatLabel("Expiring Soon: 0", new Color(192, 57, 43));

        statsPanel.add(lblStatsTotalMed);
        statsPanel.add(lblStatsLowStock);
        statsPanel.add(lblStatsExpiring);

        header.add(titleBox, BorderLayout.WEST);
        header.add(statsPanel, BorderLayout.EAST);
        return header;
    }

    private JLabel createStatLabel(String text, Color bg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(Color.WHITE);
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setBorder(new EmptyBorder(8, 14, 8, 14));
        return lbl;
    }

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Left Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(248, 250, 252));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 220)),
                "Medicine Details",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14)
        ));
        formPanel.setPreferredSize(new Dimension(350, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField();
        txtName = new JTextField();
        cmbCategory = new JComboBox<>(new String[]{"Tablet", "Capsule", "Syrup", "Injection", "Ointment", "Drops"});
        txtPrice = new JTextField();
        txtQty = new JTextField();
        txtExpiry = new JTextField("2027-12-31");

        addFormRow(formPanel, gbc, 0, "Medicine ID:", txtId);
        addFormRow(formPanel, gbc, 1, "Medicine Name:", txtName);
        addFormRow(formPanel, gbc, 2, "Category:", cmbCategory);
        addFormRow(formPanel, gbc, 3, "Unit Price (BDT):", txtPrice);
        addFormRow(formPanel, gbc, 4, "Stock Quantity:", txtQty);
        addFormRow(formPanel, gbc, 5, "Expiry (YYYY-MM-DD):", txtExpiry);

        // Buttons Panel
        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        btnGrid.setOpaque(false);

        JButton btnAdd = createButton("Add Medicine", new Color(33, 150, 83));
        JButton btnUpdate = createButton("Update", new Color(25, 118, 210));
        JButton btnDelete = createButton("Delete", new Color(211, 47, 47));
        JButton btnClear = createButton("Clear Form", new Color(84, 110, 122));

        btnGrid.add(btnAdd);
        btnGrid.add(btnUpdate);
        btnGrid.add(btnDelete);
        btnGrid.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 8, 8, 8);
        formPanel.add(btnGrid, gbc);

        // Right Table + Search Panel
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setOpaque(false);

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Search (ID / Name / Category): "), BorderLayout.WEST);
        txtSearch = new JTextField();
        searchBar.add(txtSearch, BorderLayout.CENTER);

        String[] cols = {"ID", "Name", "Category", "Price", "Stock", "Expiry Date", "Status"};
        inventoryModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        inventoryTable = new JTable(inventoryModel);
        inventoryTable.setRowHeight(28);
        inventoryTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inventoryTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Highlight status column
        inventoryTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value.toString();
                if (!isSelected) {
                    if (status.contains("EXPIRED") || status.contains("OUT")) {
                        c.setForeground(new Color(192, 57, 43));
                    } else if (status.contains("LOW") || status.contains("SOON")) {
                        c.setForeground(new Color(211, 84, 0));
                    } else {
                        c.setForeground(new Color(39, 174, 96));
                    }
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });

        rightPanel.add(searchBar, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);

        panel.add(formPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.CENTER);

        // Events
        btnAdd.addActionListener(e -> addMedicine());
        btnUpdate.addActionListener(e -> updateMedicine());
        btnDelete.addActionListener(e -> deleteMedicine());
        btnClear.addActionListener(e -> clearForm());

        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshInventoryTable(txtSearch.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshInventoryTable(txtSearch.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshInventoryTable(txtSearch.getText()); }
        });

        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            int row = inventoryTable.getSelectedRow();
            if (row >= 0) {
                txtId.setText(inventoryModel.getValueAt(row, 0).toString());
                txtName.setText(inventoryModel.getValueAt(row, 1).toString());
                cmbCategory.setSelectedItem(inventoryModel.getValueAt(row, 2).toString());
                txtPrice.setText(inventoryModel.getValueAt(row, 3).toString());
                txtQty.setText(inventoryModel.getValueAt(row, 4).toString());
                txtExpiry.setText(inventoryModel.getValueAt(row, 5).toString());
            }
        });

        return panel;
    }

    private JPanel createBillingPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top Controls
        JPanel topForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        topForm.setBackground(new Color(248, 250, 252));
        topForm.setBorder(BorderFactory.createTitledBorder("Create Customer Invoice"));

        txtCustomerName = new JTextField("Walk-in Customer", 14);
        cmbSelectMed = new JComboBox<>();
        cmbSelectMed.setPreferredSize(new Dimension(260, 30));
        txtSellQty = new JTextField("1", 5);
        JButton btnAddToCart = createButton("Add to Bill", new Color(25, 118, 210));

        topForm.add(new JLabel("Customer:"));
        topForm.add(txtCustomerName);
        topForm.add(new JLabel("Medicine:"));
        topForm.add(cmbSelectMed);
        topForm.add(new JLabel("Qty:"));
        topForm.add(txtSellQty);
        topForm.add(btnAddToCart);

        // Cart Table
        String[] cartCols = {"Med ID", "Medicine Name", "Unit Price", "Qty", "Subtotal"};
        cartModel = new DefaultTableModel(cartCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable cartTable = new JTable(cartModel);
        cartTable.setRowHeight(28);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Bottom Checkout Bar
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(new Color(235, 242, 247));
        bottomBar.setBorder(new EmptyBorder(12, 15, 12, 15));

        lblGrandTotal = new JLabel("Grand Total: 0.00 BDT");
        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblGrandTotal.setForeground(new Color(20, 65, 95));

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBtns.setOpaque(false);
        JButton btnClearCart = createButton("Clear Bill", new Color(84, 110, 122));
        JButton btnCheckout = createButton("Complete Sale & Save to Text File", new Color(33, 150, 83));

        actionBtns.add(btnClearCart);
        actionBtns.add(btnCheckout);

        bottomBar.add(lblGrandTotal, BorderLayout.WEST);
        bottomBar.add(actionBtns, BorderLayout.EAST);

        panel.add(topForm, BorderLayout.NORTH);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);

        btnAddToCart.addActionListener(e -> addItemToCart());
        btnClearCart.addActionListener(e -> {
            cartModel.setRowCount(0);
            grandTotal = 0;
            lblGrandTotal.setText("Grand Total: 0.00 BDT");
        });
        btnCheckout.addActionListener(e -> completeSale());

        return panel;
    }

    private JPanel createSalesHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel info = new JLabel("All completed invoices stored in data/sales.txt:");
        info.setFont(new Font("Segoe UI", Font.BOLD, 14));

        txtSalesLogArea = new JTextArea();
        txtSalesLogArea.setEditable(false);
        txtSalesLogArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtSalesLogArea.setBackground(new Color(30, 34, 42));
        txtSalesLogArea.setForeground(new Color(220, 230, 240));
        txtSalesLogArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnReload = createButton("Refresh from sales.txt", new Color(25, 118, 210));
        btnReload.addActionListener(e -> refreshSalesHistory());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(info, BorderLayout.WEST);
        top.add(btnReload, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtSalesLogArea), BorderLayout.CENTER);
        return panel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1),
                new EmptyBorder(8, 14, 8, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color hoverColor = bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    private void addMedicine() {
        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String cat = cmbCategory.getSelectedItem().toString();
            double price = Double.parseDouble(txtPrice.getText().trim());
            int qty = Integer.parseInt(txtQty.getText().trim());
            String exp = txtExpiry.getText().trim();

            if (id.isEmpty() || name.isEmpty() || exp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LocalDate.parse(exp);

            for (Medicine m : medicineList) {
                if (m.getId().equalsIgnoreCase(id)) {
                    JOptionPane.showMessageDialog(this, "Medicine ID already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            medicineList.add(new Medicine(id, name, cat, price, qty, exp));
            saveAndRefreshAll();
            clearForm();
            JOptionPane.showMessageDialog(this, "Medicine saved to medicines.txt!");
        } catch (DateTimeParseException dtpe) {
            JOptionPane.showMessageDialog(this, "Expiry Date must be in YYYY-MM-DD format!", "Invalid Date", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Price and Quantity must be valid numbers!", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateMedicine() {
        String id = txtId.getText().trim();
        for (Medicine m : medicineList) {
            if (m.getId().equalsIgnoreCase(id)) {
                try {
                    m.setName(txtName.getText().trim());
                    m.setCategory(cmbCategory.getSelectedItem().toString());
                    m.setPrice(Double.parseDouble(txtPrice.getText().trim()));
                    m.setQuantity(Integer.parseInt(txtQty.getText().trim()));
                    LocalDate.parse(txtExpiry.getText().trim());
                    m.setExpiryDate(txtExpiry.getText().trim());

                    saveAndRefreshAll();
                    JOptionPane.showMessageDialog(this, "Medicine updated in medicines.txt!");
                    return;
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Check input values & date format (YYYY-MM-DD).", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
        }
        JOptionPane.showMessageDialog(this, "Select a valid Medicine ID to update.", "Not Found", JOptionPane.WARNING_MESSAGE);
    }

    private void deleteMedicine() {
        String id = txtId.getText().trim();
        boolean removed = medicineList.removeIf(m -> m.getId().equalsIgnoreCase(id));
        if (removed) {
            saveAndRefreshAll();
            clearForm();
            JOptionPane.showMessageDialog(this, "Medicine deleted from medicines.txt!");
        } else {
            JOptionPane.showMessageDialog(this, "Select a medicine row first.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtPrice.setText("");
        txtQty.setText("");
        txtExpiry.setText("2027-12-31");
        inventoryTable.clearSelection();
    }

    private void addItemToCart() {
        if (cmbSelectMed.getSelectedItem() == null) return;
        String selected = cmbSelectMed.getSelectedItem().toString();
        String medId = selected.split(" - ")[0];

        Medicine target = null;
        for (Medicine m : medicineList) {
            if (m.getId().equals(medId)) {
                target = m;
                break;
            }
        }
        if (target == null) return;

        try {
            int reqQty = Integer.parseInt(txtSellQty.getText().trim());
            if (reqQty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than 0.");
                return;
            }
            if (reqQty > target.getQuantity()) {
                JOptionPane.showMessageDialog(this, "Insufficient stock! Available: " + target.getQuantity(), "Stock Alert", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double sub = target.getPrice() * reqQty;
            cartModel.addRow(new Object[]{target.getId(), target.getName(), target.getPrice(), reqQty, String.format("%.2f", sub)});
            grandTotal += sub;
            lblGrandTotal.setText(String.format("Grand Total: %.2f BDT", grandTotal));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid integer quantity.");
        }
    }

    private void completeSale() {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Bill is empty!");
            return;
        }

        String customer = txtCustomerName.getText().trim().isEmpty() ? "Walk-in" : txtCustomerName.getText().trim();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        StringBuilder itemsSummary = new StringBuilder();

        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String id = cartModel.getValueAt(i, 0).toString();
            String name = cartModel.getValueAt(i, 1).toString();
            int soldQty = Integer.parseInt(cartModel.getValueAt(i, 3).toString());

            for (Medicine m : medicineList) {
                if (m.getId().equals(id)) {
                    m.setQuantity(Math.max(0, m.getQuantity() - soldQty));
                    break;
                }
            }
            if (i > 0) itemsSummary.append(", ");
            itemsSummary.append(name).append(" (x").append(soldQty).append(")");
        }

        String invoiceLine = String.format("[%s] Customer: %s | Items: %s | Total: %.2f BDT",
                timestamp, customer, itemsSummary, grandTotal);

        FileHandler.appendSaleRecord(invoiceLine);
        saveAndRefreshAll();
        refreshSalesHistory();

        cartModel.setRowCount(0);
        grandTotal = 0;
        lblGrandTotal.setText("Grand Total: 0.00 BDT");

        JOptionPane.showMessageDialog(this, "Sale completed! Stock updated & invoice saved to sales.txt.");
    }

    private void saveAndRefreshAll() {
        FileHandler.saveMedicines(medicineList);
        refreshInventoryTable(txtSearch.getText());
        refreshMedicineDropdown();
        updateDashboardStats();
    }

    private void refreshInventoryTable(String query) {
        inventoryModel.setRowCount(0);
        String q = query.toLowerCase().trim();
        LocalDate today = LocalDate.now();

        for (Medicine m : medicineList) {
            if (q.isEmpty() || m.getId().toLowerCase().contains(q)
                    || m.getName().toLowerCase().contains(q)
                    || m.getCategory().toLowerCase().contains(q)) {

                String status = "IN STOCK";
                try {
                    LocalDate exp = LocalDate.parse(m.getExpiryDate());
                    if (exp.isBefore(today)) {
                        status = "EXPIRED";
                    } else if (!exp.isAfter(today.plusDays(30))) {
                        status = "EXPIRING SOON";
                    } else if (m.getQuantity() == 0) {
                        status = "OUT OF STOCK";
                    } else if (m.getQuantity() < 15) {
                        status = "LOW STOCK";
                    }
                } catch (Exception ignored) {}

                inventoryModel.addRow(new Object[]{
                        m.getId(), m.getName(), m.getCategory(),
                        String.format("%.2f", m.getPrice()), m.getQuantity(),
                        m.getExpiryDate(), status
                });
            }
        }
    }

    private void refreshMedicineDropdown() {
        cmbSelectMed.removeAllItems();
        for (Medicine m : medicineList) {
            if (m.getQuantity() > 0) {
                cmbSelectMed.addItem(m.getId() + " - " + m.getName() + " (Stock: " + m.getQuantity() + ")");
            }
        }
    }

    private void updateDashboardStats() {
        int total = medicineList.size();
        int lowStock = 0;
        int expiring = 0;
        LocalDate today = LocalDate.now();

        for (Medicine m : medicineList) {
            if (m.getQuantity() < 15) lowStock++;
            try {
                LocalDate exp = LocalDate.parse(m.getExpiryDate());
                if (!exp.isAfter(today.plusDays(30))) expiring++;
            } catch (Exception ignored) {}
        }

        lblStatsTotalMed.setText("Total Medicines: " + total);
        lblStatsLowStock.setText("Low Stock (<15): " + lowStock);
        lblStatsExpiring.setText("Expiring Soon: " + expiring);
    }

    private void refreshSalesHistory() {
        List<String> logs = FileHandler.loadSalesHistory();
        if (logs.isEmpty()) {
            txtSalesLogArea.setText("No sales recorded yet.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String line : logs) {
                sb.append(line).append("\n");
            }
            txtSalesLogArea.setText(sb.toString());
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new PharmacyManagementSystem().setVisible(true);
        });
    }
}
