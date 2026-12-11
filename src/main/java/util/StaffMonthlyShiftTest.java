
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class StaffMonthlyShiftTest {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in);

		IO.println("=== 管理者向けスタッフ別月間シフト一覧 ===");

		IO.println("管理者IDを入力してください：");
		String adminId = scanner.nextLine();

		IO.println("対象スタッフIDを入力してください：");
		String staffId = scanner.nextLine();

		IO.println("年を入力してください（例：2026）：");
		int year = Integer.parseInt(scanner.nextLine());

		IO.println("月を入力してください（例：12）：");
		int month = Integer.parseInt(scanner.nextLine());

		try {
			YearMonth yearMonth = YearMonth.of(year, month);

			String adminSql = "SELECT staff_name FROM staff " +
					"WHERE staff_id = ? AND role = 'ADMIN' " +
					"AND is_active = 1";

			String staffSql = "SELECT staff_name FROM staff " +
					"WHERE staff_id = ? AND role = 'STAFF' " +
					"AND is_active = 1";

			String shiftSql = "SELECT work_date, start_time, end_time " +
					"FROM shift " +
					"WHERE staff_id = ? " +
					"AND work_date >= ? AND work_date < ? " +
					"ORDER BY work_date, start_time";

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

				// スタッフ確認
				try (PreparedStatement pstmt = conn.prepareStatement(staffSql)) {

					pstmt.setString(1, staffId);

					try (ResultSet rs = pstmt.executeQuery()) {
						if (!rs.next()) {
							IO.println("有効なスタッフが見つかりません。");
							return;
						}

						IO.println();
						IO.println("スタッフ名：" +
								rs.getString("staff_name"));
					}
				}

				// 月間シフト取得
				try (PreparedStatement pstmt = conn.prepareStatement(shiftSql)) {

					pstmt.setString(1, staffId);
					pstmt.setDate(2,
							java.sql.Date.valueOf(yearMonth.atDay(1)));
					pstmt.setDate(3,
							java.sql.Date.valueOf(
									yearMonth.plusMonths(1).atDay(1)));

					try (ResultSet rs = pstmt.executeQuery()) {

						IO.println();
						IO.println("=== " + yearMonth.format(
								DateTimeFormatter.ofPattern("yyyy年MM月"))
								+ " の勤務予定 ===");

						DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy/MM/dd");

						DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");

						int count = 0;
						int totalMinutes = 0;

						while (rs.next()) {

							String workDate = rs.getDate("work_date")
									.toLocalDate().format(dateFormat);

							String startTime = rs.getTime("start_time")
									.toLocalTime().format(timeFormat);

							String endTime = rs.getTime("end_time")
									.toLocalTime().format(timeFormat);

							long minutes = java.time.Duration.between(
									rs.getTime("start_time").toLocalTime(),
									rs.getTime("end_time").toLocalTime()).toMinutes();

							totalMinutes += (int) minutes;
							count++;

							IO.println(workDate + "：" +
									startTime + "～" + endTime);
						}

						IO.println("----------------------------");
						IO.println("勤務日数：" + count + "日");
						IO.println("合計勤務時間：" +
								(totalMinutes / 60) + "時間" +
								(totalMinutes % 60) + "分");

						if (count == 0) {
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
