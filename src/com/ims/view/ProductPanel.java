package com.ims.view;

import javax.swing.JPanel;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.ims.controller.CategoryController;
import com.ims.controller.ProductController;
import com.ims.model.Category;
import com.ims.model.Product;

import java.awt.*;
import java.util.List;

public class ProductPanel extends JPanel {

    private ProductController productController;
    private CategoryController categoryController;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtName;
    private JTextField txtPrice;
    private JTextField txtQuantity;
    private JComboBox<Category> cbCategory;

    public ProductPanel() {
        productController = new ProductController();
        categoryController = new CategoryController();

        setLayout(new BorderLayout());

        initUI();
        loadCategories();
        loadProducts();
    }

    private void initUI() {

        // ===== TABLE =====
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nom", "Catégorie", "Prix", "Quantité"}, 0
        );
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== FORM =====
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Produit"));

        formPanel.add(new JLabel("Nom :"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Catégorie :"));
        cbCategory = new JComboBox<>();
        formPanel.add(cbCategory);

        formPanel.add(new JLabel("Prix :"));
        txtPrice = new JTextField();
        formPanel.add(txtPrice);

        formPanel.add(new JLabel("Quantité :"));
        txtQuantity = new JTextField();
        formPanel.add(txtQuantity);

        // ===== BUTTONS =====
        JPanel buttonPanel = new JPanel();

        JButton btnAdd = new JButton("Ajouter");
        JButton btnUpdate = new JButton("Modifier");
        JButton btnDelete = new JButton("Supprimer");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        // ===== ACTIONS =====
        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());

        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
    }

    // ================= LOGIC =================

    private void loadCategories() {
        cbCategory.removeAllItems();
        List<Category> categories = categoryController.getAllCategories();

        for (Category c : categories) {
            cbCategory.addItem(c);
        }

        // affichage du nom dans la combo
        cbCategory.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                new JLabel(value != null ? value.getName() : "")
        );
    }

    private void loadProducts() {
        tableModel.setRowCount(0);
        List<Product> products = productController.getAllProducts();

        for (Product p : products) {
            Category cat = findCategoryById(p.getCategoryId());
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    cat != null ? cat.getName() : "",
                    p.getPrice(),
                    p.getQuantity()
            });
        }
    }

    private Category findCategoryById(int id) {
        for (int i = 0; i < cbCategory.getItemCount(); i++) {
            Category c = cbCategory.getItemAt(i);
            if (c.getId() == id) return c;
        }
        return null;
    }

    private void addProduct() {
        try {
            String name = txtName.getText().trim();
            double price = Double.parseDouble(txtPrice.getText());
            int quantity = Integer.parseInt(txtQuantity.getText());
            Category category = (Category) cbCategory.getSelectedItem();

            if (name.isEmpty() || category == null) {
                JOptionPane.showMessageDialog(this, "Tous les champs sont obligatoires");
                return;
            }

            Product product = new Product(0, name, category.getId(), price, quantity);
            productController.addProduct(product);

            clearForm();
            loadProducts();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Prix et quantité doivent être numériques");
        }
    }

    private void updateProduct() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        try {
            int id = (int) tableModel.getValueAt(row, 0);
            String name = txtName.getText();
            double price = Double.parseDouble(txtPrice.getText());
            int quantity = Integer.parseInt(txtQuantity.getText());
            Category category = (Category) cbCategory.getSelectedItem();

            Product product = new Product(id, name, category.getId(), price, quantity);
            productController.updateProduct(product);

            loadProducts();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valeurs invalides");
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Supprimer ce produit ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            productController.deleteProduct(id);
            clearForm();
            loadProducts();
        }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row != -1) {
            txtName.setText(tableModel.getValueAt(row, 1).toString());
            txtPrice.setText(tableModel.getValueAt(row, 3).toString());
            txtQuantity.setText(tableModel.getValueAt(row, 4).toString());

            String categoryName = tableModel.getValueAt(row, 2).toString();
            for (int i = 0; i < cbCategory.getItemCount(); i++) {
                if (cbCategory.getItemAt(i).getName().equals(categoryName)) {
                    cbCategory.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtPrice.setText("");
        txtQuantity.setText("");
        cbCategory.setSelectedIndex(-1);
    }
}