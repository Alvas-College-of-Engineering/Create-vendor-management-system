package com.vms.servlet;

import com.vms.dao.SupplyDao;
import com.vms.model.Supply;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

public class SupplyServlet extends HttpServlet {
    private final SupplyDao supplyDao = new SupplyDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int vendorId = parseInt(request.getParameter("vendorId"), "vendorId");
        Supply supply = supplyFrom(request, vendorId);
        try {
            supplyDao.addSupply(supply);
            response.sendRedirect(request.getContextPath() + "/dashboard?vendorId=" + vendorId);
        } catch (SQLException ex) {
            throw new ServletException("Failed to add supply", ex);
        }
    }

    private Supply supplyFrom(HttpServletRequest request, int vendorId) throws ServletException {
        String itemName = required(request, "itemName");
        int quantity = parseInt(request.getParameter("quantity"), "quantity");
        BigDecimal unitPrice = parseDecimal(request.getParameter("unitPrice"), "unitPrice");
        LocalDate supplyDate = parseDateOrToday(request.getParameter("supplyDate"), "supplyDate");
        return new Supply(vendorId, itemName, quantity, unitPrice, supplyDate);
    }

    private String required(HttpServletRequest request, String name) throws ServletException {
        String value = request.getParameter(name);
        if (value == null || value.trim().isEmpty()) {
            throw new ServletException("Missing required field: " + name);
        }
        return value.trim();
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
