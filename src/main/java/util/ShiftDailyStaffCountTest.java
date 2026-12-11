
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.YearMonth;
import java.util.Scanner;

public class ShiftDailyStaffCountTest {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in);

		IO.println("=== 日別勤務人数集計 ===");
		IO.println("管理者IDを入力してください：");
		String adminId = scanner.nextLine();

		IO.println("年を入力してください（例：2026）：");
		int year = Integer.parseInt(scanner.nextLine());

		IO.println("月を入力してください（例：12）：");
		int month = Integer.parseInt(scanner.nextLine());

		try {
			YearMonth yearMonth = YearMonth.of(year, month);

			String adminSql = "SELECT staff_id FROM staff " +
					"WHERE staff_id = ? " +
					"AND role = 'ADMIN' AND is_active = 1";

			String countSql = "SELECT work_date, COUNT(DISTINCT staff_id) AS staff_count " +
					"FROM shift " +
					"WHERE work_date >= ? AND work_date < ? " +
					"GROUP BY work_date " +
					"ORDER BY work_date";

			try (Connection conn = DBConnection.getConnection()) {

				// 管理者確認
				try (PreparedStatement pstmt = conn.prepareStatement(adminSql)) {

					pstmt.setString(1, adminId);

					try (ResultSet rs = pstmt.executeQuery()) {
						if (!rs.next()) {
							IO.println("管理者として認証できませんでした。");
							return;
						}
					}
				}

				// 日別勤務人数取得
				try (PreparedStatement pstmt = conn.prepareStatement(countSql)) {

					pstmt.setDate(1,
							java.sql.Date.valueOf(yearMonth.atDay(1)));

					pstmt.setDate(2,
							java.sql.Date.valueOf(
									yearMonth.plusMonths(1).atDay(1)));

					try (ResultSet rs = pstmt.executeQuery()) {

						IO.println();
						IO.println("=== " + yearMonth + " 日別勤務人数 ===");

						int totalDays = 0;
						int totalStaffCount = 0;

						while (rs.next()) {

							String date = rs.getDate("work_date")
									.toLocalDate().toString();

							int staffCount = rs.getInt("staff_count");

							IO.println(date + "：" +
									staffCount + "人");

							totalDays++;
							totalStaffCount += staffCount;
						}

						IO.println("----------------------------");
						IO.println("勤務予定日数：" +
								totalDays + "日");

						if (totalDays > 0) {
							double average = (double) totalStaffCount / totalDays;

							IO.println("1日あたりの平均勤務人数：" +
									String.format("%.1f", average) + "人");
						} else {
							IO.println("この月の勤務予定はありません。");
						}
					}
				}
			}

		} catch (Exception e) {
			IO.println("入力内容またはデータベースを確認してください。");
			e.printStackTrace();
		}
	}
}
