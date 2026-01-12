package com.ims.view;

import javax.swing.JPanel;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.ims.controller.CustomerController;
import com.ims.controller.OrderController;
import com.ims.controller.ProductController;
import com.ims.model.Customer;
import com.ims.model.Order;
import com.ims.model.OrderItem;
import com.ims.model.Product;

import java.awt.*;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;

public class OrderPanel extends JPanel {

    private OrderController orderController;
    private CustomerController customerController;
    private ProductController productController;

    private JComboBox<Customer> cbCustomer;
    private JComboBox<Product> cbProduct;
    private JTextField txtQuantity;

    private JTable table;
    private DefaultTableModel tableModel;

    private List<OrderItem> orderItems = new ArrayList<>();

    public OrderPanel() {
        orderController = new OrderController();
        customerController = new CustomerController();
        productController = new ProductController();

        setLayout(new BorderLayout());

        initUI();
        loadCustomers();
        loadProducts();
    }

    private void initUI() {

        // ================= TOP : FORM =================
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        JPanel clientPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        clientPanel.setBorder(BorderFactory.createTitledBorder("Client"));

        cbCustomer = new JComboBox<>();
        cbCustomer.setPreferredSize(new Dimension(250, 25));
        clientPanel.add(new JLabel("Client :"));
        clientPanel.add(cbCustomer);

        JPanel productPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        productPanel.setBorder(BorderFactory.createTitledBorder("Produit"));

        cbProduct = new JComboBox<>();
        cbProduct.setPreferredSize(new Dimension(200, 25));
        txtQuantity = new JTextField(5);

        JButton btnAddItem = new JButton("Ajouter");

        productPanel.add(new JLabel("Produit :"));
        productPanel.add(cbProduct);
        productPanel.add(new JLabel("Quantité :"));
        productPanel.add(txtQuantity);
        productPanel.add(btnAddItem);

        topPanel.add(clientPanel);
        topPanel.add(productPanel);

        add(topPanel, BorderLayout.NORTH);

        // ================= CENTER : TABLE =================
        tableModel = new DefaultTableModel(
                new Object[]{"Produit", "Quantité"}, 0
        );
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ================= BOTTOM : BUTTON =================
        JButton btnValidate = new JButton("Valider la commande");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(btnValidate);
        add(bottomPanel, BorderLayout.SOUTH);

        // ================= ACTIONS =================
        btnAddItem.addActionListener(e -> addItem());
        btnValidate.addActionListener(e -> validateOrder());
    }

    // ================= DATA LOADING =================

    private void loadCustomers() {
        cbCustomer.removeAllItems();
        for (Customer c : customerController.getAllCustomers()) {
            cbCustomer.addItem(c);
        }

        cbCustomer.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                new JLabel(value != null ? value.getName() : "")
        );
    }

    private void loadProducts() {
        cbProduct.removeAllItems();
        for (Product p : productController.getAllProducts()) {
            cbProduct.addItem(p);
        }

        cbProduct.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                new JLabel(value != null ? value.getName() : "")
        );
    }

    // ================= LOGIC =================

    private void addItem() {
        try {
            Product product = (Product) cbProduct.getSelectedItem();
            int quantity = Integer.parseInt(txtQuantity.getText());

            if (product == null || quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Produit ou quantité invalide");
                return;
            }

            OrderItem item = new OrderItem(0, 0, product.getId(), quantity);
            orderItems.add(item);

            tableModel.addRow(new Object[]{
                    product.getName(),
                    quantity
            });

            txtQuantity.setText("");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantité invalide");
        }
    }

    private void validateOrder() {
        Customer customer = (Customer) cbCustomer.getSelectedItem();

        if (customer == null || orderItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Commande incomplète");
            return;
        }

        // 1️⃣ Créer la commande
        Order order = new Order(0, customer.getId(), new Date());
        int orderId = orderController.createOrder(order);

        // 2️⃣ Ajouter les items
        for (OrderItem item : orderItems) {
            item.setOrderId(orderId);
            orderController.addOrderItem(item);
        }

        JOptionPane.showMessageDialog(this, "Commande enregistrée avec succès");

        clearOrder();
    }

    private void clearOrder() {
        orderItems.clear();
        tableModel.setRowCount(0);
        txtQuantity.setText("");
        cbCustomer.setSelectedIndex(-1);
        cbProduct.setSelectedIndex(-1);
    }
}
