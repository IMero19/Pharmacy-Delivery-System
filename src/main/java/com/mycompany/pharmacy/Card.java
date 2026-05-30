
package com.mycompany.pharmacy;

public class Card {
    private final String cardNumber;
    private final String expiryDate;
    private final String cvv;

    public Card(String cardNumber, String expiryDate, String cvv) {
        this.cardNumber = cardNumber == null ? "" : cardNumber.trim();
        this.expiryDate = expiryDate == null ? "" : expiryDate.trim();
        this.cvv = cvv == null ? "" : cvv.trim();
    }

    public String getCardNumber() { return cardNumber; }
    public String getExpiryDate() { return expiryDate; }
    public String getCvv() { return cvv; }

    public boolean validateCard() {
        return cardNumber.matches("\\d{13,19}")
                && expiryDate.matches("(0[1-9]|1[0-2])/\\d{2}")
                && cvv.matches("\\d{3}");
    }
}
