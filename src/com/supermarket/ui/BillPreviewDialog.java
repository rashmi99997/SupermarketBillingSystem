package com.supermarket.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.print.PrinterException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Modal dialog displaying a formatted printable bill receipt.
 */
public class BillPreviewDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JTextArea receiptArea;

    public BillPreviewDialog(Frame owner, String title, String billText) {
        super(owner, title, true);
        setSize(560, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JLabel headerLabel = new JLabel("Final Bill Preview", JLabel.CENTER);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(headerLabel, BorderLayout.NORTH);

        receiptArea = new JTextArea(billText);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setBackground(Color.WHITE);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton printButton = new JButton("Print Bill");
        printButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        printButton.addActionListener(e -> printReceipt());

        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(printButton);
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void printReceipt() {
        try {
            boolean printed = receiptArea.print();
            if (printed) {
                JOptionPane.showMessageDialog(
                        this,
                        "Bill sent to printer successfully.",
                        "Print Successful",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to print bill: " + ex.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
