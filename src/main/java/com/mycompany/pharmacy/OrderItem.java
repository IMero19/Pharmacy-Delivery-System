
package com.mycompany.pharmacy;

public class OrderItem {
    private final Medicine medicine;
    private int quantity;

    public OrderItem(Medicine medicine, int quantity) {
        this.medicine = medicine;
        this.quantity = quantity;
    }

    public Medicine getMedicine() { return medicine; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getTotalPrice() { return medicine.getPrice() * quantity; }
}
