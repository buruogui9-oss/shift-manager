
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

@WebServlet("/admin-shift-requests")
public class AdminShiftRequestServlet extends HttpServlet {

	// 管理者向けシフト希望一覧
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

		String sql = "SELECT r.request_id, r.staff_id, s.staff_name, "
				+ "r.work_date, r.start_time, r.end_time, r.status "
				+ "FROM shift_request r "
				+ "JOIN staff s ON r.staff_id = s.staff_id "
				+ "ORDER BY r.work_date DESC, r.start_time";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			request.setAttribute("shiftRequests", rs);

			request.getRequestDispatcher(
					"/admin-shift-requests.jsp")
					.forward(request, response);

		} catch (Exception e) {
			throw new ServletException(
					"シフト希望一覧の取得に失敗しました。", e);
		}
	}

	// 承認・却下処理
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

		String requestId = request.getParameter("requestId");
		String status = request.getParameter("status");

		if (!"APPROVED".equals(status)
				&& !"REJECTED".equals(status)) {
			response.sendRedirect("admin-shift-requests?error=1");
			return;
		}

		try {
			int id = Integer.parseInt(requestId);

			String sql = "UPDATE shift_request "
					+ "SET status = ? "
					+ "WHERE request_id = ? "
					+ "AND status = 'PENDING'";

			try (Connection conn = DBConnection.getConnection();
					PreparedStatement ps = conn.prepareStatement(sql)) {

				ps.setString(1, status);
				ps.setInt(2, id);

				int result = ps.executeUpdate();

				if (result == 0) {
					response.sendRedirect(
							"admin-shift-requests?error=1");
					return;
				}
			}

			response.sendRedirect(
					"admin-shift-requests?success=1");

		} catch (NumberFormatException e) {
			response.sendRedirect("admin-shift-requests?error=1");

		} catch (Exception e) {
			throw new ServletException(
					"シフト希望の更新に失敗しました。", e);
		}
	}
}
