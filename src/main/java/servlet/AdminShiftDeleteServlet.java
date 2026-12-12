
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

@WebServlet("/admin-delete-shift")
public class AdminShiftDeleteServlet extends HttpServlet {

	@Override
	protected void doPost(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session == null
				|| session.getAttribute("staffId") == null
				|| !"ADMIN".equals(session.getAttribute("role"))) {

			response.sendRedirect("login.jsp");
			return;
		}

		String shiftIdText = request.getParameter("shiftId");

		try {
			int shiftId = Integer.parseInt(shiftIdText);

			try (Connection conn = DBConnection.getConnection()) {

				conn.setAutoCommit(false);

				try {
					String staffId;
					String workDate;
					String startTime;
					String endTime;

					// 削除対象のシフトを取得
					String selectSql = "SELECT staff_id, work_date, start_time, end_time "
							+ "FROM shift WHERE shift_id = ?";

					try (PreparedStatement pstmt = conn.prepareStatement(selectSql)) {

						pstmt.setInt(1, shiftId);

						try (ResultSet rs = pstmt.executeQuery()) {

							if (!rs.next()) {
								conn.rollback();
								response.sendRedirect(
										"admin-shifts?error=notfound");
								return;
							}

							staffId = rs.getString("staff_id");
							workDate = rs.getString("work_date");
							startTime = rs.getString("start_time");
							endTime = rs.getString("end_time");
						}
					}

					// シフト交換の募集が存在するか確認
					String checkSql = "SELECT COUNT(*) FROM shift_swap "
							+ "WHERE shift_id = ?";

					try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {

						pstmt.setInt(1, shiftId);

						try (ResultSet rs = pstmt.executeQuery()) {
							rs.next();

							if (rs.getInt(1) > 0) {
								conn.rollback();
								response.sendRedirect(
										"admin-shifts?error=hasSwap");
								return;
							}
						}
					}

					// シフトを削除
					String deleteSql = "DELETE FROM shift WHERE shift_id = ?";

					try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {

						pstmt.setInt(1, shiftId);
						pstmt.executeUpdate();
					}

					// 元のシフト希望があれば承認済みに戻す
					String updateSql = "UPDATE shift_request SET status = 'APPROVED' "
							+ "WHERE staff_id = ? "
							+ "AND work_date = ? "
							+ "AND start_time = ? "
							+ "AND end_time = ? "
							+ "AND status = 'CONVERTED'";

					try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {

						pstmt.setString(1, staffId);
						pstmt.setString(2, workDate);
						pstmt.setString(3, startTime);
						pstmt.setString(4, endTime);
						pstmt.executeUpdate();
					}

					conn.commit();

					response.sendRedirect(
							"admin-shifts?success=deleted");

				} catch (Exception e) {
					conn.rollback();
					throw e;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.sendRedirect("admin-shifts?error=1");
		}
	}
}
