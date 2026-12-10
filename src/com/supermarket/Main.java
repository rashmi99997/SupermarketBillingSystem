package com.supermarket;

import com.supermarket.ui.SupermarketBillingFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the Supermarket Billing System.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel
        }

        SwingUtilities.invokeLater(() -> {
            SupermarketBillingFrame frame = new SupermarketBillingFrame();
            frame.setVisible(true);
        });
    }
}
