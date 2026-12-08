
package com.campus.connection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ReportFoundServlet extends HttpServlet {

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

        String itemName = req.getParameter("itemName");
        String categoryName = req.getParameter("categoryId");
        String foundDate = req.getParameter("foundDate");
        String foundLocation = req.getParameter("foundLocation");
        String description = req.getParameter("description");

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {

            resp.getWriter().println(
                "<h3 style='color:red;text-align:center;'>Please Login First!</h3>"
            );

            req.getRequestDispatcher("/login.html").include(req, resp);
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        try {

            Connection con = DriverManager.getConnection(url, username, password);

            // 1. GET CATEGORY ID
            String categoryQuery =
                "SELECT categories_id FROM categories WHERE categories_name=?";

            PreparedStatement categoryPs =
                con.prepareStatement(categoryQuery);

            categoryPs.setString(1, categoryName);

            ResultSet categoryRs = categoryPs.executeQuery();

            if (!categoryRs.next()) {

                resp.getWriter().println(
                    "<h3 style='color:red;text-align:center;'>Invalid Category!</h3>"
                );

                req.getRequestDispatcher("/ReportFound.html").include(req, resp);

                categoryRs.close();
                categoryPs.close();
                con.close();
                return;
            }

            int categoryId = categoryRs.getInt("categories_id");

            categoryRs.close();
            categoryPs.close();

            // 2. INSERT FOUND ITEM
            String insertQuery =
                "INSERT INTO found_items " +
                "(user_id, categories_id, item_name, description, found_location, found_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(insertQuery);

            ps.setInt(1, userId);
            ps.setInt(2, categoryId);
            ps.setString(3, itemName);
            ps.setString(4, description);
            ps.setString(5, foundLocation);
            ps.setString(6, foundDate);
            ps.setString(7, "OPEN");

            int result = ps.executeUpdate();

            if (result > 0) {

                resp.getWriter().println(
                    "<h3 style='color:green;text-align:center;'>" +
                    "Found Item Report Submitted Successfully!" +
                    "</h3>"
                );

                System.out.println("Found Item Saved Successfully");

            } else {

                resp.getWriter().println(
                    "<h3 style='color:red;text-align:center;'>" +
                    "Found Item Submission Failed!" +
                    "</h3>"
                );
            }

            ps.close();
            con.close();

            // 3. DISPLAY MESSAGE WITH FORM
            req.getRequestDispatcher("/ReportFound.html").include(req, resp);

        } catch (SQLException e) {

            e.printStackTrace();

            resp.getWriter().println(
                "<h3 style='color:red;text-align:center;'>Database Error: " +
                e.getMessage() + "</h3>"
            );

            req.getRequestDispatcher("/ReportFound.html").include(req, resp);
        }
    }

    // 3. DESTROY METHOD
    @Override
    public void destroy() {

        System.out.println("ReportFoundServlet Destroyed");

        driver = null;
        url = null;
        username = null;
        password = null;
    }
}