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

public class AdminClaimServlet extends HttpServlet {

    String driver;
    String url;
    String username;
    String password;

    @Override
    public void init() throws ServletException {

        driver = getServletContext().getInitParameter("driver");
        url = getServletContext().getInitParameter("URL");
        username = getServletContext().getInitParameter("Username");
        password = getServletContext().getInitParameter("Password");

        try {
            Class.forName(driver);
            System.out.println("Admin Claim Servlet Driver Loaded");

        } catch (ClassNotFoundException e) {
            throw new ServletException(e);
        }
    }

    // DISPLAY CLAIMS
    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        HttpSession session = req.getSession(false);

        if (session == null ||
            !"ADMIN".equals(session.getAttribute("role")) ||
            session.getAttribute("adminId") == null) {

            resp.sendRedirect("login.html");
            return;
        }

        String query =
            "SELECT c.claims_id, c.user_id, c.found_id, " +
            "c.claim_description, c.claim_date, c.status, " +
            "u.name, u.email, f.item_name, f.found_location " +
            "FROM claims c " +
            "JOIN users u ON c.user_id = u.user_id " +
            "LEFT JOIN found_items f ON c.found_id = f.found_id " +
            "ORDER BY c.claims_id DESC";

        try (
            Connection con =
                DriverManager.getConnection(url, username, password);

            PreparedStatement ps = con.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            PrintWriter out = resp.getWriter()
        ) {

            out.println("<!DOCTYPE html>");
            out.println("<html><head>");
            out.println("<title>Admin Claim Verification</title>");
            out.println("<style>");
            out.println("body{font-family:Arial;background:#f3f2f8;margin:0;color:#30204f;}");
            out.println("header{background:#21183e;color:white;padding:20px 7%;}");
            out.println(".container{width:90%;margin:35px auto;}");
            out.println(".box{background:white;padding:25px;border-radius:12px;overflow-x:auto;}");
            out.println("table{width:100%;border-collapse:collapse;margin-top:20px;}");
            out.println("th,td{padding:13px;border-bottom:1px solid #eee;text-align:left;font-size:14px;}");
            out.println("th{background:#eee7f8;color:#39245f;}");
            out.println("button{padding:9px 13px;border:0;border-radius:5px;color:white;cursor:pointer;margin:2px;}");
            out.println(".approve{background:#249b61;}");
            out.println(".reject{background:#d94b4b;}");
            out.println(".pending{color:#a16b00;font-weight:bold;}");
            out.println(".approved{color:green;font-weight:bold;}");
            out.println(".rejected{color:red;font-weight:bold;}");
            out.println("</style></head><body>");
            out.println("<header><h2>CAMPUS+ | Admin Claim Verification</h2></header>");
            out.println("<div class='container'><div class='box'>");
            out.println("<h2>Ownership Claims</h2>");
            out.println("<table>");
            out.println("<tr>");
            out.println("<th>Claim ID</th>");
            out.println("<th>Student</th>");
            out.println("<th>Email</th>");
            out.println("<th>Item</th>");
            out.println("<th>Location</th>");
            out.println("<th>Description</th>");
            out.println("<th>Date</th>");
            out.println("<th>Status</th>");
            out.println("<th>Action</th>");
            out.println("</tr>");
            boolean found = false;
            while (rs.next()) {
                found = true;
                int claimId = rs.getInt("claims_id");
                String status = rs.getString("status");
                if (status == null) {
                    status = "PENDING";
                }
                out.println("<tr>");
                out.println("<td>" + claimId + "</td>");
                out.println("<td>" + escape(rs.getString("name")) + "</td>");
                out.println("<td>" + escape(rs.getString("email")) + "</td>");
                out.println("<td>" + escape(rs.getString("item_name")) + "</td>");
                out.println("<td>" + escape(rs.getString("found_location")) + "</td>");
                out.println("<td>" + escape(rs.getString("claim_description")) + "</td>");
                out.println("<td>" + rs.getString("claim_date") + "</td>");
                String css = "pending";
                if ("APPROVED".equalsIgnoreCase(status)) {
                    css = "approved";
                } else if ("REJECTED".equalsIgnoreCase(status)) {
                    css = "rejected";
                }
                out.println("<td class='" + css + "'>" + escape(status) + "</td>");
                out.println("<td>");
                if ("PENDING".equalsIgnoreCase(status)) {
                    out.println("<form method='post' action='AdminClaimServlet'>");
                    out.println("<input type='hidden' name='claimId' value='" + claimId + "'>");
                    out.println("<button class='approve' name='action' value='APPROVED'>Approve</button>");
                    out.println("<button class='reject' name='action' value='REJECTED'>Reject</button>");
                    out.println("</form>");
                } else {
                    out.println("Completed");
                }
                out.println("</td>");
                out.println("</tr>");
            }
            if (!found) {
                out.println("<tr><td colspan='9' style='text-align:center;'>No Claims Found</td></tr>");
            }
            out.println("</table>");
            out.println("<br><a href='AdminDashboard.html'>Back to Dashboard</a>");
            out.println("</div></div></body></html>");
        } catch (SQLException e) {
            e.printStackTrace();
            resp.getWriter().println("Database Error: " + e.getMessage());
        }
    }
    // APPROVE OR REJECT CLAIM
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null ||
            !"ADMIN".equals(session.getAttribute("role")) ||
            session.getAttribute("adminId") == null) {

            resp.sendRedirect("login.html");
            return;
        }
        int adminId = (Integer) session.getAttribute("adminId");
        String action = req.getParameter("action");
        String claimValue = req.getParameter("claimId");
        if (!"APPROVED".equals(action) && !"REJECTED".equals(action)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            int claimId = Integer.parseInt(claimValue);
            String query =
                "UPDATE claims SET status=?, admin_id=? " +
                "WHERE claims_id=? AND (status IS NULL OR status='PENDING')";
            try (
                Connection con =
                    DriverManager.getConnection(url, username, password);

                PreparedStatement ps = con.prepareStatement(query)
            ) {
                ps.setString(1, action);
                ps.setInt(2, adminId);
                ps.setInt(3, claimId);
                int result = ps.executeUpdate();
                if (result > 0) {
                    System.out.println("Claim " + claimId + " " + action);
                }
            }
            resp.sendRedirect("AdminClaimServlet");
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException e) {
            e.printStackTrace();
            resp.getWriter().println("Database Error: " + e.getMessage());
        }
    }
    // HTML SPECIAL CHARACTER HANDLING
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
}