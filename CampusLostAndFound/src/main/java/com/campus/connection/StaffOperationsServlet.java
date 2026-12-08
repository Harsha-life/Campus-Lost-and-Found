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

public class StaffOperationsServlet extends HttpServlet {

    String driver;
    String url;
    String username;
    String password;

    // 1. INIT METHOD
    @Override
    public void init() throws ServletException {

        driver = getServletContext().getInitParameter("driver");
        url = getServletContext().getInitParameter("URL");
        username = getServletContext().getInitParameter("Username");
        password = getServletContext().getInitParameter("Password");

        try {
            Class.forName(driver);
            System.out.println("StaffOperationsServlet: MySQL Driver Loaded");

        } catch (ClassNotFoundException e) {
            throw new ServletException("MySQL Driver Not Found", e);
        }
    }

    // 2. DO POST METHOD
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);

        // CHECK STAFF SESSION
        if (session == null || session.getAttribute("staffId") == null) {
            showMessage(out, "Please Login as Office Staff.");
            return;
        }

        int staffId = (Integer) session.getAttribute("staffId");

        // GET FORM VALUES
        String action = req.getParameter("action");

        if (!"handover".equals(action)) {
            showMessage(out, "Invalid Operation.");
            return;
        }

        String claimsIdValue = req.getParameter("claimsId");
        String remarks = req.getParameter("remarks");

        if (claimsIdValue == null || claimsIdValue.trim().isEmpty()) {
            showMessage(out, "Please Enter Claim ID.");
            return;
        }

        int claimsId;

        try {
            claimsId = Integer.parseInt(claimsIdValue);

            if (claimsId <= 0) {
                showMessage(out, "Invalid Claim ID.");
                return;
            }

        } catch (NumberFormatException e) {
            showMessage(out, "Claim ID Must Be a Number.");
            return;
        }

        Connection con = null;

        try {

            // DATABASE CONNECTION
            con = DriverManager.getConnection(url, username, password);

            con.setAutoCommit(false);

            int userId = 0;
            int foundId = 0;
            int receiptId = 0;

            // 1. VERIFY APPROVED CLAIM
            String claimQuery =
                    "SELECT user_id, found_id FROM claims "
                    + "WHERE claims_id=? AND status='APPROVED'";

            try (PreparedStatement ps = con.prepareStatement(claimQuery)) {

                ps.setInt(1, claimsId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        con.rollback();

                        showMessage(out,
                                "Claim ID Not Found or Claim is Not Approved.");

                        return;
                    }

                    userId = rs.getInt("user_id");
                    foundId = rs.getInt("found_id");
                }
            }

            // 2. GET RECEIPT ID
            String receiptQuery =
                    "SELECT receipt_id FROM office_receipts WHERE found_id=?";

            try (PreparedStatement ps = con.prepareStatement(receiptQuery)) {

                ps.setInt(1, foundId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        con.rollback();

                        showMessage(out,
                                "Receiving Receipt Not Found for this Item.");

                        return;
                    }

                    receiptId = rs.getInt("receipt_id");
                }
            }

            // 3. CHECK DUPLICATE HANDOVER
            String duplicateQuery =
                    "SELECT handover_id FROM handover_records WHERE claims_id=?";

            try (PreparedStatement ps = con.prepareStatement(duplicateQuery)) {

                ps.setInt(1, claimsId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        con.rollback();

                        showMessage(out,
                                "Handover Already Completed for this Claim.");

                        return;
                    }
                }
            }

            // 4. INSERT HANDOVER RECORD
            String insertQuery =
                    "INSERT INTO handover_records "
                    + "(receipt_id, claims_id, handed_over_by, received_by, "
                    + "receiver_confirmation, remarks) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = con.prepareStatement(insertQuery)) {

                ps.setInt(1, receiptId);
                ps.setInt(2, claimsId);
                ps.setInt(3, staffId);
                ps.setInt(4, userId);
                ps.setString(5, "CONFIRMED");
                ps.setString(6, remarks == null ? "" : remarks);

                ps.executeUpdate();
            }

            // 5. INSERT ITEM HISTORY
            String historyQuery =
                    "INSERT INTO item_history "
                    + "(receipt_id, claims_id, staff_id, event_type, event_description) "
                    + "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement ps = con.prepareStatement(historyQuery)) {

                ps.setInt(1, receiptId);
                ps.setInt(2, claimsId);
                ps.setInt(3, staffId);
                ps.setString(4, "ITEM HANDED OVER");
                ps.setString(5,
                        "Item successfully handed over to student ID: " + userId);

                ps.executeUpdate();
            }

            // 6. COMMIT TRANSACTION
            con.commit();

            System.out.println("Item Handover Successfully Completed");

            showSuccess(out, claimsId, receiptId);

        } catch (SQLException e) {

            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            e.printStackTrace();

            showMessage(out, "Database Error: " + e.getMessage());

        } finally {

            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // 3. SUCCESS MESSAGE
    public void showSuccess(PrintWriter out,
                            int claimsId,
                            int receiptId) {

        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Handover Successful</title>");

        out.println("<style>");

        out.println("body{font-family:Arial;background:#f2f5f8;"
                + "display:flex;justify-content:center;align-items:center;"
                + "min-height:100vh;}");

        out.println(".box{background:white;padding:40px;border-radius:15px;"
                + "text-align:center;box-shadow:0 5px 20px #ddd;}");

        out.println("h2{color:green;}");

        out.println("p{font-size:16px;color:#333;}");

        out.println("a{display:inline-block;background:#087e83;color:white;"
                + "padding:13px 20px;text-decoration:none;"
                + "border-radius:7px;margin-top:15px;}");

        out.println("</style></head><body>");

        out.println("<div class='box'>");

        out.println("<h2>Item Handover Successful!</h2>");

        out.println("<p>Claim ID: " + claimsId + "</p>");

        out.println("<p>Receipt ID: " + receiptId + "</p>");

        out.println("<p>Item successfully handed over to student.</p>");

        out.println("<a href='StaffOperations.html'>Back to Staff Operations</a>");

        out.println("</div></body></html>");
    }

    // 4. ERROR MESSAGE
    public void showMessage(PrintWriter out, String message) {

        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Staff Operations</title></head>");

        out.println("<body style='font-family:Arial;text-align:center;"
                + "padding:50px;background:#f2f5f8;'>");

        out.println("<h2 style='color:red;'>Operation Failed</h2>");

        out.println("<p>" + message + "</p>");

        out.println("<a href='StaffOperations.html'>Go Back</a>");

        out.println("</body></html>");
    }
    
    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.sendRedirect(req.getContextPath() + "/StaffOperations.html");
    }

    // 5. DESTROY METHOD
    @Override
    public void destroy() {

        System.out.println("StaffOperationsServlet Destroyed");

        driver = null;
        url = null;
        username = null;
        password = null;
    }
}