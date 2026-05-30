
package com.mycompany.pharmacy;

public class Medicine {
    private final int medicineId;
    private String name;
    private String description;
    private int quantity;
    private double price;
    private boolean requiresPrescription;

    public Medicine(int medicineId, String name, String description, int quantity, double price, boolean requiresPrescription) {
        this.medicineId = medicineId;
        this.name = name;
        this.description = description;
        this.quantity = quantity;
        this.price = price;
        this.requiresPrescription = requiresPrescription;
    }

    public int getMedicineId() { return medicineId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public boolean isRequiresPrescription() { return requiresPrescription; }

    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDetails() {
        return medicineId + " - " + name + " | " + description + " | Qty: " + quantity
                + " | Price: " + price + " | Rx: " + (requiresPrescription ? "Yes" : "No");
    }

    public void createMedicine() {
        System.out.println("Medicine created: " + name);
    }

    public void updateDetails(String name, String description, int quantity, double price, boolean requiresPrescription) {
        this.name = name;
        this.description = description;
        this.quantity = quantity;
        this.price = price;
        this.requiresPrescription = requiresPrescription;
    }

    public void remove() {
        System.out.println("Medicine removed: " + name);
    }
}
