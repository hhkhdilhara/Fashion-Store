
package com.fashionstore;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CustomerPanel extends JPanel {
    private final DefaultTableModel customers = Db.model("ID", "Name", "Phone");
    private final DefaultTableModel history = Db.model("Product", "Qty", "Total", "Date");
    private final JTable table = new JTable(customers);
    private final JTextField name = new JTextField(12);
    private final JTextField phone = new JTextField(10);

    public CustomerPanel() {
        super(new BorderLayout());

        JPanel form = new JPanel();
        form.add(new JLabel("Name"));
        form.add(name);
        form.add(new JLabel("Phone"));
        form.add(phone);

        JButton add = new JButton("Add customer");
        add.addActionListener(e -> addCustomer());
        form.add(add);

        add(form, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(
    JSplitPane.HORIZONTAL_SPLIT,
    new JScrollPane(table),
    new JScrollPane(new JTable(history))
);

split.setResizeWeight(0.45);

add(split, BorderLayout.CENTER);

SwingUtilities.invokeLater(() -> {
    split.setDividerLocation(0.45);
});

        table.getSelectionModel().addListSelectionListener(e -> showHistory());

        load();
    }

    public void load() {
        try {
            history.setRowCount(0);
            Db.fill(customers,
                "SELECT customer_id, name, phone FROM customers ORDER BY name");
        } catch (SQLException e) {
            message(e.getMessage());
        }
    }

    private void addCustomer() {
        String n = name.getText().trim();
        String p = phone.getText().trim();

        if (n.isEmpty() || !p.matches("\\+?[0-9]{7,15}")) {
            message("Enter a name and a phone number of 7 to 15 digits");
            return;
        }

        try {
            Db.execute("INSERT INTO customers (name, phone) VALUES (?, ?)", n, p);
            name.setText("");
            phone.setText("");
            load();
        } catch (SQLException e) {
            message("Not saved. Is this phone number already used?\n" + e.getMessage());
        }
    }

    private void showHistory() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        try {
            Db.fill(history,
                "SELECT p.name, s.quantity, s.total, s.sale_date FROM sales s "
                + "JOIN products p ON p.product_id = s.product_id "
                + "WHERE s.customer_name = ? ORDER BY s.sale_date DESC",
                customers.getValueAt(row, 1));
        } catch (SQLException e) {
            message(e.getMessage());
        }
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }
}
