
package com.mycompany.pharmacy;

public class AuthResult {
    private final boolean success;
    private final String role;
    private final int userId;
    private final String name;
    private final String address;
    private final String message;

    public AuthResult(boolean success, String role, int userId, String name, String address, String message) {
        this.success = success;
        this.role = role;
        this.userId = userId;
        this.name = name;
        this.address = address;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public String getRole() { return role; }
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getMessage() { return message; }
}
