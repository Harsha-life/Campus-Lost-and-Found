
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

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class RegisterServlet extends HttpServlet {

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

        String name = req.getParameter("fullName");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String department = req.getParameter("department");
        String userPassword = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        // PASSWORD VALIDATION

        if (userPassword == null || !userPassword.equals(confirmPassword)) {

            resp.getWriter().println(
                "<script>alert('Password Does Not Match!');" +
                "window.location='register.html';</script>"
            );

            return;
        }

        // DATABASE CONNECTION

        try {

            Connection con = DriverManager.getConnection(url, username, password);

            // CHECK EMAIL

            String checkQuery = "SELECT email FROM users WHERE email=?";

            PreparedStatement check = con.prepareStatement(checkQuery);

            check.setString(1, email);

            ResultSet rs = check.executeQuery();

            if (rs.next()) {

                resp.getWriter().println(
                    "<script>alert('Email Already Registered!');" +
                    "window.location='register.html';</script>"
                );

            } else {

                // INSERT STUDENT DETAILS

                String insertQuery =
                    "INSERT INTO users(name,email,password,phone,department) VALUES(?,?,?,?,?)";

                PreparedStatement ps = con.prepareStatement(insertQuery);

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, userPassword);
                ps.setString(4, phone);
                ps.setString(5, department);

                int result = ps.executeUpdate();

                if (result > 0) {

                    resp.getWriter().println(
                        "<script>alert('Registration Successful!');" +
                        "window.location='login.html';</script>"
                    );

                    System.out.println("Student Registered Successfully");

                } else {

                    resp.getWriter().println(
                        "<script>alert('Registration Failed!');" +
                        "window.location='register.html';</script>"
                    );
                }

                ps.close();
            }

            rs.close();
            check.close();
            con.close();

        } catch (SQLException e) {

            e.printStackTrace();

            resp.getWriter().println(
                "<script>alert('Database Error! Registration Failed.');" +
                "window.location='register.html';</script>"
            );
        }
    }

    // 3. DESTROY METHOD

    @Override
    public void destroy() {

        System.out.println("RegisterServlet Destroyed");

        driver = null;
        url = null;
        username = null;
        password = null;
    }
}
