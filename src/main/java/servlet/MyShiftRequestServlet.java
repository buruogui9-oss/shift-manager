
package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import util.DBConnection;

@WebServlet("/my-shift-requests")
public class MyShiftRequestServlet extends HttpServlet {

	@Override
	protected void doGet(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session == null
				|| session.getAttribute("staffId") == null
				|| !"STAFF".equals(session.getAttribute("role"))) {

			response.sendRedirect("login.jsp");
			return;
		}

		String staffId = (String) session.getAttribute("staffId");

		String sql = "SELECT request_id, work_date, start_time, "
				+ "end_time, status "
				+ "FROM shift_request "
				+ "WHERE staff_id = ? "
				+ "ORDER BY work_date DESC, start_time DESC";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, staffId);

			try (ResultSet rs = ps.executeQuery()) {
				request.setAttribute("shiftRequests", rs);
				request.getRequestDispatcher(
						"/my-shift-requests.jsp")
						.forward(request, response);
			}

		} catch (Exception e) {
			throw new ServletException(
					"シフト希望一覧の取得に失敗しました。", e);
		}
	}
}
