package com.campus.connection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ReportLostServlet extends HttpServlet {

    String driver;
    String url;
    String username;
    String password;

    // 1. INIT METHOD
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
            System.out.println("MySQL Driver Loaded Successfully");
        } catch (ClassNotFoundException e) {
            throw new ServletException("MySQL Driver Not Found", e);
        }
    }

    // 2. DOPOST METHOD
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        // GET LOGGED-IN STUDENT ID
        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {

            resp.getWriter().println(
                "<h3 style='color:red;'>Please Login First!</h3>"
            );

            RequestDispatcher rd =
                req.getRequestDispatcher("/login.html");

            rd.include(req, resp);
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        // GET FORM DATA
        String itemName = req.getParameter("itemName");
        String categoryId = req.getParameter("categoryId");
        String lostDate = req.getParameter("lostDate");
        String lostLocation = req.getParameter("lostLocation");
        String description = req.getParameter("description");
        String identifyingFeatures = req.getParameter("identifyingFeatures");

        // COMBINE DESCRIPTION AND IDENTIFYING FEATURES
        if (identifyingFeatures != null &&
            !identifyingFeatures.trim().isEmpty()) {

            description = description + " | Identifying Features: "
                          + identifyingFeatures;
        }

        // VALIDATION
        if (itemName == null || itemName.trim().isEmpty() ||
            categoryId == null || categoryId.trim().isEmpty() ||
            lostDate == null || lostDate.trim().isEmpty() ||
            lostLocation == null || lostLocation.trim().isEmpty() ||
            description == null || description.trim().isEmpty()) {

            resp.getWriter().println(
                "<h3 style='color:red;'>Please Fill All Required Fields!</h3>"
            );

            req.getRequestDispatcher("/ReportLost.html")
               .include(req, resp);
            return;
        }

        // DATABASE INSERT
        try {

            Connection con =
                DriverManager.getConnection(url, username, password);

            String query =
                "INSERT INTO lost_items " +
                "(user_id, categories_id, items_name, description, " +
                "lost_location, lost_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, userId);
            ps.setInt(2, Integer.parseInt(categoryId));
            ps.setString(3, itemName);
            ps.setString(4, description);
            ps.setString(5, lostLocation);
            ps.setString(6, lostDate);
            ps.setString(7, "PENDING");

            int result = ps.executeUpdate();

            if (result > 0) {

                resp.getWriter().println(
                    "<h3 style='color:green;text-align:center;'>" +
                    "Lost Item Report Submitted Successfully!</h3>"
                );

                System.out.println("Lost Item Report Saved Successfully");

                req.getRequestDispatcher("/ReportLost.html")
                   .include(req, resp);

            } else {

                resp.getWriter().println(
                    "<h3 style='color:red;text-align:center;'>" +
                    "Report Submission Failed!</h3>"
                );

                req.getRequestDispatcher("/ReportLost.html")
                   .include(req, resp);
            }

            ps.close();
            con.close();

        } catch (SQLException | NumberFormatException e) {

            e.printStackTrace();

            resp.getWriter().println(
                "<h3 style='color:red;'>Database Error: " +
                e.getMessage() + "</h3>"
            );

            req.getRequestDispatcher("/ReportLost.html")
               .include(req, resp);
        }
    }

    // 3. DESTROY METHOD
    @Override
    public void destroy() {

        System.out.println("ReportLostServlet Destroyed");

        driver = null;
        url = null;
        username = null;
        password = null;
    }
}