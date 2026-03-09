package com.nistcollege;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.sql.*;

public class ProductDetails {
	public ProductDetails() {
        JFrame frame = new JFrame("Stock Management");
        frame.setSize(700, 500);
        frame.setLayout(null);

        JLabel l1 = new JLabel("Search:");
        l1.setBounds(400, 10, 60, 30);
        frame.add(l1);

        JTextField searchTextField = new JTextField();
        searchTextField.setBounds(460, 10, 150, 30);
        frame.add(searchTextField);

        final JComboBox<String> suggestionBox = new JComboBox<>();
        suggestionBox.setBounds(460, 40, 150, 30);
        suggestionBox.setVisible(false); 
        frame.add(suggestionBox);

        JLabel catLabel = new JLabel("Category:");
        catLabel.setBounds(20, 10, 70, 30);
        frame.add(catLabel);

        String[] categories = {"All", "Electronics", "Clothing", "Stationery", "Furniture", "Household"};
        final JComboBox<String> categoryFilter = new JComboBox<>(categories);
        categoryFilter.setBounds(90, 10, 120, 30);
        frame.add(categoryFilter);

        String columns[] = {"ID", "Product Name", "Quantity", "Price", "Supplier", "Category"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 50, 640, 300);
        frame.add(scroll);

        JButton b1 = new JButton("New");
        b1.setBounds(50, 370, 100, 30);
        frame.add(b1);

        JButton b2 = new JButton("Delete");
        b2.setBounds(200, 370, 100, 30);
        frame.add(b2);

        JButton b3 = new JButton("Edit");
        b3.setBounds(350, 370, 100, 30);
        frame.add(b3);

        // Load products
        try {
            String sql = "SELECT * FROM products";
            PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getString("supplier"),
                        rs.getString("category")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        // New button
        b1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ProductForm();
            }
        });

        // Delete button
        b2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(frame, "Select a product!");
                    return;
                }
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                try {
                    String sql = "DELETE FROM products WHERE id=?";
                    PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    tableModel.removeRow(selectedRow);
                    JOptionPane.showMessageDialog(frame, "Deleted successfully!");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        // Edit button - UPDATED
        b3.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(frame, "Select a product!");
                    return;
                }

                int id = (int) tableModel.getValueAt(selectedRow, 0);
                String name = tableModel.getValueAt(selectedRow, 1).toString();
                int quantity = (int) tableModel.getValueAt(selectedRow, 2);
                double price = (double) tableModel.getValueAt(selectedRow, 3);
                String supplier = tableModel.getValueAt(selectedRow, 4).toString();
                String category = tableModel.getValueAt(selectedRow, 5).toString();

                ProductForm form = new ProductForm(); // open existing form
                form.loadProduct(id, name, quantity, price, supplier, category); // pre-fill values
            }
        });

        // Search by name
        searchTextField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String search = searchTextField.getText();
                tableModel.setRowCount(0);
                try {
                    String sql = "SELECT * FROM products WHERE LOWER(product_name) LIKE ?";
                    PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
                    ps.setString(1, "%" + search.toLowerCase() + "%");
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        tableModel.addRow(new Object[]{
                                rs.getInt("id"),
                                rs.getString("product_name"),
                                rs.getInt("quantity"),
                                rs.getDouble("price"),
                                rs.getString("supplier"),
                                rs.getString("category")
                        });
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        // Filter by category
        categoryFilter.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedCategory = categoryFilter.getSelectedItem().toString();
                tableModel.setRowCount(0);
                try {
                    String sql;
                    PreparedStatement ps;
                    if (selectedCategory.equals("All")) {
                        sql = "SELECT * FROM products";
                        ps = DatabaseConnection.getConnection().prepareStatement(sql);
                    } else {
                        sql = "SELECT * FROM products WHERE category = ?";
                        ps = DatabaseConnection.getConnection().prepareStatement(sql);
                        ps.setString(1, selectedCategory);
                    }
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        tableModel.addRow(new Object[]{
                                rs.getInt("id"),
                                rs.getString("product_name"),
                                rs.getInt("quantity"),
                                rs.getDouble("price"),
                                rs.getString("supplier"),
                                rs.getString("category")
                        });
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        // Suggestion box
        searchTextField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String text = searchTextField.getText().trim();
                suggestionBox.removeAllItems();
                if (text.isEmpty()) {
                    suggestionBox.setVisible(false);
                    return;
                }
                try {
                    String sql = "SELECT product_name FROM products WHERE product_name LIKE ?";
                    PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
                    ps.setString(1, text + "%");
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        suggestionBox.addItem(rs.getString("product_name"));
                    }
                    suggestionBox.setVisible(suggestionBox.getItemCount() > 0);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        new ProductDetails();
    }

}
