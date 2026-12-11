
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;

public class StaffingShortageCheckTest {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in);

		IO.println("=== 時間帯別スタッフ不足確認 ===");
		IO.println("管理者IDを入力してください：");

		String adminId = scanner.nextLine();

		String adminSql = "SELECT staff_id FROM staff " +
				"WHERE staff_id = ? " +
				"AND role = 'ADMIN' AND is_active = 1";

		String requirementSql = "SELECT start_time, end_time, required_count " +
				"FROM staffing_requirement " +
				"ORDER BY start_time";

		String shiftSql = "SELECT COUNT(DISTINCT staff_id) AS staff_count " +
				"FROM shift " +
				"WHERE work_date = ? " +
				"AND start_time <= ? " +
				"AND end_time >= ?";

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

			IO.println("確認する日付を入力してください（例：2026-12-11）：");

			LocalDate workDate = LocalDate.parse(scanner.nextLine());

			IO.println();
			IO.println("=== " + workDate + " のスタッフ不足確認 ===");

			boolean found = false;

			try (PreparedStatement requirementPstmt = conn.prepareStatement(requirementSql);
					ResultSet requirementRs = requirementPstmt.executeQuery()) {

				while (requirementRs.next()) {

					found = true;

					LocalTime startTime = requirementRs.getTime("start_time").toLocalTime();

					LocalTime endTime = requirementRs.getTime("end_time").toLocalTime();

					int requiredCount = requirementRs.getInt("required_count");

					int actualCount = 0;

					// 対象時間帯に勤務できるスタッフ数を取得
					try (PreparedStatement shiftPstmt = conn.prepareStatement(shiftSql)) {

						shiftPstmt.setDate(
								1,
								java.sql.Date.valueOf(workDate));

						shiftPstmt.setTime(
								2,
								java.sql.Time.valueOf(startTime));

						shiftPstmt.setTime(
								3,
								java.sql.Time.valueOf(endTime));

						try (ResultSet shiftRs = shiftPstmt.executeQuery()) {

							if (shiftRs.next()) {
								actualCount = shiftRs.getInt("staff_count");
							}
						}
					}

					IO.println();
					IO.println(
							startTime + "～" + endTime);

					IO.println("必要人数：" + requiredCount + "人");
					IO.println("実際の人数：" + actualCount + "人");

					if (actualCount >= requiredCount) {

						IO.println("判定：OK");

					} else {

						IO.println(
								"判定：不足 " +
										(requiredCount - actualCount) +
										"人");
					}
				}
			}

			if (!found) {
				IO.println("必要人数の設定がありません。");
			}

			IO.println();
			IO.println("スタッフ不足確認が完了しました！");

		} catch (Exception e) {

			IO.println("エラーが発生しました。");
			e.printStackTrace();
		}
	}
}
