package com.ims.view;

import javax.swing.JPanel;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.ims.controller.CategoryController;
import com.ims.model.Category;

import java.awt.*;
import java.util.List;

public class CategoryPanel extends JPanel {

    private CategoryController categoryController;

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtName;

    public CategoryPanel() {
        categoryController = new CategoryController();
        setLayout(new BorderLayout());

        initUI();
        loadCategories();
    }

    private void initUI() {

        // ===== Table =====
        tableModel = new DefaultTableModel(new Object[]{"ID", "Nom"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ===== Formulaire =====
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Catégorie"));

        formPanel.add(new JLabel("Nom :"));
        txtName = new JTextField();
        formPanel.add(txtName);

        // ===== Boutons =====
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

        // ===== Actions =====
        btnAdd.addActionListener(e -> addCategory());
        btnUpdate.addActionListener(e -> updateCategory());
        btnDelete.addActionListener(e -> deleteCategory());

        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
    }

    private void loadCategories() {

        new SwingWorker<List<Category>, Void>() {
            @Override
            protected List<Category> doInBackground() {
                return categoryController.getAllCategories(); // DB hors EDT
            }

            @Override
            protected void done() {
                try {
                    List<Category> categories = get(); // EDT
                    tableModel.setRowCount(0);
                    for (Category c : categories) {
                        tableModel.addRow(new Object[]{c.getId(), c.getName()});
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(CategoryPanel.this,
                            "Erreur lors du chargement des catégories");
                }
            }
        }.execute();
    }


    private void addCategory() {
        String name = txtName.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom est obligatoire");
            return;
        }

        JButton sourceButton = (JButton) SwingUtilities.getRootPane(this).getDefaultButton();
        // on peut désactiver le bouton si on veut

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                categoryController.addCategory(new Category(0, name));
                return null;
            }

            @Override
            protected void done() {
                txtName.setText("");
                loadCategories(); // mise à jour UI sur EDT
            }
        }.execute();
    }


    private void updateCategory() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) tableModel.getValueAt(row, 0);
        String name = txtName.getText();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                categoryController.updateCategory(new Category(id, name));
                return null;
            }

            @Override
            protected void done() {
                loadCategories();
            }
        }.execute();
    }


    private void deleteCategory() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Supprimer cette catégorie ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                categoryController.deleteCategory(id);
                return null;
            }

            @Override
            protected void done() {
                txtName.setText("");
                loadCategories();
            }
        }.execute();
    }


    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row != -1) {
            txtName.setText(tableModel.getValueAt(row, 1).toString());
        }
    }
}