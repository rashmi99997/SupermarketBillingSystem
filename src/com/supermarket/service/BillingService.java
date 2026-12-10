package com.supermarket.service;

import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;
import com.supermarket.model.Product;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the offline product catalog, cart validation, stock updates,
 * subtotal and grand-total calculations, unique bill numbering,
 * and receipt formatting using Core Java collections.
 */
public class BillingService {

    private static final DateTimeFormatter RECEIPT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ArrayList<Product> productCatalog;
    private final ArrayList<BillItem> currentItems;
    private final ArrayList<Bill> completedBills;
    private int nextBillSequence = 1001;
    private Bill lastCompletedBill;

    public BillingService() {
        this.productCatalog = new ArrayList<>();
        this.currentItems = new ArrayList<>();
        this.completedBills = new ArrayList<>();
        initializeSampleProducts();
    }

    /**
     * Populates the in-memory supermarket catalog with 12 sample products.
     */
    private void initializeSampleProducts() {
        productCatalog.add(new Product(101, "Basmati Rice (5 kg)", new BigDecimal("14.50"), 40));
        productCatalog.add(new Product(102, "Whole Wheat Flour (5 kg)", new BigDecimal("8.75"), 35));
        productCatalog.add(new Product(103, "Sunflower Cooking Oil (1 L)", new BigDecimal("4.90"), 50));
        productCatalog.add(new Product(104, "Full Cream Milk (1 L)", new BigDecimal("2.20"), 80));
        productCatalog.add(new Product(105, "Whole Grain Bread (400 g)", new BigDecimal("2.50"), 60));
        productCatalog.add(new Product(106, "Farm Fresh Eggs (12 Pack)", new BigDecimal("4.25"), 45));
        productCatalog.add(new Product(107, "Granulated Sugar (1 kg)", new BigDecimal("1.95"), 70));
        productCatalog.add(new Product(108, "Arabica Ground Coffee (250 g)", new BigDecimal("6.80"), 30));
        productCatalog.add(new Product(109, "Tomato Ketchup (500 g)", new BigDecimal("3.40"), 25));
        productCatalog.add(new Product(110, "Bath Soap (Pack of 4)", new BigDecimal("5.60"), 55));
        productCatalog.add(new Product(111, "Organic Honey (500 g)", new BigDecimal("9.50"), 20));
        productCatalog.add(new Product(112, "Chocolate Chip Cookies (200 g)", new BigDecimal("2.99"), 100));
    }

    /**
     * Returns an unmodifiable view of the available product catalog.
     */
    public List<Product> getProducts() {
        return Collections.unmodifiableList(productCatalog);
    }

