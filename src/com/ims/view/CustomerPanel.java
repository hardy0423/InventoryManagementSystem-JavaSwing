package com.ims.view;

import javax.swing.JPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.ims.controller.CustomerController;
import com.ims.model.Customer;

import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {

    private CustomerController customerController;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtName;
    private JTextField txtEmail;
    private JTextField txtPhone;

    public CustomerPanel() {
        customerController = new CustomerController();
        setLayout(new BorderLayout());

        initUI();
        loadCustomers();
    }

    private void initUI() {

        // ===== TABLE =====
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nom", "Email", "Téléphone"}, 0
        );
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== FORM =====
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Client"));

        formPanel.add(new JLabel("Nom :"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Email :"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Téléphone :"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);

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
        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());

        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
    }

    // ================= LOGIC =================

    private void loadCustomers() {
        tableModel.setRowCount(0);
        List<Customer> customers = customerController.getAllCustomers();

        for (Customer c : customers) {
            tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getEmail(),
                    c.getPhone()
            });
        }
    }

    private void addCustomer() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom est obligatoire");
            return;
        }

        customerController.addCustomer(new Customer(0, name, email, phone));
        clearForm();
        loadCustomers();
    }

    private void updateCustomer() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) tableModel.getValueAt(row, 0);
        String name = txtName.getText();
        String email = txtEmail.getText();
        String phone = txtPhone.getText();

        customerController.updateCustomer(new Customer(id, name, email, phone));
        loadCustomers();
    }

    private void deleteCustomer() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Supprimer ce client ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            customerController.deleteCustomer(id);
            clearForm();
            loadCustomers();
        }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row != -1) {
            txtName.setText(tableModel.getValueAt(row, 1).toString());
            txtEmail.setText(tableModel.getValueAt(row, 2).toString());
            txtPhone.setText(tableModel.getValueAt(row, 3).toString());
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
    }
}