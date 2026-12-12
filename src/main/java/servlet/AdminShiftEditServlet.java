
package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import util.DBConnection;

@WebServlet("/admin-edit-shift")
public class AdminShiftEditServlet extends HttpServlet {

	@Override
	protected void doGet(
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
			int shiftId = Integer.parseInt(
					request.getParameter("shiftId"));

			String sql = "SELECT shift_id, staff_id, work_date, "
					+ "start_time, end_time "
					+ "FROM shift WHERE shift_id = ?";

			try (Connection conn = DBConnection.getConnection();
					PreparedStatement ps = conn.prepareStatement(sql)) {

				ps.setInt(1, shiftId);

				try (ResultSet rs = ps.executeQuery()) {

					if (rs.next()) {

						Map<String, Object> shift = new HashMap<>();

						shift.put("shiftId", rs.getInt("shift_id"));
						shift.put("staffId", rs.getString("staff_id"));
						shift.put("workDate", rs.getDate("work_date"));
						shift.put("startTime", rs.getTime("start_time"));
						shift.put("endTime", rs.getTime("end_time"));

						request.setAttribute("shift", shift);

					} else {
						response.sendRedirect(
								"admin-shifts?error=notfound");
						return;
					}
				}
			}

			request.getRequestDispatcher("/admin-shift-edit.jsp")
					.forward(request, response);

		} catch (Exception e) {
			throw new ServletException(
					"シフト情報の取得に失敗しました。", e);
		}
	}

	@Override
	protected void doPost(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		HttpSession session = request.getSession(false);

		if (session == null
				|| !"ADMIN".equals(session.getAttribute("role"))) {
			response.sendRedirect("login.jsp");
			return;
		}

		int shiftId;

		try {
			shiftId = Integer.parseInt(
					request.getParameter("shiftId"));

			String staffId = request.getParameter("staffId");

			LocalDate date = LocalDate.parse(
					request.getParameter("workDate"));

			LocalTime start = LocalTime.parse(
					request.getParameter("startTime"));

			LocalTime end = LocalTime.parse(
					request.getParameter("endTime"));

			if (staffId == null
					|| staffId.isEmpty()
					|| !start.isBefore(end)
					|| start.getMinute() % 15 != 0
					|| end.getMinute() % 15 != 0
					|| start.getSecond() != 0
					|| end.getSecond() != 0) {

				response.sendRedirect(
						"admin-edit-shift?shiftId="
								+ shiftId + "&error=1");
				return;
			}

			String checkSql = "SELECT COUNT(*) FROM shift "
					+ "WHERE staff_id = ? "
					+ "AND work_date = ? "
					+ "AND start_time < ? "
					+ "AND end_time > ? "
					+ "AND shift_id <> ?";

			String updateSql = "UPDATE shift SET staff_id = ?, "
					+ "work_date = ?, start_time = ?, end_time = ? "
					+ "WHERE shift_id = ?";

			try (Connection conn = DBConnection.getConnection()) {

				try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

					checkPs.setString(1, staffId);
					checkPs.setDate(2, Date.valueOf(date));
					checkPs.setTime(3, Time.valueOf(end));
					checkPs.setTime(4, Time.valueOf(start));
					checkPs.setInt(5, shiftId);

					try (ResultSet rs = checkPs.executeQuery()) {

						rs.next();

						if (rs.getInt(1) > 0) {
							response.sendRedirect(
									"admin-edit-shift?shiftId="
											+ shiftId + "&error=duplicate");
							return;
						}
					}
				}

				try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {

					updatePs.setString(1, staffId);
					updatePs.setDate(2, Date.valueOf(date));
					updatePs.setTime(3, Time.valueOf(start));
					updatePs.setTime(4, Time.valueOf(end));
					updatePs.setInt(5, shiftId);

					updatePs.executeUpdate();
				}
			}

			response.sendRedirect(
					"admin-shifts?success=updated");

		} catch (Exception e) {
			e.printStackTrace();

			response.sendRedirect(
					"admin-shifts?error=1");
		}
	}
}
