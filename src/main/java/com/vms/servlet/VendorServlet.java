package com.vms.servlet;

import com.vms.dao.VendorDao;
import com.vms.model.Vendor;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

public class VendorServlet extends HttpServlet {
    private final VendorDao vendorDao = new VendorDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            int vendorId;
            if ("update".equalsIgnoreCase(action)) {
                Vendor vendor = vendorFrom(request);
                vendor.setId(parseInt(request.getParameter("id"), "id"));
                vendorDao.updateVendor(vendor);
                vendorId = vendor.getId();
            } else {
                vendorId = vendorDao.createVendor(vendorFrom(request));
            }
            response.sendRedirect(request.getContextPath() + "/dashboard?vendorId=" + vendorId);
        } catch (SQLException ex) {
            throw new ServletException("Failed to save vendor", ex);
        }
    }

    private Vendor vendorFrom(HttpServletRequest request) throws ServletException {
        String name = required(request, "name");
        String contactPerson = optional(request, "contactPerson");
        String email = optional(request, "email");
        String phone = optional(request, "phone");
        String address = optional(request, "address");
        return new Vendor(name, contactPerson, email, phone, address);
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
}
