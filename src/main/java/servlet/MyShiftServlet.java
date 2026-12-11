
package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import util.DBConnection;

@WebServlet("/my-shifts")
public class MyShiftServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !"STAFF".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.jsp");
            return;
        }

        String staffId = (String) session.getAttribute("staffId");

        // 現在の年月を取得
        LocalDate today = LocalDate.now();

        int year;
        int month;

        // 年月の入力チェック
        try {
            String yearParam = request.getParameter("year");
            String monthParam = request.getParameter("month");

            year = yearParam == null
                    ? today.getYear()
                    : Integer.parseInt(yearParam);

            month = monthParam == null
                    ? today.getMonthValue()
                    : Integer.parseInt(monthParam);

            if (year < 2020 || year > 2100
                    || month < 1 || month > 12) {
                response.sendRedirect("my-shifts?error=1");
                return;
            }

        } catch (NumberFormatException e) {
            response.sendRedirect("my-shifts?error=1");
            return;
        }

        // シフト一覧取得用SQL
        String sql = "SELECT work_date, start_time, end_time, "
                + "TIMESTAMPDIFF(MINUTE, start_time, end_time) AS work_minutes "
                + "FROM shift "
                + "WHERE staff_id = ? "
                + "AND YEAR(work_date) = ? "
                + "AND MONTH(work_date) = ? "
                + "ORDER BY work_date ASC, start_time ASC";

        try (Connection conn = DBConnection.getConnection()) {

            // 月の勤務時間合計を取得
            String totalSql = "SELECT COALESCE(SUM("
                    + "TIMESTAMPDIFF(MINUTE, start_time, end_time)"
                    + "), 0) "
                    + "FROM shift "
                    + "WHERE staff_id = ? "
                    + "AND YEAR(work_date) = ? "
                    + "AND MONTH(work_date) = ?";

            int totalMinutes = 0;

            try (PreparedStatement totalPs =
                    conn.prepareStatement(totalSql)) {

                totalPs.setString(1, staffId);
                totalPs.setInt(2, year);
                totalPs.setInt(3, month);

                try (ResultSet totalRs = totalPs.executeQuery()) {
                    if (totalRs.next()) {
                        totalMinutes = totalRs.getInt(1);
                    }
                }
            }

            // 勤務時間合計をJSPに渡す
            request.setAttribute("totalMinutes", totalMinutes);

            // シフト一覧を取得
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, staffId);
                ps.setInt(2, year);
                ps.setInt(3, month);

                ResultSet rs = ps.executeQuery();

                request.setAttribute("shifts", rs);

                request.getRequestDispatcher("/my-shifts.jsp")
                        .forward(request, response);
            }

        } catch (Exception e) {
            throw new ServletException(
                    "確定シフトの取得に失敗しました。", e);
        }
    }
}
