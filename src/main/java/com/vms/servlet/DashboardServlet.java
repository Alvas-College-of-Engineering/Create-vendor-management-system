package com.vms.servlet;

import com.vms.dao.SupplyDao;
import com.vms.dao.VendorDao;
import com.vms.dao.VendorTransactionDao;
import com.vms.model.Supply;
import com.vms.model.Vendor;
import com.vms.model.VendorSummary;
import com.vms.model.VendorTransaction;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class DashboardServlet extends HttpServlet {
    private final VendorDao vendorDao = new VendorDao();
    private final SupplyDao supplyDao = new SupplyDao();
    private final VendorTransactionDao transactionDao = new VendorTransactionDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            List<Vendor> vendors = vendorDao.getAllVendors();
            Integer selectedVendorId = selectedVendorId(request, vendors);

            Vendor selectedVendor = null;
            List<Supply> supplies = Collections.emptyList();
            List<VendorTransaction> transactions = Collections.emptyList();
            VendorSummary vendorSummary = null;

            if (selectedVendorId != null) {
                selectedVendor = vendorDao.getVendorById(selectedVendorId);
                if (selectedVendor != null) {
                    supplies = supplyDao.getSuppliesByVendorId(selectedVendorId);
                    transactions = transactionDao.getTransactionsByVendorId(selectedVendorId);
                    BigDecimal totalSupplyValue = supplyDao.getTotalSupplyValueByVendorId(selectedVendorId);
                    BigDecimal totalTransactionAmount = transactionDao.getTotalTransactionsByVendorId(selectedVendorId);
                    vendorSummary = new VendorSummary(selectedVendor, totalSupplyValue, totalTransactionAmount);
                }
            }

            request.setAttribute("vendors", vendors);
            request.setAttribute("selectedVendor", selectedVendor);
            request.setAttribute("supplies", supplies);
            request.setAttribute("transactions", transactions);
            request.setAttribute("summary", vendorSummary);

            request.getRequestDispatcher("/WEB-INF/jsp/dashboard.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Failed to load dashboard", ex);
        }
    }

    private Integer selectedVendorId(HttpServletRequest request, List<Vendor> vendors) {
        String vendorId = request.getParameter("vendorId");
        if (vendorId == null || vendorId.isBlank()) {
            return vendors.isEmpty() ? null : vendors.get(0).getId();
        }
        return Integer.parseInt(vendorId);
    }
}
