# Supermarket Billing System (Core Java + Java Swing)

An offline desktop billing application built with **Core Java** and **Java Swing**, designed as a **Java with Ant** project for **Apache NetBeans**. It manages products and billing items in memory using `ArrayList` and standard Java classes without any external libraries or database setup.

---

## Project Structure

```text
SupermarketBillingSystem/
├── src/
│   └── com/supermarket/
│       ├── Main.java
│       ├── model/
│       │   ├── Product.java
│       │   ├── BillItem.java
│       │   └── Bill.java
│       ├── service/
│       │   └── BillingService.java
│       └── ui/
│           ├── SupermarketBillingFrame.java
│           └── BillPreviewDialog.java
├── nbproject/
│   ├── project.xml
│   └── project.properties
├── build.xml
├── manifest.mf
├── README.md
└── PROJECT_REPORT.md
```

---

## How to Open and Run in NetBeans

1. Open **Apache NetBeans**.
2. Click **File → Open Project...** (`Ctrl+Shift+O`).
3. Browse to and select the `SupermarketBillingSystem` folder, then click **Open Project**.
   - *(Alternative: If creating a brand-new project in NetBeans, select **File → New Project → Java with Ant → Java Project with Existing Sources**, add the `src` folder under Source Package Folders, and set Main Class to `com.supermarket.Main`.)*
4. Right-click **SupermarketBillingSystem** in the **Projects** pane and select **Clean and Build** (`Shift+F11`).
5. Click **Run Project** (`F6`), or right-click `Main.java` and choose **Run File**.

No database server, JDBC driver, or external JAR is required—the application runs completely offline.

---

## How to Run from Command Line (Optional)

From the `SupermarketBillingSystem` folder:

```powershell
mkdir build\classes -Force
javac -d build\classes src\com\supermarket\Main.java src\com\supermarket\model\*.java src\com\supermarket\service\*.java src\com\supermarket\ui\*.java
java -cp build\classes com.supermarket.Main
```

---

## Key Features

- **Product Catalog (`JTable` + Dropdown)**: Displays 12 preloaded supermarket products with ID, name, unit price, and available stock. Clicking a product row syncs the selection dropdown.
- **Quantity Validation**: Rejects empty, non-numeric, zero, or negative quantities, as well as quantities exceeding available stock.
- **Automatic Merging & Totals**: Adding the same product multiple times merges quantities in the billing table (respecting stock limits) and automatically recalculates subtotals and the grand total.
- **Safe Stock Updates**: Product stock is deducted only when **Generate Bill** succeeds; removing items or clicking **Clear Bill** leaves stock untouched.
- **Bill Generation, Preview & Printing**: Assigns a unique sequential bill number (`BILL-1001`, `BILL-1002`, ...) with timestamp, displays a formatted receipt preview, and supports printing via **Print Bill**.
- **New Bill Workflow**: Clicking **New Bill** resets the billing table and controls for the next customer without restarting the application.
