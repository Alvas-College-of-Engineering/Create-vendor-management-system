package com.vms.servlet;

import com.vms.dao.VendorTransactionDao;
import com.vms.model.VendorTransaction;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

public class TransactionServlet extends HttpServlet {
    private final VendorTransactionDao transactionDao = new VendorTransactionDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int vendorId = parseInt(request.getParameter("vendorId"), "vendorId");
        VendorTransaction transaction = transactionFrom(request, vendorId);
        try {
            transactionDao.addTransaction(transaction);
            response.sendRedirect(request.getContextPath() + "/dashboard?vendorId=" + vendorId);
        } catch (SQLException ex) {
            throw new ServletException("Failed to add transaction", ex);
        }
    }

    private VendorTransaction transactionFrom(HttpServletRequest request, int vendorId) throws ServletException {
        String transactionType = required(request, "transactionType");
        BigDecimal amount = parseDecimal(request.getParameter("amount"), "amount");
        LocalDate transactionDate = parseDateOrToday(request.getParameter("transactionDate"), "transactionDate");
        String notes = optional(request, "notes");
        return new VendorTransaction(vendorId, transactionType, amount, transactionDate, notes);
    }

    private String required(HttpServletRequest request, String name) throws ServletException {
        String value = request.getParameter(name);
        if (value == null || value.trim().isEmpty()) {
            throw new ServletException("Missing required field: " + name);
        }
        return value.trim();
    }

    private String optional(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? null : value.trim();
    }

    private int parseInt(String raw, String fieldName) throws ServletException {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new ServletException("Invalid integer for field: " + fieldName, ex);
        }
    }

    private BigDecimal parseDecimal(String raw, String fieldName) throws ServletException {
        try {
            return new BigDecimal(raw);
        } catch (NumberFormatException ex) {
            throw new ServletException("Invalid decimal for field: " + fieldName, ex);
        }
    }

    private LocalDate parseDateOrToday(String raw, String fieldName) throws ServletException {
        if (raw == null || raw.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(raw);
        } catch (Exception ex) {
            throw new ServletException("Invalid date for field: " + fieldName, ex);
        }
    }
}
