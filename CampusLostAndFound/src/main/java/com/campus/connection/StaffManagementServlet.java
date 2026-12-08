package com.campus.connection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class StaffManagementServlet extends HttpServlet {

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
            "SELECT staff_id, staff_name, department, email, phone, staff_status " +
            "FROM office_staff ORDER BY staff_id";

        resp.getWriter().println(
            "<html><head><title>Office Staff Management</title>" +
            "<style>" +
            "body{font-family:Arial;background:#f3f2f8;padding:30px;}" +
            "h2{color:#30245f;}" +
            "table{width:100%;border-collapse:collapse;background:white;}" +
            "th,td{padding:14px;border-bottom:1px solid #ddd;text-align:left;}" +
            "th{background:#30245f;color:white;}" +
            "a{color:#7046b1;}" +
            "</style></head><body>" +

            "<h2>Office Staff Management</h2>" +

            "<table><tr>" +
            "<th>Staff ID</th>" +
            "<th>Staff Name</th>" +
            "<th>Department</th>" +
            "<th>Email</th>" +
            "<th>Phone</th>" +
            "<th>Status</th>" +
            "</tr>"
        );

        try (Connection con =
                DriverManager.getConnection(url, username, password);

             PreparedStatement ps = con.prepareStatement(query);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                resp.getWriter().println(
                    "<tr>" +
                    "<td>" + rs.getInt("staff_id") + "</td>" +
                    "<td>" + rs.getString("staff_name") + "</td>" +
                    "<td>" + rs.getString("department") + "</td>" +
                    "<td>" + rs.getString("email") + "</td>" +
                    "<td>" + rs.getString("phone") + "</td>" +
                    "<td>" + rs.getString("staff_status") + "</td>" +
                    "</tr>"
                );
            }

        } catch (Exception e) {
            throw new ServletException(e);
        }

        resp.getWriter().println(
            "</table><br>" +
            "<a href='AdminOperations.html'>Back to Admin Operations</a>" +
            "</body></html>"
        );
    }
}