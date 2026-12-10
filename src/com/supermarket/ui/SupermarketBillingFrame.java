package com.supermarket.ui;

import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;
import com.supermarket.model.Product;
import com.supermarket.service.BillingService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Main Swing window for the Supermarket Billing System.
 */
public class SupermarketBillingFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient BillingService billingService;
    private boolean isRefreshingProducts;

    // Product catalog widgets
    private JTable productsTable;
    private DefaultTableModel productsTableModel;

    // Product selection & quantity widgets
    private JComboBox<Product> productComboBox;
    private JLabel selectedPriceLabel;
    private JLabel selectedStockLabel;
    private JTextField quantityField;
    private JButton addProductButton;

    // Current billing table widgets
    private JTable billTable;
    private DefaultTableModel billTableModel;
    private JLabel billStatusLabel;
    private JLabel grandTotalLabel;

    // Action buttons
    private JButton removeItemButton;
    private JButton clearBillButton;
    private JButton generateBillButton;
    private JButton printBillButton;
    private JButton newBillButton;

    public SupermarketBillingFrame() {
        this.billingService = new BillingService();

        initWindow();
        initComponents();
        refreshProductsDisplay();
        refreshBillDisplay();
    }

    private void initWindow() {
        setTitle("Supermarket Billing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(920, 580));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void initComponents() {
        // Top header banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(30, 64, 115));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel titleLabel = new JLabel("Supermarket Billing System");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        billStatusLabel = new JLabel("Current Bill: Draft");
        billStatusLabel.setForeground(new Color(219, 234, 254));
        billStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        headerPanel.add(billStatusLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Main split area: Left = Available Products, Right = Selection + Billing Table
        JPanel leftPanel = buildProductsPanel();
        JPanel rightPanel = buildBillingPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(420);
        splitPane.setResizeWeight(0.40);
        splitPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel buildProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Available Products",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14)));

        String[] columns = {"ID", "Product Name", "Price ($)", "Stock"};
        productsTableModel = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productsTable = new JTable(productsTableModel);
        productsTable.setRowHeight(26);
        productsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productsTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        // Column widths and alignment
        productsTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        productsTable.getColumnModel().getColumn(1).setPreferredWidth(195);
        productsTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        productsTable.getColumnModel().getColumn(3).setPreferredWidth(65);

        DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer();
        rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);
        productsTable.getColumnModel().getColumn(0).setCellRenderer(rightAlign);
        productsTable.getColumnModel().getColumn(2).setCellRenderer(rightAlign);
        productsTable.getColumnModel().getColumn(3).setCellRenderer(rightAlign);

        // Clicking a row in Available Products syncs the dropdown selection
        productsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !isRefreshingProducts) {
                int selectedRow = productsTable.getSelectedRow();
                if (selectedRow >= 0 && selectedRow < productComboBox.getItemCount()) {
                    productComboBox.setSelectedIndex(selectedRow);
                }
            }
        });

        panel.add(new JScrollPane(productsTable), BorderLayout.CENTER);

        JLabel hintLabel = new JLabel("Tip: Click any product row or choose from the dropdown.");
        hintLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        hintLabel.setForeground(new Color(71, 85, 105));
        hintLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 4, 4));
        panel.add(hintLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildBillingPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 10));

        // 1. Product selection & quantity input
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Product Selection",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Select Product:"), gbc);

        productComboBox = new JComboBox<>();
        productComboBox.addActionListener(e -> updateSelectedProductDetails());
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        formPanel.add(productComboBox, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Unit Price:"), gbc);

        selectedPriceLabel = new JLabel("$0.00");
        selectedPriceLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formPanel.add(selectedPriceLabel, gbc);

        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Available Stock:"), gbc);

        selectedStockLabel = new JLabel("0");
        selectedStockLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formPanel.add(selectedStockLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Quantity:"), gbc);

        quantityField = new JTextField("1", 10);
        quantityField.addActionListener(e -> handleAddProduct());
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        formPanel.add(quantityField, gbc);

        addProductButton = new JButton("Add Product");
        addProductButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        addProductButton.setFocusPainted(false);
        addProductButton.addActionListener(e -> handleAddProduct());
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 0.5;
        formPanel.add(addProductButton, gbc);

        panel.add(formPanel, BorderLayout.NORTH);

        // 2. Billing items JTable
        JPanel tablePanel = new JPanel(new BorderLayout(6, 6));
        tablePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Billing Items",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14)));

        String[] billColumns = {"Product ID", "Product Name", "Unit Price ($)", "Quantity", "Subtotal ($)"};
        billTableModel = new DefaultTableModel(billColumns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        billTable = new JTable(billTableModel);
        billTable.setRowHeight(26);
        billTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        billTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer();
        rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);
        billTable.getColumnModel().getColumn(0).setCellRenderer(rightAlign);
        billTable.getColumnModel().getColumn(2).setCellRenderer(rightAlign);
        billTable.getColumnModel().getColumn(3).setCellRenderer(rightAlign);
        billTable.getColumnModel().getColumn(4).setCellRenderer(rightAlign);

        billTable.getColumnModel().getColumn(0).setPreferredWidth(75);
        billTable.getColumnModel().getColumn(1).setPreferredWidth(210);
        billTable.getColumnModel().getColumn(2).setPreferredWidth(95);
        billTable.getColumnModel().getColumn(3).setPreferredWidth(75);
        billTable.getColumnModel().getColumn(4).setPreferredWidth(105);

        tablePanel.add(new JScrollPane(billTable), BorderLayout.CENTER);
        panel.add(tablePanel, BorderLayout.CENTER);

        // 3. Grand Total & Action Buttons
        JPanel footerPanel = new JPanel(new BorderLayout(8, 8));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.setBackground(new Color(241, 245, 249));
        totalPanel.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        grandTotalLabel = new JLabel("Grand Total: $0.00");
        grandTotalLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        grandTotalLabel.setForeground(new Color(15, 23, 42));
        grandTotalLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        totalPanel.add(grandTotalLabel);
        footerPanel.add(totalPanel, BorderLayout.NORTH);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));

        removeItemButton = new JButton("Remove Selected");
        removeItemButton.addActionListener(e -> handleRemoveSelectedItem());

        clearBillButton = new JButton("Clear Bill");
        clearBillButton.addActionListener(e -> handleClearBill());

        generateBillButton = new JButton("Generate Bill");
        generateBillButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        generateBillButton.setFocusPainted(false);
        generateBillButton.addActionListener(e -> handleGenerateBill());

        printBillButton = new JButton("Print / Preview Bill");
        printBillButton.addActionListener(e -> handlePrintPreviewBill());

        newBillButton = new JButton("New Bill");
        newBillButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        newBillButton.addActionListener(e -> handleNewBill());

        actionsPanel.add(removeItemButton);
        actionsPanel.add(clearBillButton);
        actionsPanel.add(generateBillButton);
        actionsPanel.add(printBillButton);
        actionsPanel.add(newBillButton);

        footerPanel.add(actionsPanel, BorderLayout.SOUTH);
        panel.add(footerPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshProductsDisplay() {
        isRefreshingProducts = true;
        try {
            int previousSelection = productComboBox.getSelectedIndex();
            List<Product> products = billingService.getProducts();

            productsTableModel.setRowCount(0);
            productComboBox.removeAllItems();

            for (Product product : products) {
                productsTableModel.addRow(new Object[]{
                    product.getProductId(),
                    product.getProductName(),
                    String.format("%.2f", product.getPrice()),
                    product.getStockQuantity()
                });
                productComboBox.addItem(product);
            }

            if (previousSelection >= 0 && previousSelection < productComboBox.getItemCount()) {
                productComboBox.setSelectedIndex(previousSelection);
            } else if (productComboBox.getItemCount() > 0) {
                productComboBox.setSelectedIndex(0);
            }
            updateSelectedProductDetails();
        } finally {
            isRefreshingProducts = false;
        }
    }

    private void updateSelectedProductDetails() {
        Product selected = (Product) productComboBox.getSelectedItem();
        if (selected == null) {
            selectedPriceLabel.setText("$0.00");
            selectedStockLabel.setText("0");
            return;
        }
        selectedPriceLabel.setText(String.format("$%.2f", selected.getPrice()));
        selectedStockLabel.setText(String.valueOf(selected.getStockQuantity()));
    }

    private void handleAddProduct() {
        Product selectedProduct = (Product) productComboBox.getSelectedItem();
        if (selectedProduct == null) {
            showError("No Product Selected", "Please select a product from the list.");
            return;
        }

        String rawQuantity = quantityField.getText().trim();
        int quantity;
        try {
            quantity = Integer.parseInt(rawQuantity);
        } catch (NumberFormatException ex) {
            showError("Invalid Quantity", "Please enter a valid whole number for quantity.");
            quantityField.requestFocusInWindow();
            quantityField.selectAll();
            return;
        }

        try {
            billingService.addItemToBill(selectedProduct, quantity);
            refreshBillDisplay();
            quantityField.setText("1");
            quantityField.requestFocusInWindow();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError("Cannot Add Product", ex.getMessage());
        }
    }

    private void handleRemoveSelectedItem() {
        int selectedRow = billTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("No Item Selected", "Please select an item row in the billing table to remove.");
            return;
        }

        try {
            billingService.removeItemAt(selectedRow);
            refreshBillDisplay();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError("Remove Failed", ex.getMessage());
        }
    }

    private void handleClearBill() {
        if (billingService.isBillEmpty()) {
            showError("Empty Bill", "The billing table is already empty.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to clear all items from the current bill?",
                "Confirm Clear Bill",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            billingService.clearCurrentBill();
            refreshBillDisplay();
        }
    }

    private void handleGenerateBill() {
        if (billingService.isBillEmpty()) {
            showError("Empty Bill", "Please add at least one product before generating a bill.");
            return;
        }

        try {
            Bill completedBill = billingService.generateBill();
            refreshProductsDisplay(); // Refresh stock after successful bill
            refreshBillDisplay();

            JOptionPane.showMessageDialog(
                    this,
                    String.format("Bill generated successfully!\nBill Number: %s\nGrand Total: $%.2f",
                            completedBill.getBillNumber(), completedBill.getTotalAmount()),
                    "Bill Generated",
                    JOptionPane.INFORMATION_MESSAGE);

            openBillPreviewDialog("Final Bill - " + completedBill.getBillNumber());
        } catch (IllegalStateException ex) {
            showError("Cannot Generate Bill", ex.getMessage());
        }
    }

    private void handlePrintPreviewBill() {
        if (billingService.isBillEmpty() && !billingService.isCurrentBillCompleted()) {
            showError("Empty Bill", "Add at least one item to preview or print a bill.");
            return;
        }
        String dialogTitle = billingService.isCurrentBillCompleted()
                ? "Final Bill - " + billingService.getLastCompletedBill().getBillNumber()
                : "Bill Preview (Draft)";
        openBillPreviewDialog(dialogTitle);
    }

    private void handleNewBill() {
        if (!billingService.isBillEmpty() && !billingService.isCurrentBillCompleted()) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "The current bill has not been generated yet. Start a new bill anyway?",
                    "Cancel Current Bill",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        billingService.startNewBill();
        refreshBillDisplay();
        refreshProductsDisplay();
        quantityField.setText("1");
        quantityField.requestFocusInWindow();
    }

    private void openBillPreviewDialog(String title) {
        String receiptText = billingService.formatBillText();
        BillPreviewDialog dialog = new BillPreviewDialog(this, title, receiptText);
        dialog.setVisible(true);
    }

    private void refreshBillDisplay() {
        billTableModel.setRowCount(0);
        for (BillItem item : billingService.getCurrentItems()) {
            billTableModel.addRow(new Object[]{
                item.getProductId(),
                item.getProductName(),
                String.format("%.2f", item.getUnitPrice()),
                item.getQuantity(),
                String.format("%.2f", item.getSubtotal())
            });
        }

        grandTotalLabel.setText(String.format("Grand Total: $%.2f", billingService.getGrandTotal()));

        boolean isCompleted = billingService.isCurrentBillCompleted();
        boolean hasItems = !billingService.isBillEmpty();

        if (isCompleted) {
            billStatusLabel.setText("Completed: " + billingService.getLastCompletedBill().getBillNumber());
        } else {
            billStatusLabel.setText("Current Bill: Draft");
        }

        addProductButton.setEnabled(!isCompleted);
        quantityField.setEnabled(!isCompleted);
        productComboBox.setEnabled(!isCompleted);
        removeItemButton.setEnabled(!isCompleted && hasItems);
        clearBillButton.setEnabled(!isCompleted && hasItems);
        generateBillButton.setEnabled(!isCompleted && hasItems);
        printBillButton.setEnabled(hasItems || isCompleted);
        newBillButton.setEnabled(true);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
