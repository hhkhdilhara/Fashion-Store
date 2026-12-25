package com.fashionstore; 
 
import java.io.*; 
import java.sql.*; 
import java.util.Properties; 
import javax.swing.table.DefaultTableModel; 
 
public class Db { 
    public static Connection connect() throws SQLException { 
        Properties p = new Properties(); 
        try (InputStream in = new FileInputStream("db.properties")) { 
            p.load(in); 
        } catch (IOException e) { 
            throw new SQLException("Cannot read db.properties", e); 
        } 
        return DriverManager.getConnection( 
            p.getProperty("url"), p.getProperty("user"), p.getProperty("password")); 
    } 
 
    // Runs INSERT, UPDATE or DELETE 
    public static int execute(String sql, Object... values) throws SQLException { 
        try (Connection c = connect(); 
             PreparedStatement ps = c.prepareStatement(sql)) { 
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]); 
            return ps.executeUpdate(); 
        } 
    } 
 
    // Runs SELECT and puts the rows into a screen table 
    public static void fill(DefaultTableModel model, String sql, Object... values) 
            throws SQLException { 
        try (Connection c = connect(); 
             PreparedStatement ps = c.prepareStatement(sql)) { 
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]); 
            try (ResultSet rs = ps.executeQuery()) { 
                model.setRowCount(0); 
                while (rs.next()) { 
                    Object[] row = new Object[model.getColumnCount()]; 
                    for (int i = 0; i < row.length; i++) row[i] = rs.getObject(i + 1); 
                    model.addRow(row); 
                } 
            } 
        } 
    } 
 
    // A table the user cannot type into 
    public static DefaultTableModel model(String... columns) { 
        return new DefaultTableModel(columns, 0) { 
            @Override 
            public boolean isCellEditable(int row, int column) { 
                return false; 
            } 
        }; 
    } 
} 