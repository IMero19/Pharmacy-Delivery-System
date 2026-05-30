package com.mycompany.pharmacy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerUI extends JFrame {
    private Order currentOrder;
    private List<Medicine> results = new ArrayList<>();
    private Payment paymentInfo;
    private final Customer customer;
    private final OrderController orderController = new OrderController();
    private final InventoryController inventoryController = new InventoryController();

    private final JTextField searchField = new JTextField(18);
    private final JTable medicineTable = new JTable();
    private final DefaultTableModel medicineModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Description", "Qty", "Price", "Rx"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel cartModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Qty", "Price"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);
    private final List<OrderItem> cartItems = new ArrayList<>();
    private final JLabel totalLabel = new JLabel("Total: 0.0");
    private final DefaultTableModel ordersModel = new DefaultTableModel(
            new String[]{"Order ID", "Status", "Pharmacy", "Total"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable ordersTable = new JTable(ordersModel);

    public CustomerUI(Customer customer) {
        this.customer = customer;
        setTitle("Customer Form - " + customer.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 650);
        setLocationRelativeTo(null);
        buildUI();
        loadAllMedicines();
        loadOrders();
        setVisible(true);
    }

    private void buildUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Shop", buildShopPanel());
        tabs.addTab("My Orders", buildOrdersPanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildShopPanel() {
        JPanel root = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search medicine:"));
        top.add(searchField);
        JButton searchButton = new JButton("Search");
        JButton loadAllButton = new JButton("Load All");
        JButton logoutButton = new JButton("Logout");
        top.add(searchButton); top.add(loadAllButton); top.add(logoutButton);
        searchButton.addActionListener(e -> enterSearch(searchField.getText()));
        loadAllButton.addActionListener(e -> loadAllMedicines());
        logoutButton.addActionListener(e -> { new LoginUI(); dispose(); });
        medicineTable.setModel(medicineModel);

        JButton addButton = new JButton("Add To Order");
        JButton removeButton = new JButton("Remove Selected");
        JButton checkoutButton = new JButton("Checkout");
        JPanel middleButtons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        middleButtons.add(addButton); middleButtons.add(removeButton); middleButtons.add(checkoutButton);
        addButton.addActionListener(e -> addSelectedMedicine());
        removeButton.addActionListener(e -> removeSelectedCartItem());
        checkoutButton.addActionListener(e -> checkout());

        JPanel left = new JPanel(new BorderLayout());
        left.add(new JLabel("Medicines"), BorderLayout.NORTH);
        left.add(new JScrollPane(medicineTable), BorderLayout.CENTER);
        JPanel right = new JPanel(new BorderLayout());
        right.add(new JLabel("Current Order"), BorderLayout.NORTH);
        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        right.add(totalLabel, BorderLayout.SOUTH);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.6);
        root.add(top, BorderLayout.NORTH);
        root.add(split, BorderLayout.CENTER);
        root.add(middleButtons, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh Orders");
        JButton resubmitButton = new JButton("Resubmit Prescription");
        refreshButton.addActionListener(e -> loadOrders());
        resubmitButton.addActionListener(e -> resubmitPrescriptionForSelectedOrder());
        top.add(refreshButton); top.add(resubmitButton);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);
        return panel;
    }

    public void confirmOrder() { JOptionPane.showMessageDialog(this, "Confirming order..."); }

    public void checkout() {
        if (cartItems.isEmpty()) { displayError("Please add at least one medicine."); return; }
        currentOrder = new Order();
        for (OrderItem item : cartItems) currentOrder.addItem(item);

        Prescription prescription = null;
        if (currentOrder.requiresPrescription()) {
            prescription = promptForPrescription(null);
            if (prescription == null) return;
        }

        Card card = enterPaymentDetails();
        if (card == null) return;

        confirmOrder();
        String message = orderController.completeOrder(customer, new ArrayList<>(cartItems), card, prescription);
        if (orderController.getSelectedPharmacy() != null && orderController.isDelayedSelection()) {
            notifyDelay();
            int choice = JOptionPane.showConfirmDialog(this, "Selected pharmacy may take longer. Continue?", "Delay Notice", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                orderController.cancelOrder();
                showConfirmation("Order Cancelled");
                return;
            }
        }
        String lower = message.toLowerCase();
        boolean success = lower.contains("order submitted") || lower.contains("waiting") || lower.contains("pending") || lower.contains("confirmed");
        if (success) {
            showConfirmation(message);
            cartItems.clear();
            refreshCart();
            loadAllMedicines();
            loadOrders();
        } else if (lower.contains("unavailable")) {
            notifyUnavailable();
            displayError(message);
        } else {
            displayError(message);
        }
    }

    public void enterSearch(String keyword) {
        if (keyword == null || keyword.isBlank()) { loadAllMedicines(); return; }
        results = inventoryController.search(keyword);
        if (results.isEmpty()) displaySuggestions(inventoryController.getMedicineList()); else displayMedicines(results);
    }

    public void displayMedicines(List<Medicine> list) {
        medicineModel.setRowCount(0); results = list;
        for (Medicine m : list) {
            medicineModel.addRow(new Object[]{m.getMedicineId(), m.getName(), m.getDescription(), m.getQuantity(), m.getPrice(), m.isRequiresPrescription() ? "Yes" : "No"});
        }
    }

    public void displaySuggestions(List<Medicine> list) { JOptionPane.showMessageDialog(this, "No exact results. Showing available medicines."); displayMedicines(list); }
    public void displayError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    public void notifyDelay() { JOptionPane.showMessageDialog(this, "The selected pharmacy may have delivery delay."); }
    public void notifyUnavailable() { JOptionPane.showMessageDialog(this, "Some medicines are currently unavailable."); }
    public void showConfirmation(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
    public void requestPrescriptionUpload() { JOptionPane.showMessageDialog(this, "One or more medicines require a prescription."); }
    public void uploadPrescription(Prescription presc) { JOptionPane.showMessageDialog(this, "Prescription uploaded."); }
    public void showUnclear() { JOptionPane.showMessageDialog(this, "Prescription is invalid or unclear.", "Prescription", JOptionPane.WARNING_MESSAGE); }

    public Card enterPaymentDetails() {
        JTextField numberField = new JTextField();
        JTextField expiryField = new JTextField();
        JTextField cvvField = new JTextField();
        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Card Number:")); panel.add(numberField);
        panel.add(new JLabel("Expiry (MM/YY):")); panel.add(expiryField);
        panel.add(new JLabel("CVV:")); panel.add(cvvField);
        int result = JOptionPane.showConfirmDialog(this, panel, "Payment Details", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return null;
        Card card = new Card(numberField.getText().trim(), expiryField.getText().trim(), cvvField.getText().trim());
        paymentInfo = new Payment(0, calculateCartTotal(), "PENDING", card);
        return card;
    }

    private Prescription promptForPrescription(Prescription existing) {
        requestPrescriptionUpload();
        JTextField detailsField = new JTextField(existing == null ? "" : existing.getDetails());
        JTextField imageField = new JTextField(existing == null ? "" : existing.getImage());
        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.add(new JLabel("Prescription details:")); p.add(detailsField);
        p.add(new JLabel("Image/file name:")); p.add(imageField);
        int result = JOptionPane.showConfirmDialog(this, p, "Upload Prescription", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) { displayError("Prescription is required."); return null; }
        Prescription prescription = new Prescription(existing == null ? 0 : existing.getPrescriptionId(), "PENDING", detailsField.getText().trim(), imageField.getText().trim());
        uploadPrescription(prescription);
        if (prescription.getDetails().isBlank() || prescription.getImage().isBlank()) { showUnclear(); return null; }
        return prescription;
    }

    private void loadAllMedicines() { displayMedicines(inventoryController.getMedicineList()); }

    private void loadOrders() {
        ordersModel.setRowCount(0);
        for (OrderSummary summary : DatabaseManager.getOrdersForCustomer(customer.getPersonId())) {
            ordersModel.addRow(new Object[]{summary.getOrderId(), summary.getStatus(), summary.getPharmacyName(), summary.getTotal()});
        }
    }

    private void resubmitPrescriptionForSelectedOrder() {
        int row = ordersTable.getSelectedRow();
        if (row == -1) { displayError("Please select an order."); return; }
        int orderId = (int) ordersModel.getValueAt(row, 0);
        String status = String.valueOf(ordersModel.getValueAt(row, 1));
        if (!"RESUBMISSION_REQUESTED".equalsIgnoreCase(status)) {
            displayError("Only orders marked for prescription resubmission can be updated.");
            return;
        }
        Prescription existing = DatabaseManager.getPrescriptionByOrderId(orderId);
        Prescription updated = promptForPrescription(existing);
        if (updated == null) return;
        if (DatabaseManager.resubmitPrescription(orderId, updated.getDetails(), updated.getImage())) {
            showConfirmation("Prescription resubmitted successfully.");
            loadOrders();
        } else {
            displayError("Could not resubmit prescription.");
        }
    }

    private void addSelectedMedicine() {
        int row = medicineTable.getSelectedRow();
        if (row == -1) { displayError("Please select a medicine."); return; }
        Medicine selected = results.get(row);
        String qtyText = JOptionPane.showInputDialog(this, "Enter quantity:", "1");
        if (qtyText == null) return;
        try {
            int qty = Integer.parseInt(qtyText);
            if (qty <= 0 || qty > selected.getQuantity()) { displayError("Invalid quantity."); return; }
            cartItems.add(new OrderItem(selected, qty));
            refreshCart();
        } catch (NumberFormatException e) {
            displayError("Quantity must be a number.");
        }
    }

    private void removeSelectedCartItem() {
        int row = cartTable.getSelectedRow();
        if (row == -1) { displayError("Please select an item in order."); return; }
        cartItems.remove(row);
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (OrderItem item : cartItems) {
            cartModel.addRow(new Object[]{item.getMedicine().getMedicineId(), item.getMedicine().getName(), item.getQuantity(), item.getTotalPrice()});
        }
        totalLabel.setText("Total: " + calculateCartTotal());
    }

    private double calculateCartTotal() {
        double total = 0;
        for (OrderItem item : cartItems) total += item.getTotalPrice();
        return total;
    }
}
