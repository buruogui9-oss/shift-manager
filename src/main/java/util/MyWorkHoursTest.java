package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;

public class MyWorkHoursTest {

	public static void main(String[] args) {

		IO.println("===== 今月の勤務時間 =====");

		IO.println("スタッフIDを入力してください：");
		String staffId = IO.readln();

		YearMonth currentMonth = YearMonth.now();

		String sql = """
				SELECT
				    COUNT(*) AS shift_count,
				    COALESCE(
				        SUM(TIMESTAMPDIFF(MINUTE, start_time, end_time)),
				        0
				    ) AS total_minutes
				FROM SHIFT
				WHERE staff_id = ?
				  AND work_date >= ?
				  AND work_date < ?
				""";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, staffId);
			statement.setDate(2,
					java.sql.Date.valueOf(currentMonth.atDay(1)));
			statement.setDate(3,
					java.sql.Date.valueOf(currentMonth.plusMonths(1).atDay(1)));

			try (ResultSet resultSet = statement.executeQuery()) {

				if (resultSet.next()) {

					int shiftCount = resultSet.getInt("shift_count");

					int totalMinutes = resultSet.getInt("total_minutes");

					int hours = totalMinutes / 60;
					int minutes = totalMinutes % 60;

					IO.println("対象月：" + currentMonth);
					IO.println("勤務日数：" + shiftCount + "日");
					IO.println("合計勤務時間：" +
							hours + "時間" + minutes + "分");
				}
			}

		} catch (SQLException e) {
			IO.println("勤務時間の取得に失敗しました。");
			e.printStackTrace();
		}
	}
}
