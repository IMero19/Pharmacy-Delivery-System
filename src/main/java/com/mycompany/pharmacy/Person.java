
package com.mycompany.pharmacy;

public abstract class Person {
    private final int personId;
    private final String name;
    private final String email;
    private final String password;
    private final String address;

    protected Person(int personId, String name, String email, String password, String address) {
        this.personId = personId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.address = address;
    }

    public int getPersonId() { return personId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getAddress() { return address; }

    public boolean login(String email, String password) {
        return this.email.equals(email) && this.password.equals(password);
    }
}
