
package com.mycompany.pharmacy;

public final class CustomerSession {
    private static int id;
    private static String name;
    private static String address;

    private CustomerSession() {}

    public static void set(int id, String name, String address) {
        CustomerSession.id = id;
        CustomerSession.name = name;
        CustomerSession.address = address;
    }

    public static int id() { return id; }
    public static String name() { return name; }
    public static String address() { return address; }
}
