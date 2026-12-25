package com.fashionstore; 
 
import java.awt.*; 
import java.sql.*; 
import javax.swing.*; 
import javax.swing.table.DefaultTableModel; 
 
public class SalesPanel extends JPanel { 
    private final DefaultTableModel model = 
        Db.model("Sale", "Product", "Customer", "Qty", "Total", "Date"); 
    private final JTextField productId = new JTextField(5); 
    private final JTextField quantity = new JTextField(4); 
    private final JTextField customer = new JTextField(12); 
    private final JLabel revenue = new JLabel(); 
 
    public SalesPanel() { 
        super(new BorderLayout()); 
        JPanel form = new JPanel(); 
        form.add(new JLabel("Product ID")); 
        form.add(productId); 
        form.add(new JLabel("Quantity")); 
        form.add(quantity); 
        form.add(new JLabel("Customer")); 
        form.add(customer); 
        JButton sell = new JButton("Sell"); 
        sell.addActionListener(e -> sell()); 
        form.add(sell); 
 
        add(form, BorderLayout.NORTH); 
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER); 
        add(revenue, BorderLayout.SOUTH); 
        load(); 
    } 
 
    public void load() { 
        try { 
            Db.fill(model, "SELECT s.sale_id, p.name, s.customer_name, s.quantity, " 
                + "s.total, s.sale_date FROM sales s " 
                +  "JOIN products p ON p.product_id = s.product_id " +
            "ORDER BY s.sale_id DESC"); 
            DefaultTableModel sum = Db.model("total"); 
            Db.fill(sum, "SELECT COALESCE(SUM(total), 0) FROM sales"); 
            revenue.setText("Total revenue: " + sum.getValueAt(0, 0)); 
        } catch (SQLException e) { 
            message(e.getMessage()); 
        } 
    } 
 
    private void sell() { 
        try { 
            int id = Integer.parseInt(productId.getText().trim()); 
            int qty = Integer.parseInt(quantity.getText().trim()); 
            String who = customer.getText().trim(); 
            if (qty <= 0 || who.isEmpty()) { 
                message("Enter a customer name and a quantity above 0"); 
                return; 
            } 
            try (Connection c = Db.connect()) { 
                c.setAutoCommit(false); 
                try (PreparedStatement reduce = c.prepareStatement( 
                         "UPDATE products SET stock = stock - ? " 
                         + "WHERE product_id = ? AND stock >= ?"); 
                     PreparedStatement insert = c.prepareStatement( 
                         "INSERT INTO sales (product_id, customer_name, quantity, total) " 
                         + "SELECT product_id, ?, ?, price * ? FROM products " 
                         + "WHERE product_id = ?")) { 
                    reduce.setInt(1, qty); 
                    reduce.setInt(2, id); 
                    reduce.setInt(3, qty); 
                    if (reduce.executeUpdate() == 0) { 
                        c.rollback(); 
                        message("Wrong product ID or not enough stock"); 
                        return; 
                    } 
                    insert.setString(1, who); 
                    insert.setInt(2, qty); 
                    insert.setInt(3, qty); 
                    insert.setInt(4, id); 
                    insert.executeUpdate(); 
                    c.commit(); 
                } catch (SQLException e) { 
                    c.rollback(); 
                    throw e; 
                } 
            } 
            load(); 
            message("Sale saved"); 
        } catch (NumberFormatException e) { 
            message("Product ID and quantity must be whole numbers"); 
        } catch (SQLException e) { 
            message(e.getMessage()); 
        } 
    } 
 
    private void message(String text) { 
        JOptionPane.showMessageDialog(this, text); 
    } 
} 