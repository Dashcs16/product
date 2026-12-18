package com.productmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ProductManagementApp extends JFrame {
    private final JTextField idField = new JTextField(7);
    private final JTextField nameField = new JTextField(14);
    private final JTextField categoryField = new JTextField(14);
    private final JTextField priceField = new JTextField(8);
    private final JTextField quantityField = new JTextField(8);
    private final JTextField searchField = new JTextField(14);
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Product Name", "Category", "Price", "Quantity"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final ProductDAO dao = new ProductDAO();

    public ProductManagementApp() {
        setTitle("Product Management System");
        setSize(900, 570);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(2, 5, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Product Details"));
        addField(form, "Product ID", idField);
        addField(form, "Product Name", nameField);
        addField(form, "Category", categoryField);
        addField(form, "Price", priceField);
        addField(form, "Quantity", quantityField);
        add(form, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton addButton = new JButton("Add Product");
        JButton updateButton = new JButton("Update Product");
        JButton deleteButton = new JButton("Delete Product");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("View All");
        JButton searchButton = new JButton("Search");
        actions.add(addButton); actions.add(updateButton); actions.add(deleteButton);
        actions.add(clearButton); actions.add(refreshButton);
        actions.add(new JLabel("Search:")); actions.add(searchField); actions.add(searchButton);

        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        center.add(actions, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadProducts());
        searchButton.addActionListener(e -> searchProducts());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                idField.setText(model.getValueAt(r, 0).toString());
                nameField.setText(model.getValueAt(r, 1).toString());
                categoryField.setText(model.getValueAt(r, 2).toString());
                priceField.setText(model.getValueAt(r, 3).toString());
                quantityField.setText(model.getValueAt(r, 4).toString());
            }
        });
        loadProducts();
    }

    private void addField(JPanel panel, String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(3, 3));
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        panel.add(p);
    }

    private boolean validateFields() {
        if (nameField.getText().trim().isEmpty() || categoryField.getText().trim().isEmpty()
                || priceField.getText().trim().isEmpty() || quantityField.getText().trim().isEmpty()) {
            showError("Please fill in product name, category, price and quantity.");
            return false;
        }
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());
            if (price < 0 || quantity < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showError("Price and quantity must be valid non-negative numbers.");
            return false;
        }
        return true;
    }

    private void addProduct() {
        if (!validateFields()) return;
        try {
            dao.addProduct(nameField.getText().trim(), categoryField.getText().trim(),
                Double.parseDouble(priceField.getText().trim()), Integer.parseInt(quantityField.getText().trim()));
            JOptionPane.showMessageDialog(this, "Product added successfully.");
            clearFields(); loadProducts();
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void updateProduct() {
        if (idField.getText().trim().isEmpty()) { showError("Select a product first."); return; }
        if (!validateFields()) return;
        try {
            dao.updateProduct(Integer.parseInt(idField.getText().trim()), nameField.getText().trim(),
                categoryField.getText().trim(), Double.parseDouble(priceField.getText().trim()),
                Integer.parseInt(quantityField.getText().trim()));
            JOptionPane.showMessageDialog(this, "Product updated successfully.");
            clearFields(); loadProducts();
        } catch (SQLException | NumberFormatException ex) { showError(ex.getMessage()); }
    }

    private void deleteProduct() {
        if (idField.getText().trim().isEmpty()) { showError("Select a product first."); return; }
        int answer = JOptionPane.showConfirmDialog(this, "Delete selected product?", "Confirm",
            JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                dao.deleteProduct(Integer.parseInt(idField.getText().trim()));
                JOptionPane.showMessageDialog(this, "Product deleted.");
                clearFields(); loadProducts();
            } catch (SQLException | NumberFormatException ex) { showError(ex.getMessage()); }
        }
    }

    private void loadProducts() {
        try { displayProducts(dao.getAllProducts()); }
        catch (SQLException ex) { showError("Database connection failed: " + ex.getMessage()); }
    }

    private void searchProducts() {
        try { displayProducts(dao.searchProducts(searchField.getText().trim())); }
        catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void displayProducts(List<Product> products) {
        model.setRowCount(0);
        for (Product p : products) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getQuantity()});
        }
    }

    private void clearFields() {
        idField.setText(""); nameField.setText(""); categoryField.setText("");
        priceField.setText(""); quantityField.setText(""); table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProductManagementApp().setVisible(true));
    }
}
