
package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import util.DBConnection;

@WebServlet("/admin-staff-list")
public class AdminStaffListServlet extends HttpServlet {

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

		List<Map<String, Object>> staffList = new ArrayList<>();

		String sql = "SELECT staff_id, staff_name, hourly_wage, role, is_active "
				+ "FROM staff "
				+ "ORDER BY role, staff_id";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql);
				ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {

				Map<String, Object> staff = new HashMap<>();

				staff.put("staffId", rs.getString("staff_id"));
				staff.put("staffName", rs.getString("staff_name"));
				staff.put("hourlyWage", rs.getInt("hourly_wage"));
				staff.put("role", rs.getString("role"));
				staff.put("isActive", rs.getBoolean("is_active"));

				staffList.add(staff);
			}

			request.setAttribute("staffList", staffList);

			request.getRequestDispatcher("/admin-staff-list.jsp")
					.forward(request, response);

		} catch (Exception e) {
			e.printStackTrace();
			throw new ServletException("スタッフ一覧の取得に失敗しました。", e);
		}
	}
}
