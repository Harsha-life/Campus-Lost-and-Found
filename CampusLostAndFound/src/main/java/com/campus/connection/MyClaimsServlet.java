package com.campus.connection;

import java.io.IOException;
import java.io.PrintWriter;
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

public class MyClaimsServlet extends HttpServlet {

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
            System.out.println("MySQL Driver Loaded Successfully");
        } catch (ClassNotFoundException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {

            resp.getWriter().println(
                "<h3 style='color:red;text-align:center;'>Please Login First!</h3>"
            );

            req.getRequestDispatcher("/login.html").include(req, resp);
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String query =
            "SELECT c.claims_id, c.found_id, c.lost_id, " +
            "c.claim_description, c.claim_date, c.status, " +
            "COALESCE(f.item_name, l.items_name) AS item_name, " +
            "COALESCE(fc.categories_name, lc.categories_name) AS category " +
            "FROM claims c " +
            "LEFT JOIN found_items f ON c.found_id = f.found_id " +
            "LEFT JOIN lost_items l ON c.lost_id = l.lost_id " +
            "LEFT JOIN categories fc ON f.categories_id = fc.categories_id " +
            "LEFT JOIN categories lc ON l.categories_id = lc.categories_id " +
            "WHERE c.user_id = ? " +
            "ORDER BY c.claims_id DESC";

        try {

            Connection con =
                DriverManager.getConnection(url, username, password);

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            PrintWriter out = resp.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html><head>");
            out.println("<title>My Ownership Claims | Campus+</title>");

            out.println("<style>");

            out.println("*{margin:0;padding:0;box-sizing:border-box;font-family:'Segoe UI',sans-serif;}");
            out.println("body{background:#f2f4fb;color:#263454;}");
            out.println(".navbar{background:#111f3c;color:white;padding:20px 7%;display:flex;justify-content:space-between;align-items:center;}");
            out.println(".logo{font-size:25px;font-weight:bold;}");
            out.println(".logo span{color:#35bdf0;}");
            out.println(".navbar a{color:white;text-decoration:none;margin-left:22px;}");
            out.println(".container{width:86%;margin:40px auto;}");
            out.println("h1{color:#34358f;margin-bottom:12px;}");
            out.println(".subtitle{color:#777;margin-bottom:30px;}");
            out.println(".table-box{background:white;padding:25px;border-radius:14px;box-shadow:0 5px 18px rgba(0,0,0,0.06);overflow-x:auto;}");
            out.println("table{width:100%;border-collapse:collapse;margin-top:20px;}");
            out.println("th{background:#293d83;color:white;padding:15px;text-align:left;}");
            out.println("td{padding:15px;border-bottom:1px solid #eee;font-size:14px;}");
            out.println(".status{padding:7px 13px;border-radius:20px;font-size:12px;font-weight:bold;background:#fff1cc;color:#9b7000;}");
            out.println(".empty{text-align:center;padding:35px;color:#777;}");
            out.println(".back{display:inline-block;margin-top:25px;background:#6252d9;color:white;padding:12px 22px;border-radius:7px;text-decoration:none;}");
            out.println("footer{background:#111f3c;color:#cbd3e5;text-align:center;padding:20px;margin-top:50px;}");
            out.println("@media(max-width:600px){.container{width:94%;}.navbar{flex-direction:column;gap:15px;}}");

            out.println("</style></head><body>");

            out.println("<header class='navbar'>");
            out.println("<div class='logo'>CAMPUS<span>+</span></div>");
            out.println("<nav>");
            out.println("<a href='dashboard.html'>Dashboard</a>");
            out.println("<a href='index.html'>Home</a>");
            out.println("<a href='LogoutServlet'>Logout</a>");
            out.println("</nav></header>");

            out.println("<main class='container'>");

            out.println("<h1>My Ownership Claims</h1>");
            out.println("<p class='subtitle'>View and track the status of your ownership claims.</p>");

            out.println("<section class='table-box'>");
            out.println("<h2>Submitted Claims</h2>");

            boolean found = false;

            out.println("<table>");
            out.println("<tr>");
            out.println("<th>Claim ID</th>");
            out.println("<th>Item Name</th>");
            out.println("<th>Category</th>");
            out.println("<th>Claim Date</th>");
            out.println("<th>Description</th>");
            out.println("<th>Status</th>");
            out.println("</tr>");

            while (rs.next()) {

                found = true;

                out.println("<tr>");

                out.println("<td>" + rs.getInt("claims_id") + "</td>");

                out.println("<td>" + rs.getString("item_name") + "</td>");

                out.println("<td>" + rs.getString("category") + "</td>");

                out.println("<td>" + rs.getString("claim_date") + "</td>");

                out.println("<td>" + rs.getString("claim_description") + "</td>");

                String status = rs.getString("status");

                if (status == null) {
                    status = "PENDING";
                }

                out.println("<td><span class='status'>" + status + "</span></td>");

                out.println("</tr>");
            }

            out.println("</table>");

            if (!found) {
                out.println("<div class='empty'>");
                out.println("<h3>No Ownership Claims Found!</h3>");
                out.println("<p>You have not submitted any ownership claims yet.</p>");
                out.println("</div>");
            }

            out.println("</section>");

            out.println("<center>");
            out.println("<a class='back' href='dashboard.html'>Back to Dashboard</a>");
            out.println("</center>");

            out.println("</main>");

            out.println("<footer>");
            out.println("© 2026 Campus+ | Campus Property Recovery & Custody Management System");
            out.println("</footer>");

            out.println("</body></html>");

            rs.close();
            ps.close();
            con.close();

        } catch (SQLException e) {

            e.printStackTrace();

            resp.getWriter().println(
                "<h3 style='color:red;'>Database Error: "
                + e.getMessage() + "</h3>"
            );
        }
    }

    @Override
    public void destroy() {

        System.out.println("MyClaimsServlet Destroyed");

        driver = null;
        url = null;
        username = null;
        password = null;
    }
}