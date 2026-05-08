package com.vms.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class VendorTransaction {
    private int id;
    private int vendorId;
    private String transactionType;
    private BigDecimal amount;
    private LocalDate transactionDate;
    private String notes;

    public VendorTransaction() {
    }

    public VendorTransaction(int id,
                             int vendorId,
                             String transactionType,
                             BigDecimal amount,
                             LocalDate transactionDate,
                             String notes) {
        this.id = id;
        this.vendorId = vendorId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.notes = notes;
    }

    public VendorTransaction(int vendorId,
                             String transactionType,
                             BigDecimal amount,
                             LocalDate transactionDate,
                             String notes) {
        this(0, vendorId, transactionType, amount, transactionDate, notes);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getVendorId() {
        return vendorId;
    }

    public void setVendorId(int vendorId) {
        this.vendorId = vendorId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
