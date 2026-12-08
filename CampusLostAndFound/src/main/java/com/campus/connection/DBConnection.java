package com.campus.connection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;

public class DBConnection extends HttpServlet {

    String driver;
    String url;
    String username;
    String password;

    // 1. INIT METHOD
    @Override
    public void init(ServletConfig config) throws ServletException {

        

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

    // Database Connection Method
    public Connection getConnection() throws SQLException {

        return DriverManager.getConnection(url, username, password);
    }

    // 2. DOPOST METHOD
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse res)
                          throws ServletException, IOException {

        res.setContentType("text/html");

        try (Connection con = getConnection()) {

            res.getWriter().println(
                "<h2>Database Connected Successfully!</h2>"
            );

            System.out.println("MySQL Database Connected");

        }catch (SQLException e) {
            e.printStackTrace();

            res.getWriter().println(
                "<h2>Database Connection Failed!</h2>"
            );

            res.getWriter().println(e.getMessage());
        }
    }

    // 3. DESTROY METHOD
    @Override
    public void destroy() {

        System.out.println("DBConnection Servlet Destroyed");

        driver = null;
        url = null;
        username = null;
        password = null;
    }
}