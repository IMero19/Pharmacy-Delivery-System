
package com.mycompany.pharmacy;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private int orderId;
    private String status;
    private List<OrderItem> orderItems;
    private Pharmacy assignedPharmacy;

    public Order() {
        this(0, "NEW", new ArrayList<>(), null);
    }

    public Order(int orderId, String status, List<OrderItem> orderItems, Pharmacy assignedPharmacy) {
        this.orderId = orderId;
        this.status = status;
        this.orderItems = orderItems;
        this.assignedPharmacy = assignedPharmacy;
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public String getStatus() { return status; }
    public List<OrderItem> getOrderItems() { return orderItems; }
    public Pharmacy getAssignedPharmacy() { return assignedPharmacy; }

    public void createOrder() { status = "PENDING"; }
    public void confirm() { status = "CONFIRMED"; }
    public void cancel() { status = "CANCELLED"; }
    public void updateStatus(String status) { this.status = status; }
    public void assignPharmacy(Pharmacy p) { this.assignedPharmacy = p; }
    public void addItem(OrderItem item) { orderItems.add(item); }

    public double calculateTotal() {
        return orderItems.stream().mapToDouble(OrderItem::getTotalPrice).sum();
    }

    public boolean requiresPrescription() {
        return orderItems.stream().anyMatch(i -> i.getMedicine().isRequiresPrescription());
    }
}
