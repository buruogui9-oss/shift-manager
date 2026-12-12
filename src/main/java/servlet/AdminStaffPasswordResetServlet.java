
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
import util.PasswordUtil;

@WebServlet("/admin-reset-staff-password")
public class AdminStaffPasswordResetServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session == null
				|| !"ADMIN".equals(session.getAttribute("role"))) {
			response.sendRedirect("login.jsp");
			return;
		}

		String staffId = request.getParameter("staffId");

		try (Connection conn = DBConnection.getConnection()) {

			String sql = "SELECT staff_id, staff_name FROM staff WHERE staff_id = ?";

			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				ps.setString(1, staffId);

				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						request.setAttribute("staffId", rs.getString("staff_id"));
						request.setAttribute("staffName", rs.getString("staff_name"));
					} else {
						response.sendRedirect("admin-staff-list?error=notfound");
						return;
					}
				}
			}

			request.getRequestDispatcher("/admin-staff-password-reset.jsp")
					.forward(request, response);

		} catch (Exception e) {
			throw new ServletException(e);
		}
	}

	@Override
	protected void doPost(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session == null
				|| !"ADMIN".equals(session.getAttribute("role"))) {
			response.sendRedirect("login.jsp");
			return;
		}

		request.setCharacterEncoding("UTF-8");

		String staffId = request.getParameter("staffId");
		String password = request.getParameter("password");
		String confirmPassword = request.getParameter("confirmPassword");

		if (password == null || password.length() < 4) {
			response.sendRedirect(
					"admin-reset-staff-password?staffId=" + staffId + "&error=length");
			return;
		}

		if (!password.equals(confirmPassword)) {
			response.sendRedirect(
					"admin-reset-staff-password?staffId=" + staffId + "&error=mismatch");
			return;
		}

		try (Connection conn = DBConnection.getConnection()) {

			String sql = "UPDATE staff SET password = ? WHERE staff_id = ?";

			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				ps.setString(1, PasswordUtil.hashPassword(password));
				ps.setString(2, staffId);

				int result = ps.executeUpdate();

				if (result == 0) {
					response.sendRedirect("admin-staff-list?error=notfound");
					return;
				}
			}

			response.sendRedirect("admin-staff-list?success=password");

		} catch (Exception e) {
			throw new ServletException(e);
		}
	}
}
