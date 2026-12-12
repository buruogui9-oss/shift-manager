
package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import util.DBConnection;

@WebServlet("/admin-edit-staff")
public class AdminStaffEditServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session == null
				|| session.getAttribute("staffId") == null
				|| !"ADMIN".equals(session.getAttribute("role"))) {
			response.sendRedirect("login.jsp");
			return;
		}

		String staffId = request.getParameter("staffId");

		if (staffId == null || staffId.isBlank()) {
			response.sendRedirect("admin-staff-list");
			return;
		}

		String sql = "SELECT staff_id, staff_name, hourly_wage, is_active "
				+ "FROM staff WHERE staff_id = ?";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, staffId);

			try (ResultSet rs = pstmt.executeQuery()) {

				if (!rs.next()) {
					response.sendRedirect(
							"admin-staff-list?error=notfound");
					return;
				}

				Map<String, Object> staff = new HashMap<>();

				staff.put("staffId", rs.getString("staff_id"));
				staff.put("staffName", rs.getString("staff_name"));
				staff.put("hourlyWage", rs.getInt("hourly_wage"));
				staff.put("isActive", rs.getBoolean("is_active"));

				request.setAttribute("staff", staff);
			}

			request.getRequestDispatcher("/admin-staff-edit.jsp")
					.forward(request, response);

		} catch (Exception e) {
			e.printStackTrace();
			throw new ServletException("スタッフ情報の取得に失敗しました。", e);
		}
	}

	@Override
	protected void doPost(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		HttpSession session = request.getSession(false);

		if (session == null
				|| session.getAttribute("staffId") == null
				|| !"ADMIN".equals(session.getAttribute("role"))) {
			response.sendRedirect("login.jsp");
			return;
		}

		String staffId = request.getParameter("staffId");
		String staffName = request.getParameter("staffName");
		String hourlyWageText = request.getParameter("hourlyWage");
		String activeText = request.getParameter("isActive");

		if (staffId == null || staffName == null
				|| hourlyWageText == null
				|| staffId.isBlank() || staffName.isBlank()
				|| hourlyWageText.isBlank()) {
			response.sendRedirect(
					"admin-edit-staff?staffId=" + staffId + "&error=empty");
			return;
		}

		staffId = staffId.trim();
		staffName = staffName.trim();

		if (staffName.length() > 255) {
			response.sendRedirect(
					"admin-edit-staff?staffId=" + staffId + "&error=length");
			return;
		}

		try {
			int hourlyWage = Integer.parseInt(hourlyWageText);
			boolean isActive = "true".equals(activeText);

			if (hourlyWage <= 0) {
				response.sendRedirect(
						"admin-edit-staff?staffId=" + staffId + "&error=wage");
				return;
			}

			// ログイン中の管理者自身は無効にできない
			String loginStaffId = (String) session.getAttribute("staffId");

			if (staffId.equals(loginStaffId) && !isActive) {
				response.sendRedirect(
						"admin-edit-staff?staffId=" + staffId + "&error=self");
				return;
			}

			String sql = "UPDATE staff SET staff_name = ?, "
					+ "hourly_wage = ?, is_active = ? "
					+ "WHERE staff_id = ?";

			try (Connection conn = DBConnection.getConnection();
					PreparedStatement pstmt = conn.prepareStatement(sql)) {

				pstmt.setString(1, staffName);
				pstmt.setInt(2, hourlyWage);
				pstmt.setBoolean(3, isActive);
				pstmt.setString(4, staffId);

				int result = pstmt.executeUpdate();

				if (result == 0) {
					response.sendRedirect(
							"admin-staff-list?error=notfound");
					return;
				}
			}

			response.sendRedirect(
					"admin-staff-list?success=updated");

		} catch (NumberFormatException e) {
			response.sendRedirect(
					"admin-edit-staff?staffId=" + staffId + "&error=wage");

		} catch (Exception e) {
			e.printStackTrace();
			response.sendRedirect(
					"admin-edit-staff?staffId=" + staffId + "&error=1");
		}
	}
}
