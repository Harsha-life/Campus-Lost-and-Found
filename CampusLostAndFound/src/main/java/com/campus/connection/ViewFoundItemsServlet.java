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

public class ViewFoundItemsServlet extends HttpServlet {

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

        // SEARCH VALUE
        String search = req.getParameter("searchItem");

        String query =
            "SELECT f.found_id, f.item_name, f.description, " +
            "f.found_location, f.found_date, f.status, " +
            "c.categories_name " +
            "FROM found_items f " +
            "JOIN categories c ON f.categories_id = c.categories_id " +
            "WHERE f.status = 'OPEN'";

        if (search != null && !search.trim().isEmpty()) {

            query +=
                " AND (f.item_name LIKE ? " +
                "OR c.categories_name LIKE ? " +
                "OR f.found_location LIKE ?)";
        }

        query += " ORDER BY f.found_id DESC";

        try {

            Connection con =
                DriverManager.getConnection(url, username, password);

            PreparedStatement ps = con.prepareStatement(query);

            // SEARCH PARAMETER
            if (search != null && !search.trim().isEmpty()) {

                String value = "%" + search.trim() + "%";

                ps.setString(1, value);
                ps.setString(2, value);
                ps.setString(3, value);
            }

            ResultSet rs = ps.executeQuery();

            PrintWriter out = resp.getWriter();

            // HTML START
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Browse Found Items | Campus+</title>");

            // CSS
            out.println("<style>");

            out.println("*{margin:0;padding:0;box-sizing:border-box;font-family:'Segoe UI',sans-serif;}");
            out.println("body{background:#f2f4fb;color:#263454;}");

            out.println(".navbar{background:#111f3c;color:white;padding:20px 7%;display:flex;justify-content:space-between;align-items:center;}");
            out.println(".logo{font-size:25px;font-weight:bold;}");
            out.println(".logo span{color:#35bdf0;}");
            out.println(".navbar a{color:white;text-decoration:none;margin-left:22px;font-size:14px;}");

            out.println(".container{width:86%;margin:40px auto;}");
            out.println(".heading{margin-bottom:30px;}");
            out.println("h1{color:#34358f;font-size:30px;margin-bottom:10px;}");
            out.println(".heading p{color:#777;line-height:1.6;}");

            out.println(".notice{background:#e8f4ff;border-left:4px solid #269de0;padding:17px;border-radius:8px;margin-bottom:30px;color:#31536b;font-size:14px;line-height:1.6;}");

            out.println(".search-box{background:white;padding:20px;border-radius:12px;margin-bottom:30px;display:flex;gap:10px;}");
            out.println(".search-box input{flex:1;padding:14px;border:1px solid #d8dce8;border-radius:8px;font-size:14px;}");
            out.println(".search-box button{padding:14px 25px;background:#6252d9;color:white;border:0;border-radius:8px;cursor:pointer;font-weight:bold;}");
            out.println(".search-box button:hover{opacity:0.9;}");

            out.println(".items-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:22px;margin-top:22px;}");
            out.println(".item-card{background:white;border-radius:13px;overflow:hidden;box-shadow:0 5px 18px rgba(0,0,0,0.06);}");
            out.println(".item-image{height:120px;display:flex;align-items:center;justify-content:center;font-size:60px;background:linear-gradient(135deg,#e4e8ff,#eee5ff);}");
            out.println(".item-details{padding:22px;}");
            out.println(".item-details h3{font-size:19px;margin-bottom:12px;color:#303b78;}");
            out.println(".item-details p{font-size:13px;color:#777;margin-bottom:10px;line-height:1.5;}");
            out.println(".status{display:inline-block;background:#e2f7ec;color:#198754;padding:6px 12px;border-radius:20px;font-size:12px;font-weight:bold;margin:5px 0 15px;}");
            out.println(".claim-btn{display:block;text-align:center;background:linear-gradient(90deg,#3949ab,#7950d5);color:white;text-decoration:none;padding:12px;border-radius:7px;font-size:14px;font-weight:bold;}");

            out.println(".no-result{text-align:center;color:#d9534f;background:white;padding:30px;border-radius:10px;margin-top:20px;}");

            out.println("footer{background:#111f3c;color:#cbd3e5;text-align:center;padding:20px;margin-top:55px;font-size:13px;}");

            out.println("@media(max-width:900px){.items-grid{grid-template-columns:repeat(2,1fr);}}");
            out.println("@media(max-width:600px){.items-grid{grid-template-columns:1fr;}.container{width:92%;}.navbar{flex-direction:column;gap:15px;}.search-box{flex-direction:column;}}");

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

            out.println("<main class='container'>");

            // HEADING
            out.println("<section class='heading'>");
            out.println("<h1>Browse Found Items</h1>");
            out.println("<p>Explore the belongings submitted to the college office and find your missing item.</p>");
            out.println("</section>");

            // NOTICE
            out.println("<div class='notice'>");
            out.println("<strong>Important Notice:</strong> Items displayed here are managed by the college office. If you identify your belonging, submit an ownership claim. The office will verify your claim before handing over the item.");
            out.println("</div>");

            // SEARCH FORM
            out.println("<form class='search-box' action='" +
                        req.getContextPath() + "/viewFoundItems' method='get'>");

            out.println("<input type='text' name='searchItem' value='" +
                        (search == null ? "" : escapeHTML(search)) +
                        "' placeholder='Search by item name, category or location...'>");

            out.println("<button type='submit'>&#128269; Search</button>");

            out.println("</form>");

            out.println("<h2>Recently Found Items</h2>");

            out.println("<section class='items-grid'>");

            boolean found = false;

            // DISPLAY DATABASE RECORDS
            while (rs.next()) {

                found = true;

                int foundId = rs.getInt("found_id");

                String itemName = rs.getString("item_name");
                String category = rs.getString("categories_name");
                String location = rs.getString("found_location");
                String date = rs.getString("found_date");
                String description = rs.getString("description");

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

                out.println("<div class='item-card'>");

                out.println("<div class='item-image'>" + icon + "</div>");

                out.println("<div class='item-details'>");

                out.println("<h3>" + escapeHTML(itemName) + "</h3>");

                out.println("<p><strong>Category:</strong> " +
                            escapeHTML(category) + "</p>");

                out.println("<p><strong>Location:</strong> " +
                            escapeHTML(location) + "</p>");

                out.println("<p><strong>Found Date:</strong> " +
                            escapeHTML(date) + "</p>");

                out.println("<p>" + escapeHTML(description) + "</p>");

                out.println("<span class='status'>Available</span>");

                out.println("<a class='claim-btn' href='ClaimOwnership.html?foundId="
                        + foundId + "'>Claim Ownership</a>");

                out.println("</div>");
                out.println("</div>");
            }

            // NO RESULT MESSAGE
            if (!found) {

                out.println("<div class='no-result'>");

                if (search != null && !search.trim().isEmpty()) {
                    out.println("<h3>No matching items found!</h3>");
                    out.println("<p>Try another item name, category or location.</p>");
                } else {
                    out.println("<h3>No Found Items Available!</h3>");
                }

                out.println("</div>");
            }

            out.println("</section>");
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

    // HTML ESCAPE
    public String escapeHTML(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    // DESTROY METHOD
    @Override
    public void destroy() {

        System.out.println("ViewFoundItemsServlet Destroyed");

        driver = null;
        url = null;
        username = null;
        password = null;
    }
}