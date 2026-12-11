
package util;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class MyMonthlyShiftTest {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in);

		IO.println("=== 自分の月間シフト ===");

		IO.println("スタッフIDを入力してください：");
		String staffId = scanner.nextLine();

		int year;
		int month;

		try {
			IO.println("年を入力してください：");
			year = Integer.parseInt(scanner.nextLine());

			IO.println("月を入力してください：");
			month = Integer.parseInt(scanner.nextLine());

		} catch (NumberFormatException e) {
			IO.println("年と月は数字で入力してください。");
			return;
		}

		YearMonth targetMonth;

		try {
			targetMonth = YearMonth.of(year, month);
		} catch (Exception e) {
			IO.println("正しい年月を入力してください。");
			return;
		}

		Date startDate = Date.valueOf(targetMonth.atDay(1));
		Date endDate = Date.valueOf(targetMonth.plusMonths(1).atDay(1));

		String sql = """
				SELECT work_date, start_time, end_time,
				       TIMESTAMPDIFF(MINUTE, start_time, end_time) AS work_minutes
				FROM SHIFT
				WHERE staff_id = ?
				AND work_date >= ?
				AND work_date < ?
				ORDER BY work_date, start_time
				""";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, staffId);
			statement.setDate(2, startDate);
			statement.setDate(3, endDate);

			try (ResultSet resultSet = statement.executeQuery()) {

				DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");

				DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

				IO.println("=== " + targetMonth + " の自分のシフト ===");

				boolean found = false;
				int totalMinutes = 0;

				while (resultSet.next()) {

					found = true;

					String workDate = resultSet.getDate("work_date")
							.toLocalDate()
							.format(dateFormatter);

					String startTime = resultSet.getTime("start_time")
							.toLocalTime()
							.format(timeFormatter);

					String endTime = resultSet.getTime("end_time")
							.toLocalTime()
							.format(timeFormatter);

					int workMinutes = resultSet.getInt("work_minutes");
					totalMinutes += workMinutes;

					IO.println("勤務日：" + workDate);
					IO.println("勤務時間：" + startTime + "～" + endTime);
					IO.println("------------------------");
				}

				if (found) {
					int hours = totalMinutes / 60;
					int minutes = totalMinutes % 60;

					IO.println("勤務日数：" + countShifts(staffId, startDate, endDate, connection) + "日");
					IO.println("月間勤務時間：" + hours + "時間" + minutes + "分");
				} else {
					IO.println("この月のシフトはありません。");
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private static int countShifts(
			String staffId, Date startDate, Date endDate,
			Connection connection) throws SQLException {

		String sql = """
				SELECT COUNT(*)
				FROM SHIFT
				WHERE staff_id = ?
				AND work_date >= ?
				AND work_date < ?
				""";

		try (PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, staffId);
			statement.setDate(2, startDate);
			statement.setDate(3, endDate);

			try (ResultSet resultSet = statement.executeQuery()) {
				resultSet.next();
				return resultSet.getInt(1);
			}
		}
	}
}
