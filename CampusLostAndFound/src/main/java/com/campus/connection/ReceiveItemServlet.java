
package com.campus.connection;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ReceiveItemServlet extends HttpServlet {

    String driver, url, username, password;

    @Override
    public void init() throws ServletException {

        driver = getServletContext().getInitParameter("driver");
        url = getServletContext().getInitParameter("URL");
        username = getServletContext().getInitParameter("Username");
        password = getServletContext().getInitParameter("Password");

        try {
            Class.forName(driver);
            System.out.println("ReceiveItemServlet: Driver Loaded");

        } catch (ClassNotFoundException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);

        // STAFF SESSION CHECK
        if (session == null ||
            session.getAttribute("staffId") == null) {

            showMessage(out, "Please Login as Office Staff.");
            return;
        }

        int staffId = (Integer) session.getAttribute("staffId");

        // GET FORM DATA
        String foundIdValue = req.getParameter("foundId");
        String receivedLocation = req.getParameter("receivedLocation");
        String itemCondition = req.getParameter("itemCondition");
        String remarks = req.getParameter("remarks");

        if (foundIdValue == null ||
            receivedLocation == null ||
            itemCondition == null ||
            foundIdValue.trim().isEmpty() ||
            receivedLocation.trim().isEmpty() ||
            itemCondition.trim().isEmpty()) {

            showMessage(out, "Please fill all required fields.");
            return;
        }

        int foundId;

        try {
            foundId = Integer.parseInt(foundIdValue);

        } catch (NumberFormatException e) {
            showMessage(out, "Invalid Found Item ID.");
            return;
        }

        String receiptNumber = "CAMPUS-" + System.currentTimeMillis();

        try (Connection con =
                DriverManager.getConnection(url, username, password)) {

            con.setAutoCommit(false);

            // CHECK FOUND ITEM
            String checkQuery =
                "SELECT user_id FROM found_items WHERE found_id=?";

            int submittedBy = 0;

            try (PreparedStatement ps = con.prepareStatement(checkQuery)) {

                ps.setInt(1, foundId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        con.rollback();
                        showMessage(out, "Found Item ID does not exist.");
                        return;
                    }

                    submittedBy = rs.getInt("user_id");
                }
            }

            // CHECK DUPLICATE RECEIPT
            String duplicateQuery =
                "SELECT receipt_id FROM office_receipts WHERE found_id=?";

            try (PreparedStatement ps = con.prepareStatement(duplicateQuery)) {

                ps.setInt(1, foundId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        con.rollback();
                        showMessage(out,
                            "Receipt already generated for this item.");
                        return;
                    }
                }
            }

            // INSERT RECEIPT
            String insertQuery =
                "INSERT INTO office_receipts " +
                "(receipt_number, found_id, submitted_by, received_by, " +
                "received_location, item_condition, remarks) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

            int receiptId = 0;

            try (PreparedStatement ps = con.prepareStatement(
                    insertQuery, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, receiptNumber);
                ps.setInt(2, foundId);
                ps.setInt(3, submittedBy);
                ps.setInt(4, staffId);
                ps.setString(5, receivedLocation);
                ps.setString(6, itemCondition);
                ps.setString(7, remarks == null ? "" : remarks);

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (keys.next()) {
                        receiptId = keys.getInt(1);
                    }
                }
            }

            if (receiptId == 0) {

                con.rollback();
                showMessage(out, "Receipt generation failed.");
                return;
            }

            // UPDATE FOUND ITEM STATUS
            String updateQuery =
                "UPDATE found_items SET status=? WHERE found_id=?";

            try (PreparedStatement ps = con.prepareStatement(updateQuery)) {

                ps.setString(1, "RECEIVED");
                ps.setInt(2, foundId);

                ps.executeUpdate();
            }

            con.commit();

            showSuccess(out, receiptNumber, receiptId);

        } catch (SQLException e) {

            e.printStackTrace();

            showMessage(out, "Database Error: " + e.getMessage());
        }
    }

    // SUCCESS PAGE
    public void showSuccess(PrintWriter out,
                            String receiptNumber,
                            int receiptId) {

        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Receipt Generated</title>");

        out.println("<style>");
        out.println("body{font-family:Arial;background:#f2f5f8;");
        out.println("display:flex;justify-content:center;align-items:center;");
        out.println("min-height:100vh;}");
        out.println(".box{background:white;padding:40px;border-radius:12px;");
        out.println("text-align:center;box-shadow:0 4px 15px #ddd;}");
        out.println("h2{color:green;}");
        out.println("p{font-size:17px;color:#333;}");
        out.println("a{display:inline-block;background:#078b83;color:white;");
        out.println("padding:12px 20px;text-decoration:none;border-radius:6px;}");
        out.println("</style></head><body>");

        out.println("<div class='box'>");
        out.println("<h2>Item Received Successfully!</h2>");
        out.println("<p>Receipt ID: " + receiptId + "</p>");
        out.println("<p>Receipt Number: " + receiptNumber + "</p>");
        out.println("<a href='ReceiveItem.html'>Receive Another Item</a>");
        out.println("<br><br>");
        out.println("<a href='OfficeStaffDashboard.html'>Back to Dashboard</a>");
        out.println("</div></body></html>");
    }

    // ERROR PAGE
    public void showMessage(PrintWriter out, String message) {

        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Receive Item</title></head>");

        out.println("<body style='font-family:Arial;text-align:center;");
        out.println("padding:50px;background:#f2f5f8;'>");

        out.println("<h2 style='color:red;'>Operation Failed</h2>");
        out.println("<p>" + message + "</p>");
        out.println("<a href='ReceiveItem.html'>Go Back</a>");

        out.println("</body></html>");
    }

    @Override
    public void destroy() {

        driver = null;
        url = null;
        username = null;
        password = null;

        System.out.println("ReceiveItemServlet Destroyed");
    }
}
