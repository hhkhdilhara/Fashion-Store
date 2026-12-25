package com.fashionstore; 
 
import java.awt.*; 
import java.math.BigDecimal; 
import java.sql.SQLException; 
import javax.swing.*; 
import javax.swing.table.DefaultTableModel; 
 
public class ProductPanel extends JPanel { 
    private static final String SELECT = 
        "SELECT product_id, name, category, size, price, stock FROM products "; 
    private final DefaultTableModel model = 
        Db.model("ID", "Name", "Category", "Size", "Price", "Stock"); 
    private final JTable table = new JTable(model); 
    private final JTextField name = new JTextField(12); 
    private final JComboBox<String> category = 
        new JComboBox<>(new String[] {"Men", "Women", "Kids"}); 
    private final JTextField size = new JTextField(4); 
    private final JTextField price = new JTextField(6); 
    private final JTextField stock = new JTextField(4); 
    private final JTextField search = new JTextField(10); 
 
    public ProductPanel() { 
        super(new BorderLayout()); 
 
        JPanel form = new JPanel(); 
        form.add(new JLabel("Name")); 
        form.add(name); 
        form.add(category); 
        form.add(new JLabel("Size")); 
        form.add(size); 
        form.add(new JLabel("Price")); 
        form.add(price); 
        form.add(new JLabel("Stock")); 
        form.add(stock); 
 
        JPanel buttons = new JPanel(); 
        button(buttons, "Add", () -> save(false)); 
        button(buttons, "Update", () -> save(true)); 
        button(buttons, "Delete", this::deleteSelected); 
        buttons.add(search); 
        button(buttons, "Search", this::load); 
        button(buttons, "Low stock", () -> query(SELECT + "WHERE stock < 5")); 
 
        add(form, BorderLayout.NORTH); 
        add(new JScrollPane(table), BorderLayout.CENTER); 
        add(buttons, BorderLayout.SOUTH); 
        table.getSelectionModel().addListSelectionListener(e -> copyToForm()); 
        load(); 
    } 
 
    private void button(JPanel panel, String text, Runnable action) { 
        JButton b = new JButton(text); 
        b.addActionListener(e -> action.run()); 
        panel.add(b); 
    } 
 
    public void load() { 
        query(SELECT + "WHERE name LIKE ?", "%" + search.getText() + "%"); 
    } 
 
    private void query(String sql, Object... values) { 
        try { 
            Db.fill(model, sql, values); 
        } catch (SQLException e) { 
            message(e.getMessage()); 
        } 
    } 
 
    private void save(boolean update) { 
        int row = table.getSelectedRow(); 
        if (update && row < 0) { 
            message("Select a product first"); 
            return; 
        } 
        try { 
            String n = name.getText().trim(); 
            String s = size.getText().trim(); 
            BigDecimal p = new BigDecimal(price.getText().trim()); 
            int q = Integer.parseInt(stock.getText().trim()); 
            if (n.isEmpty() || s.isEmpty() || p.signum() <= 0 || q < 0) { 
                message("Enter name, size, a price above 0 and stock of 0 or more"); 
                return; 
            } 
            Object c = category.getSelectedItem(); 
            if (update) { 
                Db.execute(
                     "UPDATE products SET name=?, category=?, size=?, price=?, stock=? "
                    
                    + "WHERE product_id=?", n, c, s, p, q, model.getValueAt(row, 0)); 
            } else { 
                Db.execute("INSERT INTO products (name, category, size, price, stock) " 
                    + "VALUES (?, ?, ?, ?, ?)", n, c, s, p, q); 
            } 
            load(); 
        } catch (NumberFormatException e) { 
            message("Price and stock must be numbers"); 
        } catch (SQLException e) { 
            message(e.getMessage()); 
        } 
    } 
 
    private void deleteSelected() { 
        int row = table.getSelectedRow(); 
        if (row < 0) { 
            message("Select a product first"); 
            return; 
        } 
        try { 
            Db.execute("DELETE FROM products WHERE product_id=?", 
model.getValueAt(row, 0)); 
            load(); 
        } catch (SQLException e) { 
            message("Cannot delete. The product may already have sales."); 
        } 
    } 
 
    private void copyToForm() { 
        int row = table.getSelectedRow(); 
        if (row < 0) return; 
        name.setText(model.getValueAt(row, 1).toString()); 
        category.setSelectedItem(model.getValueAt(row, 2)); 
        size.setText(model.getValueAt(row, 3).toString()); 
        price.setText(model.getValueAt(row, 4).toString()); 
        stock.setText(model.getValueAt(row, 5).toString()); 
    } 
 
    private void message(String text) { 
        JOptionPane.showMessageDialog(this, text); 
    } 
} 