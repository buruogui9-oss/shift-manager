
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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

	@Override
	protected void doPost(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");
		response.setContentType("text/html; charset=UTF-8");

		String staffId = request.getParameter("staffId");
		String password = request.getParameter("password");

		String sql = """
				SELECT password, staff_name, role, is_active
				FROM STAFF
				WHERE staff_id = ?
				""";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, staffId);

			try (ResultSet resultSet = statement.executeQuery()) {

				if (resultSet.next()) {

					String storedHash = resultSet.getString("password");
					String staffName = resultSet.getString("staff_name");
					String role = resultSet.getString("role");
					boolean isActive = resultSet.getBoolean("is_active");

					if (isActive &&
							PasswordUtil.verifyPassword(
									password, storedHash)) {

						HttpSession session = request.getSession();
						session.setAttribute("staffId", staffId);
						session.setAttribute("staffName", staffName);
						session.setAttribute("role", role);

						response.sendRedirect(
								request.getContextPath() + "/index.jsp");
						return;
					}
				}

				response.sendRedirect(
						request.getContextPath() + "/login.jsp?error=1");
			}

		} catch (Exception e) {

		    e.printStackTrace();

		    throw new ServletException(
		            "ログイン処理でエラーが発生しました。", e);

		}
	}
}
