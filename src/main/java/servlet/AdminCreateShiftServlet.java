
package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import util.DBConnection;

@WebServlet("/admin-create-shift")
public class AdminCreateShiftServlet extends HttpServlet {

	@Override
	protected void doPost(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session == null
				|| !"ADMIN".equals(session.getAttribute("role"))) {
			response.sendRedirect("login.jsp");
			return;
		}

		try {
			int requestId = Integer.parseInt(
					request.getParameter("requestId"));

			try (Connection conn = DBConnection.getConnection()) {

				conn.setAutoCommit(false);

				try {
					String selectSql = "SELECT staff_id, work_date, start_time, end_time "
							+ "FROM shift_request "
							+ "WHERE request_id = ? "
							+ "AND status = 'APPROVED'";

					String staffId;
					Date workDate;
					Time startTime;
					Time endTime;

					try (PreparedStatement ps = conn.prepareStatement(selectSql)) {

						ps.setInt(1, requestId);

						try (ResultSet rs = ps.executeQuery()) {

							if (!rs.next()) {
								conn.rollback();
								response.sendRedirect(
										"admin-shift-requests?error=1");
								return;
							}

							staffId = rs.getString("staff_id");
							workDate = rs.getDate("work_date");
							startTime = rs.getTime("start_time");
							endTime = rs.getTime("end_time");
						}
					}

					// 同じ勤務がすでに登録されていないか確認
					String checkSql = "SELECT COUNT(*) FROM shift "
							+ "WHERE staff_id = ? "
							+ "AND work_date = ? "
							+ "AND start_time = ? "
							+ "AND end_time = ?";

					try (PreparedStatement ps = conn.prepareStatement(checkSql)) {

						ps.setString(1, staffId);
						ps.setDate(2, workDate);
						ps.setTime(3, startTime);
						ps.setTime(4, endTime);

						try (ResultSet rs = ps.executeQuery()) {
							rs.next();

							if (rs.getInt(1) > 0) {
								conn.rollback();
								response.sendRedirect(
										"admin-shift-requests?error=duplicate");
								return;
							}
						}
					}

					// 確定シフトに登録
					String insertSql = "INSERT INTO shift "
							+ "(staff_id, work_date, start_time, end_time) "
							+ "VALUES (?, ?, ?, ?)";

					try (PreparedStatement ps = conn.prepareStatement(insertSql)) {

						ps.setString(1, staffId);
						ps.setDate(2, workDate);
						ps.setTime(3, startTime);
						ps.setTime(4, endTime);

						ps.executeUpdate();
					}
					String updateSql = "UPDATE shift_request SET status = 'CONVERTED' WHERE request_id = ?";

					try (PreparedStatement updatePstmt = conn.prepareStatement(updateSql)) {

						updatePstmt.setInt(1, requestId);
						updatePstmt.executeUpdate();
					}
					conn.commit();

					response.sendRedirect(
							"admin-shift-requests?created=1");

				} catch (Exception e) {
					conn.rollback();
					throw e;
				}
			}

		} catch (NumberFormatException e) {
			response.sendRedirect("admin-shift-requests?error=1");

		} catch (Exception e) {
			throw new ServletException(
					"確定シフトの登録に失敗しました。", e);
		}
	}
}
