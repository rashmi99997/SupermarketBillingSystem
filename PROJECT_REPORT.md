# Project Report: Supermarket Billing System

**Technology Stack:** Core Java & Java Swing (Offline Desktop Application)  
**IDE / Project Format:** Apache NetBeans (Java with Ant)

---

## 1. Introduction

The **Supermarket Billing System** is a desktop point-of-sale billing application developed entirely in **Core Java** and **Java Swing**. It enables store cashiers to view available inventory, select products, enter quantities, compute item subtotals and grand totals automatically, generate formatted customer bills with unique bill numbers, preview and print receipts, and serve consecutive customers smoothly without requiring any external database or network connection.

---

## 2. Problem Statement

Manual billing in small retail stores and supermarkets is slow, error-prone, and difficult to manage during busy hours. Calculating item subtotals and totals by hand often leads to arithmetic mistakes, inconsistent receipts, and inaccurate tracking of remaining product stock. Furthermore, many academic or small-scale deployments require a lightweight, self-contained solution that runs offline on a single workstation without installing or configuring external database servers or third-party dependencies.

---

## 3. Objectives

- Build a clean, intuitive **Java Swing** graphical user interface suitable for fast checkout billing.
- Manage product inventory and billing line items using **Core Java** classes and `ArrayList` collections.
- Automatically calculate each line item's subtotal (`price × quantity`) and the overall grand total whenever items are added, combined, removed, or cleared.
- Enforce strict input and stock validation (rejecting non-numeric, zero, negative, or out-of-stock quantities, and combining duplicate products safely).
- Deduct product stock only when a bill is finalized, ensuring cancelled or cleared bills never corrupt inventory counts.
- Generate a unique bill number (`BILL-1001`, `BILL-1002`, ...) and timestamp for every completed bill, with receipt preview and printing support.

---

## 4. Software and Hardware Requirements

### Software Requirements
- **Operating System:** Windows 10 / 11, macOS, or Linux
- **Java Development Kit (JDK):** JDK 17 or higher (verified with `javac 27.0.1.1`)
- **IDE:** Apache NetBeans (Java with Ant project support)
- **Libraries Used:** Standard JDK only (`java.awt`, `javax.swing`, `java.math`, `java.time`, `java.util`) — zero external JARs

### Hardware Requirements
- **Processor:** Dual-core CPU (Intel i3 / AMD Ryzen 3 or equivalent)
- **RAM:** 4 GB minimum (8 GB recommended for NetBeans IDE)
- **Storage:** 200 MB free disk space (for JDK, NetBeans project, and compiled classes)
- **Display:** 1024 × 768 resolution or higher (application window defaults to 1080 × 680)
- **Printer (Optional):** Any OS-configured printer or PDF printer for physical/PDF receipt output

---

## 5. System Design and Workflow

### Architecture Overview

The application follows a clean separation of concerns across three layers:

1. **Model Layer (`com.supermarket.model`)**
   - `Product`: Stores `productId`, `productName`, `price` (`BigDecimal`), and `stockQuantity`, plus `reduceStock(int)` validation.
   - `BillItem`: Stores `productId`, `productName`, `quantity`, `unitPrice`, and automatically recalculates `subtotal`.
   - `Bill`: Immutable record of a completed transaction containing `billNumber`, `billDate` (`LocalDateTime`), `totalAmount`, and a snapshot list of `BillItem`s.

2. **Service Layer (`com.supermarket.service`)**
   - `BillingService`: Maintains `ArrayList<Product>` (12 preloaded supermarket items), `ArrayList<BillItem>` (active cart), and `ArrayList<Bill>` (completed bills). Handles input/stock validation, item merging, grand total calculation, unique bill number generation, stock deduction on completion, and fixed-width receipt formatting.

3. **Presentation Layer (`com.supermarket.ui` & `com.supermarket.Main`)**
   - `Main`: Sets the system Look & Feel and launches `SupermarketBillingFrame` on the Swing Event Dispatch Thread (`SwingUtilities.invokeLater`).
   - `SupermarketBillingFrame`: Main split-pane interface displaying Available Products on the left and Product Selection, Billing Items `JTable`, Grand Total, and action controls on the right.
   - `BillPreviewDialog`: Modal dialog displaying the formatted receipt in a monospaced `JTextArea` with a **Print Bill** button (`receiptArea.print()`).

### Checkout Workflow

```text
[Select Product (Table Row or Dropdown)]
                  │
                  ▼
      [Enter Quantity & Click "Add Product"]
                  │
                  ├── Invalid / <= 0 / > Stock ──► [Show Error Dialog]
                  │
                  ▼
[Add or Merge Item in Billing JTable & Update Grand Total]
                  │
      ┌───────────┼───────────────┐
      ▼           ▼               ▼
[Remove Selected] [Clear Bill] [Generate Bill]
(Stock unchanged) (Stock unchanged) │
                                    ▼
                        [Validate & Deduct Stock]
                        [Assign Unique Bill No.]
                        [Show Bill Preview & Print]
                                    │
                                    ▼
                            [Click "New Bill"]
                        (Ready for Next Customer)
```

