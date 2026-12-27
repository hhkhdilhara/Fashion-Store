
package com.fashionstore;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ReportPanel extends JPanel {

    private final DefaultTableModel daily =
        Db.model("Day", "Sales", "Revenue");

    private final DefaultTableModel best =
        Db.model("Product", "Units sold", "Revenue");

    public ReportPanel() {
        super(new GridLayout(2, 1));

        add(section("Daily sales", daily));
        add(section("Top 5 products", best));

        load();
    }

    private JScrollPane section(String title, DefaultTableModel model) {
        JScrollPane pane = new JScrollPane(new JTable(model));
        pane.setBorder(BorderFactory.createTitledBorder(title));
        return pane;
    }

    public void load() {
        try {
            Db.fill(daily,
                "SELECT DATE(sale_date), COUNT(*), SUM(total) FROM sales "
                + "GROUP BY DATE(sale_date) ORDER BY DATE(sale_date) DESC");

            Db.fill(best,
                "SELECT p.name, SUM(s.quantity) AS units, SUM(s.total) FROM sales s "
                + "JOIN products p ON p.product_id = s.product_id "
                + "GROUP BY p.product_id, p.name ORDER BY units DESC LIMIT 5");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