    /**
     * Validates quantity and stock, then adds the product to the current bill.
     * If the product already exists in the bill, combines the quantities.
     * Stock is checked here but not deducted until the bill is finalized.
     *
     * @param product  selected product
     * @param quantity quantity entered by user
     */
    public void addItemToBill(Product product, int quantity) {
        if (lastCompletedBill != null) {
            throw new IllegalStateException(
                    "This bill has already been completed. Click 'New Bill' for the next customer.");
        }
        if (product == null) {
            throw new IllegalArgumentException("Please select a product.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (product.getStockQuantity() <= 0) {
            throw new IllegalArgumentException(
                    product.getProductName() + " is currently out of stock.");
        }

        BillItem existingItem = findCartItemByProductId(product.getProductId());
        int existingQuantity = (existingItem != null) ? existingItem.getQuantity() : 0;
        int combinedQuantity = existingQuantity + quantity;

        if (combinedQuantity > product.getStockQuantity()) {
            int remainingAllowed = product.getStockQuantity() - existingQuantity;
            throw new IllegalArgumentException(
                    String.format(
                            "Insufficient stock for %s. Available: %d, Already in bill: %d, Max you can add: %d.",
                            product.getProductName(),
                            product.getStockQuantity(),
                            existingQuantity,
                            Math.max(0, remainingAllowed)));
        }

        if (existingItem != null) {
            existingItem.setQuantity(combinedQuantity);
        } else {
            currentItems.add(new BillItem(
                    product.getProductId(),
                    product.getProductName(),
                    quantity,
                    product.getPrice()));
        }
    }

    /**
     * Removes an item at the given row index from the current bill.
     * Does not modify product stock.
     */
    public void removeItemAt(int index) {
        if (lastCompletedBill != null) {
            throw new IllegalStateException(
                    "Cannot modify a completed bill. Click 'New Bill' to start a new bill.");
        }
        if (index < 0 || index >= currentItems.size()) {
            throw new IllegalArgumentException("Please select a valid item to remove.");
        }
        currentItems.remove(index);
    }

    /**
     * Clears all items from the current unsaved bill without reducing stock.
     */
    public void clearCurrentBill() {
        if (lastCompletedBill != null) {
            throw new IllegalStateException(
                    "Cannot clear a completed bill. Click 'New Bill' to start a new bill.");
        }
        currentItems.clear();
    }

    /**
     * Resets the current bill state so the next customer can be billed.
     */
    public void startNewBill() {
        currentItems.clear();
        lastCompletedBill = null;
    }

    /**
     * Returns an unmodifiable view of the items in the current bill.
     */
    public List<BillItem> getCurrentItems() {
        return Collections.unmodifiableList(currentItems);
    }

    /**
     * Calculates and returns the grand total of the current bill.
     */
    public BigDecimal getGrandTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (BillItem item : currentItems) {
            total = total.add(item.getSubtotal());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isBillEmpty() {
        return currentItems.isEmpty();
    }

    public boolean isCurrentBillCompleted() {
        return lastCompletedBill != null;
    }

    public Bill getLastCompletedBill() {
        return lastCompletedBill;
    }

    public List<Bill> getCompletedBills() {
        return Collections.unmodifiableList(completedBills);
    }

    /**
     * Finalizes the current bill, assigns a unique bill number, deducts
     * product stock, and stores the completed bill in memory.
     *
     * @return the newly completed Bill
     */
    public Bill generateBill() {
        if (lastCompletedBill != null) {
            throw new IllegalStateException(
                    "This bill was already generated as " + lastCompletedBill.getBillNumber()
                    + ". Click 'New Bill' for the next customer.");
        }
        if (currentItems.isEmpty()) {
            throw new IllegalStateException("Please add at least one product before generating a bill.");
        }

        // Validate stock for all items before making any stock deductions
        for (BillItem item : currentItems) {
            Product product = findCatalogProductById(item.getProductId());
            if (product == null || item.getQuantity() > product.getStockQuantity()) {
                throw new IllegalStateException(
                        "Insufficient stock to complete bill for: " + item.getProductName());
            }
        }

        // Deduct stock only after all validations succeed
        for (BillItem item : currentItems) {
            Product product = findCatalogProductById(item.getProductId());
            product.reduceStock(item.getQuantity());
        }

        String billNumber = generateUniqueBillNumber();
        LocalDateTime now = LocalDateTime.now();
        BigDecimal grandTotal = getGrandTotal();

        ArrayList<BillItem> snapshotItems = new ArrayList<>();
        for (BillItem item : currentItems) {
            snapshotItems.add(new BillItem(
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice()));
        }

        Bill completed = new Bill(billNumber, now, grandTotal, snapshotItems);
        completedBills.add(completed);
        this.lastCompletedBill = completed;
        return completed;
    }

    /**
     * Builds a formatted receipt string containing bill number, date/time,
     * product names, quantities, unit prices, individual subtotals, and grand total.
     */
    public String formatBillText() {
        if (currentItems.isEmpty() && lastCompletedBill == null) {
            throw new IllegalStateException("No items in the bill to preview.");
        }

        List<BillItem> itemsToPrint = (lastCompletedBill != null)
                ? lastCompletedBill.getItems()
                : currentItems;
        BigDecimal grandTotal = (lastCompletedBill != null)
                ? lastCompletedBill.getTotalAmount()
                : getGrandTotal();

        String billNumberDisplay = (lastCompletedBill != null)
                ? lastCompletedBill.getBillNumber()
                : "DRAFT (Not Finalized)";
        LocalDateTime dateToShow = (lastCompletedBill != null)
                ? lastCompletedBill.getBillDate()
                : LocalDateTime.now();

        StringBuilder sb = new StringBuilder();
        String line = "============================================================";
        String thinLine = "------------------------------------------------------------";

        sb.append(line).append('\n');
        sb.append("                 SUPERMARKET BILLING SYSTEM                 ").append('\n');
        sb.append("                     CUSTOMER RECEIPT                       ").append('\n');
        sb.append(line).append('\n');
        sb.append(String.format("Bill No : %s%n", billNumberDisplay));
        sb.append(String.format("Date    : %s%n", dateToShow.format(RECEIPT_DATE_FORMAT)));
        sb.append(thinLine).append('\n');
        sb.append(String.format("%-24s %5s %12s %14s%n",
                "Product", "Qty", "Unit Price", "Subtotal"));
        sb.append(thinLine).append('\n');

        for (BillItem item : itemsToPrint) {
            String name = truncate(item.getProductName(), 24);
            sb.append(String.format("%-24s %5d %12s %14s%n",
                    name,
                    item.getQuantity(),
                    String.format("$%.2f", item.getUnitPrice()),
                    String.format("$%.2f", item.getSubtotal())));
        }

        sb.append(thinLine).append('\n');
        sb.append(String.format("%-43s %14s%n",
                "GRAND TOTAL:", String.format("$%.2f", grandTotal)));
        sb.append(line).append('\n');
        sb.append("             Thank you for shopping with us!                ").append('\n');
        sb.append(line).append('\n');

        return sb.toString();
    }

    private String generateUniqueBillNumber() {
        return String.format("BILL-%04d", nextBillSequence++);
    }

    private Product findCatalogProductById(int productId) {
        for (Product product : productCatalog) {
            if (product.getProductId() == productId) {
                return product;
            }
        }
        return null;
    }

    private BillItem findCartItemByProductId(int productId) {
        for (BillItem item : currentItems) {
            if (item.getProductId() == productId) {
                return item;
            }
        }
        return null;
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
