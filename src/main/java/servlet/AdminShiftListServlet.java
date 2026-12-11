
package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import util.DBConnection;

@WebServlet("/admin-shifts")
public class AdminShiftListServlet extends HttpServlet {

	@Override
	protected void doGet(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		// 管理者権限を確認
		HttpSession session = request.getSession(false);

		if (session == null
				|| !"ADMIN".equals(session.getAttribute("role"))) {
			response.sendRedirect("login.jsp");
			return;
		}

		// 現在の年月
		java.time.LocalDate today = java.time.LocalDate.now();

		int year;
		int month;

		// 年月の入力チェック
		try {
			String yearParam = request.getParameter("year");
			String monthParam = request.getParameter("month");

			year = yearParam == null
					? today.getYear()
					: Integer.parseInt(yearParam);

			month = monthParam == null
					? today.getMonthValue()
					: Integer.parseInt(monthParam);

			if (year < 2020 || year > 2100
					|| month < 1 || month > 12) {
				response.sendRedirect("admin-shifts?error=1");
				return;
			}

		} catch (NumberFormatException e) {
			response.sendRedirect("admin-shifts?error=1");
			return;
		}

		// 確定シフト一覧を取得するSQL
		String sql = "SELECT s.shift_id, s.staff_id, "
				+ "st.staff_name, s.work_date, "
				+ "s.start_time, s.end_time "
				+ "FROM shift s "
				+ "JOIN staff st ON s.staff_id = st.staff_id "
				+ "WHERE YEAR(s.work_date) = ? "
				+ "AND MONTH(s.work_date) = ? "
				+ "ORDER BY s.work_date ASC, s.start_time ASC";

		// 日別の出勤人数を取得するSQL
		String countSql = "SELECT work_date, "
				+ "COUNT(DISTINCT staff_id) AS staff_count "
				+ "FROM shift "
				+ "WHERE YEAR(work_date) = ? "
				+ "AND MONTH(work_date) = ? "
				+ "GROUP BY work_date "
				+ "ORDER BY work_date ASC";

		try (Connection conn = DBConnection.getConnection()) {

			// 日別の出勤人数を取得
			try (PreparedStatement countPs = conn.prepareStatement(countSql)) {

				countPs.setInt(1, year);
				countPs.setInt(2, month);

				try (ResultSet countRs = countPs.executeQuery()) {

					java.util.List<java.util.Map<String, Object>> dailyCounts = new java.util.ArrayList<>();

					while (countRs.next()) {

						java.util.Map<String, Object> row = new java.util.HashMap<>();

						row.put("workDate",
								countRs.getDate("work_date"));

						row.put("staffCount",
								countRs.getInt("staff_count"));

						dailyCounts.add(row);
					}

					request.setAttribute("dailyCounts", dailyCounts);
				}
			}

			// 確定シフト一覧を取得
			try (PreparedStatement ps = conn.prepareStatement(sql)) {

				ps.setInt(1, year);
				ps.setInt(2, month);

				try (ResultSet rs = ps.executeQuery()) {

					java.util.List<java.util.Map<String, Object>> shifts = new java.util.ArrayList<>();

					while (rs.next()) {

						java.util.Map<String, Object> row = new java.util.HashMap<>();

						row.put("shiftId", rs.getInt("shift_id"));
						row.put("staffId", rs.getString("staff_id"));
						row.put("staffName", rs.getString("staff_name"));
						row.put("workDate", rs.getDate("work_date"));
						row.put("startTime", rs.getTime("start_time"));
						row.put("endTime", rs.getTime("end_time"));

						shifts.add(row);
					}
					// 勤務日ごとに時間帯別の出勤人数を集計
					Map<String, List<Map<String, Object>>> shiftsByDate = new TreeMap<>();

					for (Map<String, Object> shift : shifts) {

						String workDate = shift.get("workDate").toString();

						shiftsByDate.computeIfAbsent(
								workDate, key -> new ArrayList<>()).add(shift);
					}

					List<Map<String, Object>> slotCounts = new ArrayList<>();

					for (String workDate : shiftsByDate.keySet()) {

						List<Map<String, Object>> dailyShifts = shiftsByDate.get(workDate);

						TreeSet<LocalTime> boundaries = new TreeSet<>();

						for (Map<String, Object> shift : dailyShifts) {

							Time startTime = (Time) shift.get("startTime");
							Time endTime = (Time) shift.get("endTime");

							LocalTime start = startTime.toLocalTime();
							LocalTime end = endTime.toLocalTime();

							if (end.isAfter(start)) {
								boundaries.add(start);
								boundaries.add(end);
							}
						}

						List<LocalTime> timeList = new ArrayList<>(boundaries);

						for (int i = 0; i < timeList.size() - 1; i++) {

							LocalTime slotStart = timeList.get(i);
							LocalTime slotEnd = timeList.get(i + 1);

							int staffCount = 0;

							for (Map<String, Object> shift : dailyShifts) {

								Time startTime = (Time) shift.get("startTime");
								Time endTime = (Time) shift.get("endTime");

								LocalTime start = startTime.toLocalTime();
								LocalTime end = endTime.toLocalTime();

								if (!start.isAfter(slotStart)
										&& end.isAfter(slotStart)) {
									staffCount++;
								}
							}

							Map<String, Object> slot = new HashMap<>();

							slot.put("workDate", workDate);
							slot.put("startTime", slotStart);
							slot.put("endTime", slotEnd);
							slot.put("staffCount", staffCount);

							slotCounts.add(slot);
						}
					}

					request.setAttribute("shifts", shifts);
					request.setAttribute("slotCounts", slotCounts);
				}
			}

			// 選択した年月をJSPに渡す
			request.setAttribute("selectedYear", year);
			request.setAttribute("selectedMonth", month);

			// JSPに画面表示を任せる
			request.getRequestDispatcher("/admin-shifts.jsp")
					.forward(request, response);

		} catch (Exception e) {

			throw new ServletException(
					"確定シフト一覧の取得に失敗しました。", e);
		}
	}
}
