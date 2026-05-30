package com.mycompany.pharmacy;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrderController {
    private List<Pharmacy> pharmacies = new ArrayList<>();
    private List<Pharmacy> candidateList = new ArrayList<>();
    private Pharmacy selectedPharmacy;
    private Order order;
    private Prescription prescription;
    private Payment payment;
    private boolean delayedSelection;

    public void confirmOrder() {}

    public void createOrder() {
        order = new Order();
        order.createOrder();
    }

    public void placeOrder() {
        getPharmacies();
        candidateList = new ArrayList<>(pharmacies);
        excludeUnavailable();
        sortByDistance();
        selectedPharmacy = selectNextPharmacy();
    }

    public List<Pharmacy> getPharmacies() {
        pharmacies = DatabaseManager.getPharmacies();
        return pharmacies;
    }

    public List<Medicine> getInventoryData() {
        if (selectedPharmacy == null) return new ArrayList<>();
        return DatabaseManager.getInventoryData(selectedPharmacy.getPharmacyId());
    }

    public boolean checkAvailability() {
        return selectedPharmacy != null && DatabaseManager.pharmacyHasStock(selectedPharmacy.getPharmacyId(), order.getOrderItems());
    }

    public void excludeUnavailable() {
        candidateList.removeIf(p -> !DatabaseManager.pharmacyHasStock(p.getPharmacyId(), order.getOrderItems()));
    }

    public void calculateDistance() {
        delayedSelection = false;
    }

    public void sortByDistance() {
        calculateDistance();
        candidateList.sort(Comparator.comparingInt(p -> distanceScore(p.getLocation(), CustomerSession.address())));
        if (!candidateList.isEmpty()) delayedSelection = distanceScore(candidateList.get(0).getLocation(), CustomerSession.address()) > 1;
    }

    private int distanceScore(String pharmacyLocation, String customerAddress) {
        if (customerAddress == null || pharmacyLocation == null) return 10;
        String p = pharmacyLocation.toLowerCase();
        String c = customerAddress.toLowerCase();
        if (c.contains(p) || p.contains(c)) return 0;
        if ((c.contains("cairo") && p.contains("nasr")) || (c.contains("nasr") && p.contains("cairo"))) return 1;
        if ((c.contains("cairo") && p.contains("giza")) || (c.contains("giza") && p.contains("cairo"))) return 2;
        return 3;
    }

    public Pharmacy selectNextPharmacy() {
        return candidateList.isEmpty() ? null : candidateList.get(0);
    }

    public boolean sendOrderRequest(Order order) {
        if (selectedPharmacy == null || order == null) return false;
        selectedPharmacy.receiveOrder(order);
        return DatabaseManager.pharmacyHasStock(selectedPharmacy.getPharmacyId(), order.getOrderItems());
    }

    public void removePharmacy() {
        if (selectedPharmacy != null) candidateList.remove(selectedPharmacy);
    }

    public void assignPharmacy() {
        if (order != null && selectedPharmacy != null) order.assignPharmacy(selectedPharmacy);
    }

    public boolean validatePrescription(Prescription presc) {
        this.prescription = presc;
        return presc != null && presc.getDetails() != null && !presc.getDetails().isBlank() && presc.getImage() != null && !presc.getImage().isBlank();
    }

    public boolean processPayment(Card info) {
        if (order == null) return false;
        payment = new Payment(0, order.calculateTotal(), "PENDING", info);
        return payment.processPayment(info);
    }

    public void updateStatus(String status) {
        if (order != null) order.updateStatus(status);
    }

    public void cancelOrder() {
        if (order != null) order.cancel();
    }

    public Order getOrder() { return order; }
    public Pharmacy getSelectedPharmacy() { return selectedPharmacy; }
    public boolean isDelayedSelection() { return delayedSelection; }

    public String completeOrder(Customer customer, List<OrderItem> items, Card card, Prescription uploadedPrescription) {
        createOrder();
        for (OrderItem item : items) order.addItem(item);

        boolean needsPrescription = order.requiresPrescription();
        if (needsPrescription) {
            if (uploadedPrescription == null) return "Prescription is required.";
            if (!validatePrescription(uploadedPrescription)) return "Prescription is invalid or unclear.";
            uploadedPrescription.updateStatus("PENDING");
        }

        if (!processPayment(card)) return "Payment failed. Please check card details.";

        placeOrder();
        while (selectedPharmacy != null) {
            if (sendOrderRequest(order)) {
                assignPharmacy();
                try {
                    String initialStatus = needsPrescription ? "PENDING_PRESCRIPTION" : "PENDING_PHARMACIST";
                    order.updateStatus(initialStatus);
                    int orderId = DatabaseManager.createOrder(customer.getPersonId(), order.getStatus(), order.calculateTotal());
                    order.setOrderId(orderId);
                    for (OrderItem item : items) DatabaseManager.addOrderItem(orderId, item);
                    DatabaseManager.createPayment(orderId, order.calculateTotal(), "COMPLETED", card);
                    DatabaseManager.assignOrderPharmacy(orderId, selectedPharmacy.getPharmacyId());

                    if (needsPrescription) {
                        DatabaseManager.createPrescription(orderId, customer.getPersonId(), "PENDING",
                                uploadedPrescription.getDetails(), uploadedPrescription.getImage());
                        return "Order submitted and waiting prescription approval. Selected pharmacy: " + selectedPharmacy.getName();
                    }

                    return "Order submitted and waiting pharmacist approval. Selected pharmacy: " + selectedPharmacy.getName();
                } catch (SQLException e) {
                    return "Database error while saving order: " + e.getMessage();
                }
            }
            removePharmacy();
            selectedPharmacy = selectNextPharmacy();
        }
        return "No pharmacy can fulfill this order now.";
    }
}
