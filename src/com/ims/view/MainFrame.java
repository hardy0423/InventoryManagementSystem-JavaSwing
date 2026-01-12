package com.ims.view;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;

    public MainFrame() {
        setTitle("Inventory Management System");
        setSize(900, 600);
        setLocationRelativeTo(null); // centrer la fenêtre
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
    }

    private void initUI() {
        tabbedPane = new JTabbedPane();

        // Panels (on les créera ensuite)
        tabbedPane.addTab("Produits", new ProductPanel());
        tabbedPane.addTab("Catégories", new CategoryPanel());
        tabbedPane.addTab("Clients", new CustomerPanel());
        tabbedPane.addTab("Commandes", new OrderPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }
}
