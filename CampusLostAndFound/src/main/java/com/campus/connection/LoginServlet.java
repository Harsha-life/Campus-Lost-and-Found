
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

public class LoginServlet extends HttpServlet {

    String driver, url, username, password;

    @Override
    public void init() throws ServletException {

        driver = getServletContext().getInitParameter("driver");
        url = getServletContext().getInitParameter("URL");
        username = getServletContext().getInitParameter("Username");
        password = getServletContext().getInitParameter("Password");

        try {
            Class.forName(driver);
            System.out.println("MySQL Driver Loaded Successfully");

        } catch (ClassNotFoundException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        String email = req.getParameter("email");
        String loginPassword = req.getParameter("password");
        String role = req.getParameter("role");

        String query = "";
        String dashboard = "";

        if (email == null || loginPassword == null || role == null) {
            showError(resp, "Please fill all login details.");
            return;
        }

        role = role.trim().toUpperCase();

        if (role.equals("STUDENT")) {

            query = "SELECT user_id, email FROM users WHERE email=? AND password=?";
            dashboard = "/dashboard.html";

        } else if (role.equals("STAFF")) {

            query = "SELECT staff_id, email FROM office_staff WHERE email=? AND password=?";
            dashboard = "/OfficeStaffDashboard.html";

        } else if (role.equals("ADMIN")) {

            query = "SELECT admin_id, email FROM admin WHERE email=? AND password=?";
            dashboard = "/AdminDashboard.html";

        } else {

            showError(resp, "Invalid Login Role.");
            return;
        }

        try (Connection con =
                DriverManager.getConnection(url, username, password);

             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, email.trim());
            ps.setString(2, loginPassword);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    HttpSession oldSession = req.getSession(false);

                    if (oldSession != null) {
                        oldSession.invalidate();
                    }

                    HttpSession session = req.getSession(true);

                    session.setAttribute("email", email.trim());
                    session.setAttribute("role", role);

                    if (role.equals("STUDENT")) {

                        session.setAttribute(
                            "userId", rs.getInt("user_id"));
                    }

                    else if (role.equals("STAFF")) {

                        int staffId = rs.getInt("staff_id");

                        session.setAttribute("staffId", staffId);

                        System.out.println(
                            "Office Staff Session Created. Staff ID: " + staffId);
                    }

                    else if (role.equals("ADMIN")) {

                        session.setAttribute(
                            "adminId", rs.getInt("admin_id"));
                    }

                    session.setMaxInactiveInterval(30 * 60);

                    resp.sendRedirect(
                        req.getContextPath() + dashboard);

                } else {

                    showError(resp, "Invalid Email or Password!");
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showError(resp, "Database Error: " + e.getMessage());
        }
    }

    public void showError(HttpServletResponse resp, String message)
            throws IOException {

        resp.getWriter().println(
            "<html><head><title>Login Error</title></head>" +
            "<body style='font-family:Arial;text-align:center;padding:50px;'>" +
            "<h2 style='color:red;'>Login Failed</h2>" +
            "<p>" + message + "</p>" +
            "<a href='login.html'>Back to Login</a>" +
            "</body></html>"
        );
    }

    @Override
    public void destroy() {

        driver = null;
        url = null;
        username = null;
        password = null;

        System.out.println("LoginServlet Destroyed");
    }
}