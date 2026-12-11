
package util;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.Scanner;

public class MyMonthlySalaryTest {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in);

		IO.println("=== 月間給与見込み ===");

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
				SELECT
				    st.hourly_wage,
				    COALESCE(SUM(
				        TIMESTAMPDIFF(MINUTE, s.start_time, s.end_time)
				    ), 0) AS total_minutes
				FROM STAFF st
				LEFT JOIN SHIFT s
				    ON st.staff_id = s.staff_id
				    AND s.work_date >= ?
				    AND s.work_date < ?
				WHERE st.staff_id = ?
				AND st.is_active = 1
				GROUP BY st.staff_id, st.hourly_wage
				""";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setDate(1, startDate);
			statement.setDate(2, endDate);
			statement.setString(3, staffId);

			try (ResultSet resultSet = statement.executeQuery()) {

				if (resultSet.next()) {

					int hourlyWage = resultSet.getInt("hourly_wage");
					int totalMinutes = resultSet.getInt("total_minutes");

					double totalHours = totalMinutes / 60.0;
					double estimatedSalary = hourlyWage * totalHours;

					IO.println("対象月：" + targetMonth);
					IO.println("時給：" + hourlyWage + "円");
					IO.println("勤務時間：" +
							totalMinutes / 60 + "時間" +
							totalMinutes % 60 + "分");
					IO.println("給与見込み：" +
							Math.round(estimatedSalary) + "円");

				} else {
					IO.println("スタッフが見つかりませんでした。");
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
