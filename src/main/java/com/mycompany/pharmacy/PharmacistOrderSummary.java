package com.mycompany.pharmacy;

public class PharmacistOrderSummary {
    private final int orderId;
    private final int customerId;
    private final String customerName;
    private final String status;
    private final String pharmacyName;
    private final double total;
    private final String prescriptionStatus;

    public PharmacistOrderSummary(int orderId, int customerId, String customerName, String status,
                                  String pharmacyName, double total, String prescriptionStatus) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.status = status;
        this.pharmacyName = pharmacyName;
        this.total = total;
        this.prescriptionStatus = prescriptionStatus;
    }

    public int getOrderId() { return orderId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getStatus() { return status; }
    public String getPharmacyName() { return pharmacyName; }
    public double getTotal() { return total; }
    public String getPrescriptionStatus() { return prescriptionStatus; }
}
