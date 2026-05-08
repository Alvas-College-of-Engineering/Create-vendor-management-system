<%@ page import="com.vms.model.Supply" %>
<%@ page import="com.vms.model.Vendor" %>
<%@ page import="com.vms.model.VendorSummary" %>
<%@ page import="com.vms.model.VendorTransaction" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%
    List<Vendor> vendors = (List<Vendor>) request.getAttribute("vendors");
    Vendor selectedVendor = (Vendor) request.getAttribute("selectedVendor");
    List<Supply> supplies = (List<Supply>) request.getAttribute("supplies");
    List<VendorTransaction> transactions = (List<VendorTransaction>) request.getAttribute("transactions");
    VendorSummary summary = (VendorSummary) request.getAttribute("summary");

    if (vendors == null) vendors = Collections.emptyList();
    if (supplies == null) supplies = Collections.emptyList();
    if (transactions == null) transactions = Collections.emptyList();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Vendor Management System</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 24px;
            color: #1f2937;
            background: #f9fafb;
        }
        h1, h2, h3 {
            margin-bottom: 10px;
        }
        .grid {
            display: grid;
            grid-template-columns: 1fr 2fr;
            gap: 20px;
        }
        .card {
            background: #fff;
            border: 1px solid #e5e7eb;
            border-radius: 8px;
            padding: 16px;
            box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
        }
        table {
            width: 100%;
            border-collapse: collapse;
        }
        th, td {
            padding: 10px;
            border-bottom: 1px solid #e5e7eb;
            text-align: left;
            vertical-align: top;
        }
        th {
            background: #f3f4f6;
            font-weight: 600;
        }
        form {
            margin-top: 12px;
        }
        input, textarea, select, button {
            width: 100%;
            padding: 8px;
            margin-bottom: 10px;
            border: 1px solid #d1d5db;
            border-radius: 6px;
            box-sizing: border-box;
        }
        button {
            background: #2563eb;
            color: white;
            border: none;
            cursor: pointer;
        }
        button:hover {
            background: #1d4ed8;
        }
        .summary {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 12px;
            margin-bottom: 12px;
        }
        .summary div {
            background: #f8fafc;
            border: 1px solid #e2e8f0;
            border-radius: 6px;
            padding: 10px;
        }
        .empty {
            color: #6b7280;
            font-style: italic;
        }
        .actions a {
            text-decoration: none;
            color: #1d4ed8;
        }
    </style>
</head>
<body>
<h1>Vendor Management System</h1>

