package com.campus.connection;

import java.io.IOException;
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

public class ClaimVerificationServlet extends HttpServlet {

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
        } catch (ClassNotFoundException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        String query =
            "SELECT c.claims_id, u.name, " +
            "COALESCE(f.item_name, 'Lost Item') AS item_name, " +
            "c.claim_date, c.status " +
            "FROM claims c " +
            "JOIN users u ON c.user_id = u.user_id " +
            "LEFT JOIN found_items f ON c.found_id = f.found_id " +
            "ORDER BY c.claims_id DESC";

        resp.getWriter().println(
            "<html><head><title>Claim Verification</title>" +
            "<style>" +
            "body{font-family:Arial;background:#f3f2f8;padding:30px;}" +
            "table{width:100%;background:white;border-collapse:collapse;}" +
            "th,td{padding:14px;border-bottom:1px solid #ddd;text-align:left;}" +
            "th{background:#30245f;color:white;}" +
            "button{padding:9px 14px;color:white;border:0;border-radius:5px;cursor:pointer;}" +
            ".approve{background:green;}" +
            ".reject{background:red;}" +
            "</style></head><body>" +
            "<h2>Ownership Claim Verification</h2>" +
            "<table><tr>" +
            "<th>Claim ID</th><th>Student Name</th>" +
            "<th>Item Name</th><th>Claim Date</th>" +
            "<th>Status</th><th>Action</th></tr>"
        );

        try (Connection con =
                DriverManager.getConnection(url, username, password);

             PreparedStatement ps = con.prepareStatement(query);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("claims_id");

                String status = rs.getString("status");

                resp.getWriter().println(
                    "<tr>" +
                    "<td>" + id + "</td>" +
                    "<td>" + rs.getString("name") + "</td>" +
                    "<td>" + rs.getString("item_name") + "</td>" +
                    "<td>" + rs.getString("claim_date") + "</td>" +
                    "<td>" + status + "</td>" +
                    "<td>"
                );

                if ("PENDING".equalsIgnoreCase(status)) {

                    resp.getWriter().println(
                        "<form action='ClaimVerificationServlet' method='post'>" +
                        "<input type='hidden' name='claimsId' value='" + id + "'>" +
                        "<button class='approve' name='action' value='APPROVED'>Approve</button>" +
                        "<button class='reject' name='action' value='REJECTED'>Reject</button>" +
                        "</form>"
                    );
                }

                resp.getWriter().println("</td></tr>");
            }

        } catch (SQLException e) {
            throw new ServletException(e);
        }

        resp.getWriter().println(
            "</table><br>" +
            "<a href='AdminOperations.html'>Back to Admin Operations</a>" +
            "</body></html>"
        );
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        int claimsId = Integer.parseInt(req.getParameter("claimsId"));

        String action = req.getParameter("action");

        if (!"APPROVED".equals(action) && !"REJECTED".equals(action)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        HttpSession session = req.getSession(false);

        Integer adminId = null;

        if (session != null) {
            adminId = (Integer) session.getAttribute("adminId");
        }

        String query =
            "UPDATE claims SET status=?, admin_id=? " +
            "WHERE claims_id=? AND status='PENDING'";

        try (Connection con =
                DriverManager.getConnection(url, username, password);

             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, action);

            if (adminId == null) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, adminId);
            }

            ps.setInt(3, claimsId);

            ps.executeUpdate();

            resp.sendRedirect("ClaimVerificationServlet");

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}