
package com.campus.connection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Date;

import javax.servlet.ServletException;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ClaimOwnershipServlet extends HttpServlet {

    String driver;
    String url;
    String username;
    String password;

    @Override
    public void init(ServletConfig config) throws ServletException {

        super.init(config);

        ServletContext sc = config.getServletContext();

        driver = sc.getInitParameter("driver");
        url = sc.getInitParameter("URL");
        username = sc.getInitParameter("Username");
        password = sc.getInitParameter("Password");

        try {
            Class.forName(driver);
            System.out.println("Claim Ownership Driver Loaded");
        } catch (ClassNotFoundException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect("login.html");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String foundIdText = req.getParameter("foundId");
        String description = req.getParameter("claimDescription");

        try {

            int foundId = Integer.parseInt(foundIdText);

            if (description == null || description.trim().isEmpty()
                    || description.trim().length() > 105) {

                resp.getWriter().println("Invalid ownership description.");
                return;
            }

            String query =
                "INSERT INTO claims " +
                "(user_id, found_id, claim_description, claim_date, status) " +
                "VALUES (?, ?, ?, ?, ?)";

            try (Connection con =
                    DriverManager.getConnection(url, username, password);

                 PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, userId);
                ps.setInt(2, foundId);
                ps.setString(3, description.trim());
                ps.setDate(4, new Date(System.currentTimeMillis()));
                ps.setString(5, "PENDING");

                int result = ps.executeUpdate();

                if (result > 0) {
                    resp.sendRedirect("MyClaimsServlet");
                } else {
                    resp.getWriter().println("Claim submission failed.");
                }
            }

        } catch (NumberFormatException e) {

            resp.getWriter().println("Please enter a valid Found Item ID.");

        } catch (SQLException e) {

            e.printStackTrace();
            resp.getWriter().println(
                "Database Error: " + e.getMessage()
            );
        }
    }

    @Override
    public void destroy() {

        driver = null;
        url = null;
        username = null;
        password = null;

        System.out.println("ClaimOwnershipServlet Destroyed");
    }
}