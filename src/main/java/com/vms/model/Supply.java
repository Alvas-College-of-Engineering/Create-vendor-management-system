package com.vms.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Supply {
    private int id;
    private int vendorId;
    private String itemName;
    private int quantity;
    private BigDecimal unitPrice;
    private LocalDate supplyDate;

    public Supply() {
    }

    public Supply(int id, int vendorId, String itemName, int quantity, BigDecimal unitPrice, LocalDate supplyDate) {
        this.id = id;
        this.vendorId = vendorId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.supplyDate = supplyDate;
    }

    public Supply(int vendorId, String itemName, int quantity, BigDecimal unitPrice, LocalDate supplyDate) {
        this(0, vendorId, itemName, quantity, unitPrice, supplyDate);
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

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public LocalDate getSupplyDate() {
        return supplyDate;
    }

    public void setSupplyDate(LocalDate supplyDate) {
        this.supplyDate = supplyDate;
    }
}
