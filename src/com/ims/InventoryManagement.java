package com.ims;
import javax.swing.*;

import com.ims.view.MainFrame;

public class InventoryManagement {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}