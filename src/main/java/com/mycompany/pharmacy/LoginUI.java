
package com.mycompany.pharmacy;

import javax.swing.*;
import java.awt.*;

public class LoginUI extends JFrame {
    private final JComboBox<String> roleCombo = new JComboBox<>(new String[]{"Customer", "Pharmacist"});
    private final JTextField emailField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginUI() {
        setTitle("Pharmacy Delivery System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(360, 220);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        form.add(new JLabel("Role:"));
        form.add(roleCombo);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton loginButton = new JButton("Login");
        JButton exitButton = new JButton("Exit");
        loginButton.addActionListener(e -> login());
        exitButton.addActionListener(e -> System.exit(0));

        form.add(loginButton);
        form.add(exitButton);
        add(form, BorderLayout.CENTER);

        JLabel hint = new JLabel("Customer: customer@pharmacy.com / 1234 | Pharmacist: pharmacist@pharmacy.com / 1234");
        hint.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        add(hint, BorderLayout.SOUTH);
    }

    private void login() {
        String role = String.valueOf(roleCombo.getSelectedItem());
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        AuthResult result = DatabaseManager.authenticate(role, email, password);
        if (!result.isSuccess()) {
            JOptionPane.showMessageDialog(this, result.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if ("Customer".equalsIgnoreCase(role)) {
            CustomerSession.set(result.getUserId(), result.getName(), result.getAddress());
            Customer customer = new Customer(result.getUserId(), result.getName(), email, password, result.getAddress());
            new CustomerUI(customer);
        } else {
            Pharmacist pharmacist = new Pharmacist(result.getUserId(), result.getName(), email, password, result.getAddress());
            new PharmacistUI(pharmacist);
        }
        dispose();
    }
}
