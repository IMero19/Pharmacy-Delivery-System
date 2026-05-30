
package com.mycompany.pharmacy;

public class Customer extends Person {
    public Customer(int customerId, String name, String email, String password, String address) {
        super(customerId, name, email, password, address);
    }

    public void confirmOrder() {
        System.out.println("Order confirmed by " + getName());
    }

    public boolean decideProceed() {
        return true;
    }
}