<div class="grid">
    <div class="card">
        <h2>Vendors</h2>
        <% if (vendors.isEmpty()) { %>
        <p class="empty">No vendors available. Add a vendor to begin.</p>
        <% } else { %>
        <table>
            <thead>
            <tr>
                <th>Name</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <% for (Vendor vendor : vendors) { %>
            <tr>
                <td><%= vendor.getName() %></td>
                <td class="actions"><a href="<%= request.getContextPath() %>/dashboard?vendorId=<%= vendor.getId() %>">View</a></td>
            </tr>
            <% } %>
            </tbody>
        </table>
        <% } %>

        <h3>Add Vendor</h3>
        <form method="post" action="<%= request.getContextPath() %>/vendors">
            <input type="hidden" name="action" value="create">
            <input type="text" name="name" placeholder="Vendor name" required>
            <input type="text" name="contactPerson" placeholder="Contact person">
            <input type="email" name="email" placeholder="Email">
            <input type="text" name="phone" placeholder="Phone">
            <textarea name="address" placeholder="Address"></textarea>
            <button type="submit">Create Vendor</button>
        </form>

        <% if (selectedVendor != null) { %>
        <h3>Update Selected Vendor</h3>
        <form method="post" action="<%= request.getContextPath() %>/vendors">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="id" value="<%= selectedVendor.getId() %>">
            <input type="text" name="name" value="<%= selectedVendor.getName() %>" required>
            <input type="text" name="contactPerson" value="<%= selectedVendor.getContactPerson() == null ? "" : selectedVendor.getContactPerson() %>">
            <input type="email" name="email" value="<%= selectedVendor.getEmail() == null ? "" : selectedVendor.getEmail() %>">
            <input type="text" name="phone" value="<%= selectedVendor.getPhone() == null ? "" : selectedVendor.getPhone() %>">
            <textarea name="address"><%= selectedVendor.getAddress() == null ? "" : selectedVendor.getAddress() %></textarea>
            <button type="submit">Update Vendor</button>
        </form>
        <% } %>
    </div>

    <div class="card">
        <% if (selectedVendor == null) { %>
        <p class="empty">Select or create a vendor to view details.</p>
        <% } else { %>
        <h2>Vendor Details: <%= selectedVendor.getName() %></h2>
        <p>
            Contact: <%= selectedVendor.getContactPerson() == null ? "-" : selectedVendor.getContactPerson() %> |
            Email: <%= selectedVendor.getEmail() == null ? "-" : selectedVendor.getEmail() %> |
            Phone: <%= selectedVendor.getPhone() == null ? "-" : selectedVendor.getPhone() %>
        </p>
        <p>Address: <%= selectedVendor.getAddress() == null ? "-" : selectedVendor.getAddress() %></p>

        <% if (summary != null) { %>
        <div class="summary">
            <div>
                <strong>Total Supply Value</strong>
                <div><%= summary.getTotalSupplyValue() %></div>
            </div>
            <div>
                <strong>Total Transactions</strong>
                <div><%= summary.getTotalTransactionAmount() %></div>
            </div>
        </div>
        <% } %>

        <h3>Record Supply</h3>
        <form method="post" action="<%= request.getContextPath() %>/supplies">
            <input type="hidden" name="vendorId" value="<%= selectedVendor.getId() %>">
            <input type="text" name="itemName" placeholder="Item name" required>
            <input type="number" min="1" name="quantity" placeholder="Quantity" required>
            <input type="number" min="0" step="0.01" name="unitPrice" placeholder="Unit price" required>
            <input type="date" name="supplyDate">
            <button type="submit">Add Supply</button>
        </form>

        <h3>Record Transaction</h3>
        <form method="post" action="<%= request.getContextPath() %>/transactions">
            <input type="hidden" name="vendorId" value="<%= selectedVendor.getId() %>">
            <select name="transactionType" required>
                <option value="">Select transaction type</option>
                <option value="Payment">Payment</option>
                <option value="Invoice">Invoice</option>
                <option value="Refund">Refund</option>
                <option value="Credit">Credit</option>
            </select>
            <input type="number" min="0" step="0.01" name="amount" placeholder="Amount" required>
            <input type="date" name="transactionDate">
            <textarea name="notes" placeholder="Notes"></textarea>
            <button type="submit">Add Transaction</button>
        </form>

        <h3>Supply History</h3>
        <% if (supplies.isEmpty()) { %>
        <p class="empty">No supply records yet.</p>
        <% } else { %>
        <table>
            <thead>
            <tr>
                <th>Date</th>
                <th>Item</th>
                <th>Quantity</th>
                <th>Unit Price</th>
            </tr>
            </thead>
            <tbody>
            <% for (Supply supply : supplies) { %>
            <tr>
                <td><%= supply.getSupplyDate() %></td>
                <td><%= supply.getItemName() %></td>
                <td><%= supply.getQuantity() %></td>
                <td><%= supply.getUnitPrice() %></td>
            </tr>
            <% } %>
            </tbody>
        </table>
        <% } %>

        <h3>Transaction History</h3>
        <% if (transactions.isEmpty()) { %>
        <p class="empty">No transactions yet.</p>
        <% } else { %>
        <table>
            <thead>
            <tr>
                <th>Date</th>
                <th>Type</th>
                <th>Amount</th>
                <th>Notes</th>
            </tr>
            </thead>
            <tbody>
            <% for (VendorTransaction transaction : transactions) { %>
            <tr>
                <td><%= transaction.getTransactionDate() %></td>
                <td><%= transaction.getTransactionType() %></td>
                <td><%= transaction.getAmount() %></td>
                <td><%= transaction.getNotes() == null ? "-" : transaction.getNotes() %></td>
            </tr>
            <% } %>
            </tbody>
        </table>
        <% } %>
        <% } %>
    </div>
</div>
</body>
</html>