---

## 6. Features and Implementation

1. **Product Catalog Display**: Loads 12 sample supermarket products (`101`–`112`) into both a read-only `JTable` and a `JComboBox<Product>`. Clicking a row in the table automatically updates the dropdown and displays unit price and current stock.
2. **Quantity Validation & Merging**: `SupermarketBillingFrame.handleAddProduct()` validates integer parsing, while `BillingService.addItemToBill()` rejects `<= 0` quantities, out-of-stock items, and quantities exceeding stock. Adding an already-present product merges the quantities in the billing table while checking the combined quantity against stock.
3. **Automatic Subtotal & Grand Total Calculation**: `BillItem` computes `unitPrice × quantity` using `BigDecimal` rounded to 2 decimal places (`RoundingMode.HALF_UP`). `BillingService.getGrandTotal()` sums all item subtotals, and the GUI refreshes the **Grand Total** label on every add, remove, clear, and new-bill action.
4. **Remove Item & Clear Bill**: **Remove Selected** deletes the chosen row from the cart; **Clear Bill** prompts for confirmation and empties the cart. Neither operation alters product stock.
5. **Bill Generation & Stock Update**: **Generate Bill** verifies the bill is non-empty, validates stock, deducts stock from each `Product`, generates a sequential unique bill number (`BILL-1001`, `BILL-1002`, ...), refreshes the Available Products table, displays a confirmation dialog with the bill number, and opens `BillPreviewDialog`.
6. **Receipt Preview & Printing**: **Print / Preview Bill** opens `BillPreviewDialog`, which displays the bill number, date/time, product names, quantities, unit prices, individual subtotals, and grand total, and invokes Swing's built-in `JTextArea.print()` dialog via **Print Bill**.
7. **New Bill Cycle**: **New Bill** clears the completed bill state and re-enables product selection and billing controls for the next customer with updated stock quantities preserved.

---

## 7. Testing

### Compilation Check
- Compiled all Java source files (`Main.java`, `Product.java`, `BillItem.java`, `Bill.java`, `BillingService.java`, `SupermarketBillingFrame.java`, `BillPreviewDialog.java`) using `javac 27.0.1.1` with `-source 17 -target 17 -Xlint:all,-this-escape`.
- Result: **Passed with 0 errors** (only the standard JDK `javac` notice regarding `--release 17` vs `-source 17 -target 17` bootclasspath).

### Automated Functional & UI Component Verification
Executed an automated test harness (`FullVerificationTest`) against the compiled `build\classes` output:

| Test Case | Verified Behavior | Result |
|---|---|---|
| Empty bill rejection | `generateBill()` throws `IllegalStateException` when cart is empty | Passed |
| Quantity validation | Rejects `0` and negative quantities (`-5`) | Passed |
| Stock limit validation | Rejects single quantity and combined duplicate-item quantity exceeding stock | Passed |
| Item merge & subtotals | Adding the same product twice merges quantity (`2 + 1 = 3`) and updates subtotal (`$43.50`) and grand total (`$50.10`) | Passed |
| Clear bill safety | `clearCurrentBill()` resets cart and grand total to `$0.00` without reducing stock | Passed |
| Remove item safety | `removeItemAt(0)` removes selected item, updates grand total (`$11.00`), and leaves stock unchanged | Passed |
| Bill completion & stock | `generateBill()` assigns `BILL-1001`, deducts purchased stock, and prevents duplicate completion | Passed |
| Receipt formatting | Receipt text includes `BILL-1001`, product name, unit price (`$2.20`), subtotal, and grand total (`$11.00`) | Passed |
| New bill numbering | `startNewBill()` resets cart and subsequent `generateBill()` assigns `BILL-1002` | Passed |
| Swing UI components | `SupermarketBillingFrame` loads 12 products in `JTable` & `JComboBox`, updates table/total on `Add Product` and `Remove Selected` button clicks, and `BillPreviewDialog` initializes a `Printable` `JTextArea` | Passed |

*Note: Opening the project inside the Apache NetBeans desktop GUI and sending a receipt to a physical/OS printer dialog were not interactively triggered during automated CLI verification.*

---

## 8. Conclusion

The **Supermarket Billing System** meets all functional and technical objectives using pure **Core Java** and **Java Swing** with an `ArrayList`-backed architecture and zero external dependencies. The modular class structure (`model`, `service`, `ui`) makes the codebase easy to understand, demonstrate in a college practical, and open directly in Apache NetBeans as a Java with Ant project.
