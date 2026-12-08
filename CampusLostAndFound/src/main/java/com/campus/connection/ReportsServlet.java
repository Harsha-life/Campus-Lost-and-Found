package com.campus.connection;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.DatabaseMetaData;
import java.sql.Date;
import java.time.LocalDate;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class ReportsServlet extends HttpServlet {

    String driver, url, username, password;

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

        int month;
        int year;

        try {
            month = Integer.parseInt(req.getParameter("month"));
            year = Integer.parseInt(req.getParameter("year"));

            if (month < 1 || month > 12 || year < 2000 || year > 2100) {
                throw new NumberFormatException();
            }

        } catch (Exception e) {
            resp.getWriter().println("Invalid Month or Year!");
            return;
        }

        int students = 0;
        int staff = 0;
        int lost = 0;
        int found = 0;
        int recovered = 0;
        int pending = 0;
        int approved = 0;
        int unclaimed = 0;
        int receipts = 0;
        int announcements = 0;

        try (Connection con =
             DriverManager.getConnection(url, username, password)) {

            students = getCount(con,
                    "SELECT COUNT(*) FROM users");

            staff = getCount(con,
                    "SELECT COUNT(*) FROM office_staff");

            lost = getMonthlyCount(con, "lost_items",
                    new String[]{"lost_date", "date_reported", "created_at", "report_date"},
                    month, year);

            found = getMonthlyCount(con, "found_items",
                    new String[]{"found_date"},
                    month, year);

            pending = getStatusCount(con, "PENDING", month, year);

            approved = getStatusCount(con, "APPROVED", month, year);

            recovered = getMonthlyCount(con, "handover_records",
                    new String[]{"handover_date"},
                    month, year);

            receipts = getMonthlyCount(con, "office_receipts",
                    new String[]{"received_at"},
                    month, year);

            announcements = getMonthlyCount(con, "announcements",
                    new String[]{"announced_at"},
                    month, year);

            unclaimed = getUnclaimedCount(con);

        } catch (SQLException e) {

            e.printStackTrace();

            resp.getWriter().println(
                    "Database Error: " + e.getMessage());

            return;
        }

        PrintWriter out = resp.getWriter();

        String monthName = java.time.Month.of(month).toString();

        out.println("<!DOCTYPE html>");
        out.println("<html><head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Monthly Reports | Campus+</title>");

        out.println("<style>");

        out.println("*{box-sizing:border-box;font-family:Arial,sans-serif;}");
        out.println("body{margin:0;background:#f3f2f8;color:#30204f;padding:30px;}");
        out.println(".container{max-width:1100px;margin:auto;}");
        out.println("h1{text-align:center;color:#30215c;}");
        out.println(".period{text-align:center;color:#777;margin-bottom:30px;}");
        out.println(".grid{display:grid;grid-template-columns:repeat(3,1fr);gap:20px;}");
        out.println(".card{background:white;padding:25px;text-align:center;border-radius:12px;box-shadow:0 4px 15px #ddd;}");
        out.println(".card h3{color:#666;font-size:15px;}");
        out.println(".card p{font-size:30px;font-weight:bold;color:#7046b1;margin:15px 0;}");
        out.println("h2{margin-top:35px;color:#39245f;}");
        out.println("table{width:100%;border-collapse:collapse;background:white;margin-top:15px;}");
        out.println("th,td{padding:15px;text-align:left;border-bottom:1px solid #eee;}");
        out.println("th{background:#30215c;color:white;}");
        out.println(".back{display:block;width:220px;margin:35px auto;background:#7046b1;color:white;padding:14px;text-align:center;text-decoration:none;border-radius:8px;}");
        out.println(".print{display:block;margin:20px auto;padding:12px 25px;background:#248b65;color:white;border:0;border-radius:7px;cursor:pointer;}");
        out.println(".note{background:#eee8fa;padding:15px;margin-top:25px;border-radius:8px;font-size:13px;}");
        out.println("@media(max-width:700px){.grid{grid-template-columns:repeat(2,1fr);}body{padding:12px;}}");
        out.println("@media print{.back,.print{display:none;}}");

        out.println("</style></head><body>");

        out.println("<div class='container'>");

        out.println("<h1>CAMPUS+ MONTHLY REPORT</h1>");

        out.println("<p class='period'>Campus Property Recovery & Custody Management System</p>");

        out.println("<p class='period'>Report Period: "
                + monthName + " " + year + "</p>");

        out.println("<div class='grid'>");

        showCard(out, "Total Students", students);
        showCard(out, "Office Staff", staff);
        showCard(out, "Total Lost Items", lost);
        showCard(out, "Total Found Items", found);
        showCard(out, "Successfully Recovered", recovered);
        showCard(out, "Pending Claims", pending);
        showCard(out, "Approved Claims", approved);
        showCard(out, "Unclaimed Items", unclaimed);
        showCard(out, "Office Receipts", receipts);

        out.println("</div>");

        out.println("<h2>Monthly Activity Details</h2>");

        out.println("<table>");
        out.println("<tr><th>Activity</th><th>Total Count</th></tr>");

        showRow(out, "Lost Item Reports", lost);
        showRow(out, "Found Item Submissions", found);
        showRow(out, "Office Receipts Generated", receipts);
        showRow(out, "Announcements Made", announcements);
        showRow(out, "Ownership Claims Approved", approved);
        showRow(out, "Items Successfully Handed Over", recovered);

        out.println("</table>");

        out.println("<div class='note'>");
        out.println("<b>Note:</b> Student and staff totals represent all registered records. Other statistics are calculated for the selected month and year.");
        out.println("</div>");

        out.println("<button class='print' onclick='window.print()'>Print Report</button>");

        out.println("<a class='back' href='AdminOperations.html'>Back to Admin Operations</a>");

        out.println("</div></body></html>");
    }

    // BASIC COUNT

    public int getCount(Connection con, String query)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // MONTHLY COUNT USING AVAILABLE DATE COLUMN

    public int getMonthlyCount(Connection con,
                               String table,
                               String[] dateColumns,
                               int month,
                               int year) throws SQLException {

        String dateColumn = findDateColumn(con, table, dateColumns);

        if (dateColumn == null) {
            return 0;
        }

        String query = "SELECT COUNT(*) FROM " + table
                + " WHERE MONTH(" + dateColumn + ")=?"
                + " AND YEAR(" + dateColumn + ")=?";

        try (PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, month);
            ps.setInt(2, year);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // FIND DATE COLUMN

    public String findDateColumn(Connection con,
                                 String table,
                                 String[] candidates)
                                 throws SQLException {

        DatabaseMetaData meta = con.getMetaData();

        try (ResultSet rs =
             meta.getColumns(con.getCatalog(), null, table, null)) {

            while (rs.next()) {

                String actualColumn = rs.getString("COLUMN_NAME");

                for (String candidate : candidates) {

                    if (actualColumn.equalsIgnoreCase(candidate)) {
                        return actualColumn;
                    }
                }
            }
        }

        return null;
    }
 // CLAIM STATUS COUNT

    public int getStatusCount(Connection con,
                               String status,
                               int month,
                               int year) throws SQLException {

        String dateColumn = findDateColumn(
            con,
            "claims",
            new String[]{"claim_date", "daim_date", "created_at", "date"}
        );

        if (dateColumn == null) {
            throw new SQLException(
                "Claims table date column not found. Check DESC claims."
            );
        }

        String query = "SELECT COUNT(*) FROM claims "
                + "WHERE UPPER(status)=? "
                + "AND MONTH(" + dateColumn + ")=? "
                + "AND YEAR(" + dateColumn + ")=?";

        try (PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, status);
            ps.setInt(2, month);
            ps.setInt(3, year);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // UNCLAIMED ITEMS

    public int getUnclaimedCount(Connection con)
            throws SQLException {

        String query =
                "SELECT COUNT(*) FROM found_items f "
                + "WHERE NOT EXISTS "
                + "(SELECT 1 FROM claims c "
                + "WHERE c.found_id=f.found_id "
                + "AND UPPER(c.status)='APPROVED')";

        return getCount(con, query);
    }

    // DISPLAY CARD

    public void showCard(PrintWriter out,
                         String title,
                         int count) {

        out.println("<div class='card'>");
        out.println("<h3>" + title + "</h3>");
        out.println("<p>" + count + "</p>");
        out.println("</div>");
    }

    // DISPLAY TABLE ROW

    public void showRow(PrintWriter out,
                        String title,
                        int count) {

        out.println("<tr>");
        out.println("<td>" + title + "</td>");
        out.println("<td>" + count + "</td>");
        out.println("</tr>");
    }
}