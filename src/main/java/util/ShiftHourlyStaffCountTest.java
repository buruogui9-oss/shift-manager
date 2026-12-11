
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class ShiftHourlyStaffCountTest {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in);

		IO.println("=== 時間帯別勤務人数集計 ===");
		IO.println("管理者IDを入力してください：");
		String adminId = scanner.nextLine();

		IO.println("集計する日付を入力してください（例：2026-12-10）：");
		LocalDate date = LocalDate.parse(scanner.nextLine());

		String adminSql = "SELECT staff_id FROM staff " +
				"WHERE staff_id = ? AND role = 'ADMIN' " +
				"AND is_active = 1";

		String shiftSql = "SELECT start_time, end_time, COUNT(DISTINCT staff_id) AS staff_count " +
				"FROM shift " +
				"WHERE work_date = ? " +
				"GROUP BY start_time, end_time " +
				"ORDER BY start_time";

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

			// 指定日の勤務人数取得
			try (PreparedStatement pstmt = conn.prepareStatement(shiftSql)) {

				pstmt.setDate(1, java.sql.Date.valueOf(date));

				try (ResultSet rs = pstmt.executeQuery()) {

					IO.println();
					IO.println("=== " + date + " の勤務人数 ===");

					DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");

					boolean found = false;

					while (rs.next()) {

						LocalTime start = rs.getTime("start_time")
								.toLocalTime();

						LocalTime end = rs.getTime("end_time")
								.toLocalTime();

						int count = rs.getInt("staff_count");

						IO.println(
								start.format(timeFormat) + "～" +
										end.format(timeFormat) + "：" +
										count + "人");

						found = true;
					}

					if (!found) {
						IO.println("この日の勤務予定はありません。");
					}
				}
			}

		} catch (Exception e) {
			IO.println("入力内容またはデータベースを確認してください。");
			e.printStackTrace();
		}
	}
}
