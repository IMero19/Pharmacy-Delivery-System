
package com.mycompany.pharmacy;

public class Pharmacist extends Person {
    public Pharmacist(int pharmacistId, String name, String email, String password, String address) {
        super(pharmacistId, name, email, password, address);
    }

    public void selectOperation() {
        System.out.println("Pharmacist selected an operation.");
    }
}
