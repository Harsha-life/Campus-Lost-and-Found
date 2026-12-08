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
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class MyLostReportsServlet extends HttpServlet {

    String driver;
    String url;
    String username;
    String password;

    // INIT METHOD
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

    // DOGET METHOD
    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        HttpSession session = req.getSession(false);

        // SESSION CHECK
        if (session == null || session.getAttribute("userId") == null) {

            resp.getWriter().println(
                "<h3 style='color:red;text-align:center;'>Please Login First!</h3>"
            );

            req.getRequestDispatcher("/login.html").include(req, resp);
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String query =
            "SELECT l.lost_id, l.items_name, l.description, " +
            "l.lost_location, l.lost_date, l.status, " +
            "c.categories_name " +
            "FROM lost_items l " +
            "JOIN categories c ON l.categories_id = c.categories_id " +
            "WHERE l.user_id = ? " +
            "ORDER BY l.lost_id DESC";

        try {

            Connection con =
                DriverManager.getConnection(url, username, password);

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            PrintWriter out = resp.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>My Lost Reports | Campus+</title>");

            // CSS
            out.println("<style>");

            out.println("*{margin:0;padding:0;box-sizing:border-box;font-family:'Segoe UI',sans-serif;}");
            out.println("body{background:#f2f4fb;color:#263454;}");

            out.println(".navbar{background:#111f3c;color:white;padding:20px 7%;display:flex;justify-content:space-between;align-items:center;}");
            out.println(".logo{font-size:25px;font-weight:bold;}");
            out.println(".logo span{color:#35bdf0;}");
            out.println(".navbar a{color:white;text-decoration:none;margin-left:22px;font-size:14px;}");

            out.println(".container{width:86%;margin:40px auto;}");
            out.println(".heading{margin-bottom:25px;}");
            out.println(".heading h1{color:#34358f;font-size:30px;margin-bottom:10px;}");
            out.println(".heading p{color:#777;line-height:1.6;}");

            out.println(".report-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:22px;margin-top:25px;}");

            out.println(".report-card{background:white;border-radius:13px;overflow:hidden;box-shadow:0 5px 18px rgba(0,0,0,0.06);}");

            out.println(".report-top{background:linear-gradient(135deg,#e4e8ff,#eee5ff);height:100px;display:flex;align-items:center;justify-content:center;font-size:48px;}");

            out.println(".report-details{padding:22px;}");
            out.println(".report-details h3{font-size:19px;color:#303b78;margin-bottom:15px;}");
            out.println(".report-details p{font-size:13px;color:#777;margin-bottom:11px;line-height:1.5;}");

            out.println(".status{display:inline-block;padding:7px 13px;border-radius:20px;font-size:12px;font-weight:bold;margin-top:5px;background:#fff3cd;color:#856404;}");

            out.println(".empty{background:white;padding:40px;text-align:center;border-radius:12px;color:#777;margin-top:25px;}");
            out.println(".empty h2{color:#34358f;margin-bottom:12px;}");

            out.println(".back-btn{display:inline-block;margin-top:25px;background:#6252d9;color:white;text-decoration:none;padding:12px 25px;border-radius:7px;font-weight:bold;}");

            out.println("footer{background:#111f3c;color:#cbd3e5;text-align:center;padding:20px;margin-top:55px;font-size:13px;}");

            out.println("@media(max-width:900px){.report-grid{grid-template-columns:repeat(2,1fr);}}");
            out.println("@media(max-width:600px){.report-grid{grid-template-columns:1fr;}.container{width:92%;}.navbar{flex-direction:column;gap:15px;}}");

            out.println("</style>");
            out.println("</head>");
            out.println("<body>");

            // NAVBAR
            out.println("<header class='navbar'>");
            out.println("<div class='logo'>CAMPUS<span>+</span></div>");
            out.println("<nav>");

            out.println("<a href='" + req.getContextPath() + "/dashboard.html'>Dashboard</a>");
            out.println("<a href='" + req.getContextPath() + "/index.html'>Home</a>");
            out.println("<a href='" + req.getContextPath() + "/LogoutServlet'>Logout</a>");

            out.println("</nav>");
            out.println("</header>");

            // MAIN CONTAINER
            out.println("<main class='container'>");

            out.println("<section class='heading'>");
            out.println("<h1>My Lost Reports</h1>");
            out.println("<p>View and track all the lost item reports submitted from your account.</p>");
            out.println("</section>");

            out.println("<h2>My Submitted Reports</h2>");

            out.println("<section class='report-grid'>");

            boolean found = false;

            // FETCH STUDENT REPORTS
            while (rs.next()) {

                found = true;

                int lostId = rs.getInt("lost_id");

                String itemName = rs.getString("items_name");
                String category = rs.getString("categories_name");
                String location = rs.getString("lost_location");
                String date = rs.getString("lost_date");
                String description = rs.getString("description");
                String status = rs.getString("status");

                String icon = "📦";

                if (category != null) {

                    if (category.equalsIgnoreCase("Electronics")) {
                        icon = "📱";
                    }
                    else if (category.equalsIgnoreCase("Books")) {
                        icon = "📘";
                    }
                    else if (category.equalsIgnoreCase("Bags")) {
                        icon = "🎒";
                    }
                    else if (category.equalsIgnoreCase("Documents")) {
                        icon = "📄";
                    }
                    else if (category.equalsIgnoreCase("Accessories")) {
                        icon = "⌚";
                    }
                }

                out.println("<div class='report-card'>");

                out.println("<div class='report-top'>" + icon + "</div>");

                out.println("<div class='report-details'>");

                out.println("<h3>" + itemName + "</h3>");

                out.println("<p><strong>Report ID:</strong> " + lostId + "</p>");
                out.println("<p><strong>Category:</strong> " + category + "</p>");
                out.println("<p><strong>Location:</strong> " + location + "</p>");
                out.println("<p><strong>Lost Date:</strong> " + date + "</p>");
                out.println("<p><strong>Description:</strong> " + description + "</p>");

                out.println("<span class='status'>" + status + "</span>");

                out.println("</div>");
                out.println("</div>");
            }

            // NO REPORTS
            if (!found) {

                out.println("<div class='empty'>");
                out.println("<h2>No Lost Reports Found!</h2>");
                out.println("<p>You have not submitted any lost item reports yet.</p>");
                out.println("</div>");
            }

            out.println("</section>");

            out.println("<center>");
            out.println("<a class='back-btn' href='" +
                        req.getContextPath() +
                        "/dashboard.html'>Back to Dashboard</a>");
            out.println("</center>");

            out.println("</main>");

            out.println("<footer>© 2026 Campus+ | Campus Property Recovery & Custody Management System</footer>");

            out.println("</body>");
            out.println("</html>");

            rs.close();
            ps.close();
            con.close();

        } catch (SQLException e) {

            e.printStackTrace();

            resp.getWriter().println(
                "<h3 style='color:red;'>Database Error: " +
                e.getMessage() + "</h3>"
            );
        }
    }

    // DESTROY METHOD
    @Override
    public void destroy() {

        System.out.println("MyLostReportsServlet Destroyed");

        driver = null;
        url = null;
        username = null;
        password = null;
    }
}