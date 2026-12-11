
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.TreeSet;

public class ShiftStaffShortageTest {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in);

		IO.println("=== 時間帯別人手不足チェック ===");
		IO.println("管理者IDを入力してください：");
		String adminId = scanner.nextLine();

		IO.println("確認する日付を入力してください（例：2026-12-10）：");
		LocalDate date = LocalDate.parse(scanner.nextLine());

		IO.println("必要な勤務人数を入力してください：");
		int requiredCount = Integer.parseInt(scanner.nextLine());

		if (requiredCount <= 0) {
			IO.println("必要人数は1人以上を入力してください。");
			return;
		}

		String adminSql = "SELECT staff_id FROM staff " +
				"WHERE staff_id = ? AND role = 'ADMIN' " +
				"AND is_active = 1";

		String shiftSql = "SELECT start_time, end_time " +
				"FROM shift WHERE work_date = ?";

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

			List<LocalTime[]> shifts = new ArrayList<>();
			TreeSet<LocalTime> timePoints = new TreeSet<>();

			// シフト取得
			try (PreparedStatement pstmt = conn.prepareStatement(shiftSql)) {

				pstmt.setDate(1, java.sql.Date.valueOf(date));

				try (ResultSet rs = pstmt.executeQuery()) {

					while (rs.next()) {

						LocalTime start = rs.getTime("start_time")
								.toLocalTime();

						LocalTime end = rs.getTime("end_time")
								.toLocalTime();

						if (!end.isAfter(start)) {
							continue;
						}

						shifts.add(new LocalTime[] { start, end });
						timePoints.add(start);
						timePoints.add(end);
					}
				}
			}

			IO.println();
			IO.println("=== " + date + " 人手不足チェック ===");
			IO.println("必要人数：" + requiredCount + "人");

			if (shifts.isEmpty()) {
				IO.println("この日の勤務予定はありません。");
				return;
			}

			List<LocalTime> points = new ArrayList<>(timePoints);

			DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm");

			boolean shortageFound = false;

			for (int i = 0; i < points.size() - 1; i++) {

				LocalTime slotStart = points.get(i);
				LocalTime slotEnd = points.get(i + 1);

				int actualCount = 0;

				for (LocalTime[] shift : shifts) {

					if (!shift[0].isAfter(slotStart)
							&& shift[1].isAfter(slotStart)) {
						actualCount++;
					}
				}

				IO.println("----------------------------");
				IO.println(
						slotStart.format(format) + "～" +
								slotEnd.format(format));
				IO.println("勤務人数：" + actualCount + "人");

				if (actualCount < requiredCount) {
					int shortage = requiredCount - actualCount;

					IO.println("判定：人手不足（あと" +
							shortage + "人必要）");

					shortageFound = true;

				} else {
					IO.println("判定：必要人数を確保");
				}
			}

			IO.println("----------------------------");

			if (shortageFound) {
				IO.println("人手不足の時間帯があります。");
			} else {
				IO.println("すべての時間帯で必要人数を確保しています。");
			}

		} catch (Exception e) {
			IO.println("入力内容またはデータベースを確認してください。");
			e.printStackTrace();
		}
	}
}
