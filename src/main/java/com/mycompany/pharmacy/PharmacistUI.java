package com.mycompany.pharmacy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PharmacistUI extends JFrame {
    private String selectedOperation;
    private List<Medicine> medicineList;
    private Prescription selectedPrescription;
    private final Pharmacist pharmacist;
    private final InventoryController inventoryController = new InventoryController();
    private final PrescriptionController prescriptionController = new PrescriptionController();

    private final DefaultTableModel medicineModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Description", "Qty", "Price", "Rx"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable medicineTable = new JTable(medicineModel);

    private final DefaultTableModel prescriptionModel = new DefaultTableModel(
            new String[]{"ID", "Status", "Details", "Image"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable prescriptionTable = new JTable(prescriptionModel);

    private final DefaultTableModel ordersModel = new DefaultTableModel(
            new String[]{"Order ID", "Customer", "Status", "Pharmacy", "Total", "Rx Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable ordersTable = new JTable(ordersModel);

    public PharmacistUI(Pharmacist pharmacist) {
        this.pharmacist = pharmacist;
        setTitle("Pharmacist Form - " + pharmacist.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 650);
        setLocationRelativeTo(null);
        login();
        buildUI();
        showHome();
        retrieveMedicines();
        loadPrescriptions();
        loadOrders();
        setVisible(true);
    }

    public void login() { JOptionPane.showMessageDialog(this, "Pharmacist login successful."); }
    public void showHome() { setTitle("Pharmacist Dashboard - " + pharmacist.getName()); }

    public List<Medicine> retrieveMedicines() {
        medicineList = inventoryController.retrieveMedicines();
        displayMedicines(medicineList);
        return medicineList;
    }

    public void displayMedicines(List<Medicine> list) {
        medicineModel.setRowCount(0);
        for (Medicine m : list) {
            medicineModel.addRow(new Object[]{
                    m.getMedicineId(), m.getName(), m.getDescription(), m.getQuantity(), m.getPrice(),
                    m.isRequiresPrescription() ? "Yes" : "No"
            });
        }
    }

    public void selectOperation(String type) { selectedOperation = type; }
    public void addMedicine(Medicine data) { boolean ok = inventoryController.addMedicine(data); if (ok) showConfirmation("Medicine added successfully."); else showError("Could not add medicine."); retrieveMedicines(); }
    public void updateMedicine(Medicine data) { boolean ok = inventoryController.updateMedicine(data); if (ok) showConfirmation("Medicine updated successfully."); else showError("Could not update medicine."); retrieveMedicines(); }
    public void deleteMedicine(int id) { boolean ok = inventoryController.deleteMedicine(id); if (ok) showConfirmation("Medicine deleted successfully."); else showWarning("Could not delete medicine."); retrieveMedicines(); }
    public void displayDetails(String details) { JOptionPane.showMessageDialog(this, details); }
    public void showApproved() { JOptionPane.showMessageDialog(this, "Prescription approved. Order moved to pending orders."); }
    public void showRejected() { JOptionPane.showMessageDialog(this, "Prescription rejected."); }
    public void showUnclear() { JOptionPane.showMessageDialog(this, "Prescription marked for resubmission."); }
    public void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    public void showConfirmation(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
    public void showWarning(String msg) { JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE); }

    private void buildUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Medicines", buildInventoryPanel());
        tabs.addTab("Review Prescriptions", buildPrescriptionPanel());
        tabs.addTab("Manage Orders", buildOrdersPanel());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> { new LoginUI(); dispose(); });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(logoutButton);

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh");
        buttons.add(addButton); buttons.add(updateButton); buttons.add(deleteButton); buttons.add(refreshButton);
        addButton.addActionListener(e -> openMedicineForm(null));
        updateButton.addActionListener(e -> editSelectedMedicine());
        deleteButton.addActionListener(e -> deleteSelectedMedicine());
        refreshButton.addActionListener(e -> retrieveMedicines());
        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(medicineTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildPrescriptionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        JButton approveButton = new JButton("Approve Rx");
        JButton rejectButton = new JButton("Reject Rx");
        JButton unclearButton = new JButton("Request Resubmission");
        buttons.add(refreshButton); buttons.add(approveButton); buttons.add(rejectButton); buttons.add(unclearButton);
        refreshButton.addActionListener(e -> loadPrescriptions());
        approveButton.addActionListener(e -> approveSelectedPrescription());
        rejectButton.addActionListener(e -> rejectSelectedPrescription());
        unclearButton.addActionListener(e -> resubmitSelectedPrescription());
        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(prescriptionTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh Orders");
        JButton acceptButton = new JButton("Accept Order");
        JButton rejectButton = new JButton("Reject Order");
        buttons.add(refreshButton); buttons.add(acceptButton); buttons.add(rejectButton);
        refreshButton.addActionListener(e -> loadOrders());
        acceptButton.addActionListener(e -> acceptSelectedOrder());
        rejectButton.addActionListener(e -> rejectSelectedOrder());
        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);
        return panel;
    }

    private void openMedicineForm(Medicine existing) {
        JTextField nameField = new JTextField(existing == null ? "" : existing.getName());
        JTextField descField = new JTextField(existing == null ? "" : existing.getDescription());
        JTextField qtyField = new JTextField(existing == null ? "0" : String.valueOf(existing.getQuantity()));
        JTextField priceField = new JTextField(existing == null ? "0" : String.valueOf(existing.getPrice()));
        JCheckBox rxCheck = new JCheckBox("Requires prescription", existing != null && existing.isRequiresPrescription());
        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("Description:")); form.add(descField);
        form.add(new JLabel("Quantity:")); form.add(qtyField);
        form.add(new JLabel("Price:")); form.add(priceField);
        form.add(new JLabel("")); form.add(rxCheck);
        int result = JOptionPane.showConfirmDialog(this, form, existing == null ? "Add Medicine" : "Update Medicine", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            int qty = Integer.parseInt(qtyField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            Medicine data = new Medicine(existing == null ? 0 : existing.getMedicineId(), nameField.getText().trim(), descField.getText().trim(), qty, price, rxCheck.isSelected());
            if (existing == null) addMedicine(data); else updateMedicine(data);
        } catch (NumberFormatException ex) {
            showError("Quantity and price must be numeric.");
        }
    }

    private void editSelectedMedicine() {
        int row = medicineTable.getSelectedRow();
        if (row == -1) { showWarning("Please select a medicine."); return; }
        Medicine existing = medicineList.get(row);
        openMedicineForm(existing);
    }

    private void deleteSelectedMedicine() {
        int row = medicineTable.getSelectedRow();
        if (row == -1) { showWarning("Please select a medicine."); return; }
        int id = (int) medicineModel.getValueAt(row, 0);
        deleteMedicine(id);
    }

    private void loadPrescriptions() {
        List<Prescription> list = prescriptionController.requestPendingPrescriptions();
        prescriptionModel.setRowCount(0);
        for (Prescription p : list) {
            prescriptionModel.addRow(new Object[]{p.getPrescriptionId(), p.getStatus(), p.getDetails(), p.getImage()});
        }
    }

    private void loadOrders() {
        ordersModel.setRowCount(0);
        for (PharmacistOrderSummary o : DatabaseManager.getAllOrdersForPharmacist()) {
            ordersModel.addRow(new Object[]{o.getOrderId(), o.getCustomerName(), o.getStatus(), o.getPharmacyName(), o.getTotal(), o.getPrescriptionStatus()});
        }
    }

    private Prescription getSelectedPrescriptionFromTable() {
        int row = prescriptionTable.getSelectedRow();
        if (row == -1) { showWarning("Please select a prescription."); return null; }
        int id = (int) prescriptionModel.getValueAt(row, 0);
        selectedPrescription = prescriptionController.openPrescription(id);
        return selectedPrescription;
    }

    private void approveSelectedPrescription() {
        Prescription p = getSelectedPrescriptionFromTable();
        if (p != null && prescriptionController.approvePrescription(p)) { showApproved(); loadPrescriptions(); loadOrders(); }
        else { showError("Could not approve prescription."); }
    }

    private void rejectSelectedPrescription() {
        Prescription p = getSelectedPrescriptionFromTable();
        if (p != null && prescriptionController.rejectPrescription(p)) { showRejected(); loadPrescriptions(); loadOrders(); }
        else { showError("Could not reject prescription."); }
    }

    private void resubmitSelectedPrescription() {
        Prescription p = getSelectedPrescriptionFromTable();
        if (p != null && prescriptionController.requestResubmission(p)) { showUnclear(); loadPrescriptions(); loadOrders(); }
        else { showError("Could not request resubmission."); }
    }

    private void acceptSelectedOrder() {
        int row = ordersTable.getSelectedRow();
        if (row == -1) { showWarning("Please select an order."); return; }
        int orderId = (int) ordersModel.getValueAt(row, 0);
        String status = String.valueOf(ordersModel.getValueAt(row, 2));
        if (!"PENDING_PHARMACIST".equalsIgnoreCase(status)) {
            showWarning("Only pending orders can be accepted.");
            return;
        }
        if (DatabaseManager.pharmacistAcceptOrder(orderId)) {
            showConfirmation("Order accepted and confirmed.");
            loadOrders();
            retrieveMedicines();
        } else {
            showError("Could not accept order. The order may be out of stock now.");
            loadOrders();
        }
    }

    private void rejectSelectedOrder() {
        int row = ordersTable.getSelectedRow();
        if (row == -1) { showWarning("Please select an order."); return; }
        int orderId = (int) ordersModel.getValueAt(row, 0);
        String status = String.valueOf(ordersModel.getValueAt(row, 2));
        if (!"PENDING_PHARMACIST".equalsIgnoreCase(status)) {
            showWarning("Only pending orders can be rejected.");
            return;
        }
        if (DatabaseManager.pharmacistRejectOrder(orderId)) {
            showConfirmation("Order rejected.");
            loadOrders();
        } else {
            showError("Could not reject order.");
        }
    }
}
