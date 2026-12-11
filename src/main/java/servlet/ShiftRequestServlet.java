
package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import util.DBConnection;

@WebServlet("/shift-request")
public class ShiftRequestServlet extends HttpServlet {

	@Override
	protected void doPost(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		HttpSession session = request.getSession(false);

		if (session == null
				|| session.getAttribute("staffId") == null
				|| !"STAFF".equals(session.getAttribute("role"))) {

			response.sendRedirect("login.jsp");
			return;
		}

		String staffId = (String) session.getAttribute("staffId");

		String workDate = request.getParameter("workDate");
		String startTime = request.getParameter("startTime");
		String endTime = request.getParameter("endTime");

		try {
			LocalDate date = LocalDate.parse(workDate);
			LocalTime start = LocalTime.parse(startTime);
			LocalTime end = LocalTime.parse(endTime);

			if (!end.isAfter(start)) {
				response.sendRedirect(
						"shift-request.jsp?error=time");
				return;
			}

			String sql = "INSERT INTO shift_request "
					+ "(staff_id, work_date, start_time, end_time, status) "
					+ "VALUES (?, ?, ?, ?, 'PENDING')";

			try (
					Connection connection = DBConnection.getConnection();
					PreparedStatement statement = connection.prepareStatement(sql)) {

				statement.setString(1, staffId);
				statement.setDate(2, Date.valueOf(date));
				statement.setTime(3, Time.valueOf(start));
				statement.setTime(4, Time.valueOf(end));

				statement.executeUpdate();
			}

			response.sendRedirect(
					"shift-request.jsp?success=1");

		} catch (IllegalArgumentException e) {

			response.sendRedirect(
					"shift-request.jsp?error=input");

		} catch (Exception e) {

			throw new ServletException(
					"シフト希望の登録に失敗しました。", e);
		}
	}
}
