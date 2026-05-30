
package com.mycompany.pharmacy;

import java.util.HashMap;
import java.util.Map;

public class Pharmacy {
    private final int pharmacyId;
    private final String name;
    private final String location;
    private final Map<Integer, Integer> inventory;

    public Pharmacy(int pharmacyId, String name, String location) {
        this.pharmacyId = pharmacyId;
        this.name = name;
        this.location = location;
        this.inventory = new HashMap<>();
    }

    public int getPharmacyId() { return pharmacyId; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public Map<Integer, Integer> getInventoryMap() { return inventory; }

    public void receiveOrder(Order order) {
        System.out.println("Pharmacy " + name + " received order " + order.getOrderId());
    }

    public boolean acceptOrder() {
        return true;
    }

    public void prepareOrder() {
        System.out.println("Pharmacy " + name + " prepared the order.");
    }
}
