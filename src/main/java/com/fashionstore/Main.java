package com.fashionstore;

import java.sql.SQLException;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        JTextField user = new JTextField();
        JPasswordField password = new JPasswordField();
        Object[] fields = {"Username", user, "Password", password};

        while (true) {
            int choice = JOptionPane.showConfirmDialog(
                null, fields, "Login", JOptionPane.OK_CANCEL_OPTION
            );

            if (choice != JOptionPane.OK_OPTION) return;

            try {
                var found = Db.model("id");
                Db.fill(found,
                    "SELECT user_id FROM users " +
                    "WHERE username = ? AND password_hash = SHA2(?, 256)",
                    user.getText(),
                    new String(password.getPassword())
                );

                if (found.getRowCount() == 1) break;

                JOptionPane.showMessageDialog(
                    null, "Wrong username or password"
                );

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        ProductPanel products = new ProductPanel();
        SalesPanel sales = new SalesPanel();
        CustomerPanel customers = new CustomerPanel();
        ReportPanel reports = new ReportPanel();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", products);
        tabs.addTab("Sales", sales);
        tabs.addTab("Customers", customers);
        tabs.addTab("Reports", reports);

        tabs.addChangeListener(e -> {
            products.load();
            sales.load();
            customers.load();
            reports.load();
        });


        
        JFrame frame = new JFrame("Fashion Store");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(tabs);
        frame.setSize(900, 500);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
