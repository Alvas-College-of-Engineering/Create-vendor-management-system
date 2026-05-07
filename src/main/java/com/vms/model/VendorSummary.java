package com.vms.model;

import java.math.BigDecimal;

public class VendorSummary {
    private final Vendor vendor;
    private final BigDecimal totalSupplyValue;
    private final BigDecimal totalTransactionAmount;

    public VendorSummary(Vendor vendor, BigDecimal totalSupplyValue, BigDecimal totalTransactionAmount) {
        this.vendor = vendor;
        this.totalSupplyValue = totalSupplyValue;
        this.totalTransactionAmount = totalTransactionAmount;
    }

    public Vendor getVendor() {
        return vendor;
    }

    public BigDecimal getTotalSupplyValue() {
        return totalSupplyValue;
    }

    public BigDecimal getTotalTransactionAmount() {
        return totalTransactionAmount;
    }
}
