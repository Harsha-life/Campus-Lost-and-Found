package com.campus.connection;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ItemInventoryServlet extends HttpServlet {

    String driver, url, username, password;

    @Override
    public void init() throws ServletException {

        driver = getServletContext().getInitParameter("driver");
        url = getServletContext().getInitParameter("URL");
        username = getServletContext().getInitParameter("Username");
        password = getServletContext().getInitParameter("Password");

        try {
            Class.forName(driver);
            System.out.println("ItemInventoryServlet: Driver Loaded");

        } catch (ClassNotFoundException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);

        if (session == null ||
            session.getAttribute("staffId") == null) {

            resp.sendRedirect("login.html");
            return;
        }

        String query =
            "SELECT f.found_id, f.item_name, f.description, " +
            "f.found_location, f.found_date, f.status, " +
            "r.receipt_number, r.received_location, " +
            "r.item_condition, r.received_at, r.receipt_status " +
            "FROM found_items f " +
            "INNER JOIN office_receipts r " +
            "ON f.found_id = r.found_id " +
            "ORDER BY r.received_at DESC";

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Item Inventory | Campus+</title>");

        out.println("<style>");

        out.println("*{box-sizing:border-box;margin:0;padding:0;}");

        out.println("body{font-family:Arial;background:#f2f5f8;color:#263454;padding:30px;}");

        out.println(".container{max-width:1250px;margin:auto;}");

        out.println("h1{text-align:center;color:#087e83;margin-bottom:10px;}");

        out.println(".subtitle{text-align:center;color:#777;margin-bottom:30px;}");

        out.println(".table-box{background:white;padding:20px;border-radius:12px;");

        out.println("box-shadow:0 5px 18px rgba(0,0,0,0.06);overflow-x:auto;}");

        out.println("table{width:100%;border-collapse:collapse;min-width:1100px;}");

        out.println("th{background:#087e83;color:white;padding:14px;text-align:left;}");

        out.println("td{padding:13px;border-bottom:1px solid #ddd;font-size:13px;}");

        out.println("tr:hover{background:#f0faf8;}");

        out.println(".status{background:#d9f5e5;color:#16834a;padding:6px 10px;");

        out.println("border-radius:15px;font-weight:bold;}");

        out.println(".empty{text-align:center;padding:30px;color:#777;}");

        out.println(".back{display:block;width:220px;margin:30px auto;");

        out.println("background:#087e83;color:white;text-decoration:none;");

        out.println("text-align:center;padding:13px;border-radius:8px;}");

        out.println("</style>");
        out.println("</head>");

        out.println("<body>");

        out.println("<div class='container'>");

        out.println("<h1>📦 Item Inventory</h1>");

        out.println("<p class='subtitle'>Campus+ | Received Items Management</p>");

        out.println("<div class='table-box'>");

        out.println("<table>");

        out.println("<tr>");

        out.println("<th>Found ID</th>");
        out.println("<th>Item Name</th>");
        out.println("<th>Description</th>");
        out.println("<th>Found Location</th>");
        out.println("<th>Found Date</th>");
        out.println("<th>Receipt Number</th>");
        out.println("<th>Received Location</th>");
        out.println("<th>Condition</th>");
        out.println("<th>Received Date</th>");
        out.println("<th>Status</th>");

        out.println("</tr>");

        int total = 0;

        try (Connection con =
                DriverManager.getConnection(url, username, password);

             PreparedStatement ps = con.prepareStatement(query);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                total++;

                out.println("<tr>");

                out.println("<td>" + rs.getInt("found_id") + "</td>");

                out.println("<td>" + escape(rs.getString("item_name")) + "</td>");

                out.println("<td>" + escape(rs.getString("description")) + "</td>");

                out.println("<td>" + escape(rs.getString("found_location")) + "</td>");

                out.println("<td>" + rs.getDate("found_date") + "</td>");

                out.println("<td>" + escape(rs.getString("receipt_number")) + "</td>");

                out.println("<td>" + escape(rs.getString("received_location")) + "</td>");

                out.println("<td>" + escape(rs.getString("item_condition")) + "</td>");

                out.println("<td>" + rs.getTimestamp("received_at") + "</td>");

                out.println("<td><span class='status'>" +
                    escape(rs.getString("receipt_status")) +
                    "</span></td>");

                out.println("</tr>");
            }

        } catch (SQLException e) {

            e.printStackTrace();

            out.println("<tr><td colspan='10' class='empty'>");
            out.println("Database Error: " + escape(e.getMessage()));
            out.println("</td></tr>");
        }

        if (total == 0) {

            out.println("<tr>");
            out.println("<td colspan='10' class='empty'>");
            out.println("No Received Items Available.");
            out.println("</td>");
            out.println("</tr>");
        }

        out.println("</table>");

        out.println("<h3 style='margin-top:20px;color:#087e83;'>");
        out.println("Total Received Items: " + total);
        out.println("</h3>");

        out.println("</div>");

        out.println("<a class='back' href='OfficeStaffDashboard.html'>");
        out.println("Back to Staff Dashboard");
        out.println("</a>");

        out.println("</div>");

        out.println("</body>");
        out.println("</html>");
    }

    private String escape(String value) {

        if (value == null) {
            return "-";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    @Override
    public void destroy() {

        driver = null;
        url = null;
        username = null;
        password = null;

        System.out.println("ItemInventoryServlet Destroyed");
    }
}