
package com.mycompany.pharmacy;

public class Payment {
    private int paymentId;
    private double amount;
    private String status;
    private Card card;

    public Payment(int paymentId, double amount, String status, Card card) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.status = status;
        this.card = card;
    }

    public int getPaymentId() { return paymentId; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public Card getCard() { return card; }

    public boolean processPayment(Card info) {
        this.card = info;
        if (amount > 0 && card != null && card.validateCard()) {
            status = "COMPLETED";
            return true;
        }
        status = "FAILED";
        return false;
    }
}
