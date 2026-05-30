package com.mycompany.pharmacy;

public class OrderSummary {
    private final int orderId;
    private final String status;
    private final String pharmacyName;
    private final double total;

    public OrderSummary(int orderId, String status, String pharmacyName, double total) {
        this.orderId = orderId;
        this.status = status;
        this.pharmacyName = pharmacyName;
        this.total = total;
    }

    public int getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public String getPharmacyName() { return pharmacyName; }
    public double getTotal() { return total; }
}
