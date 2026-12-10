package com.supermarket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a completed customer bill with a unique bill number,
 * timestamp, line items, and grand total.
 */
public class Bill {

    private final String billNumber;
    private final LocalDateTime billDate;
    private final BigDecimal totalAmount;
    private final ArrayList<BillItem> items;

    public Bill(String billNumber, LocalDateTime billDate, BigDecimal totalAmount, List<BillItem> items) {
        this.billNumber = billNumber;
        this.billDate = billDate;
        this.totalAmount = totalAmount;
        this.items = new ArrayList<>(items);
    }

    public String getBillNumber() {
        return billNumber;
    }

    public LocalDateTime getBillDate() {
        return billDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public List<BillItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
