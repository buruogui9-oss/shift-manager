
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalTime;

public class StaffingRequirementTest {

	public static void main(String[] args) {

		IO.println("=== 時間帯別必要人数設定 ===");
		IO.println("管理者IDを入力してください：");

		String adminId = new java.util.Scanner(System.in).nextLine();

		String adminSql = "SELECT staff_id FROM staff " +
				"WHERE staff_id = ? " +
				"AND role = 'ADMIN' AND is_active = 1";

		String createTableSql = "CREATE TABLE IF NOT EXISTS staffing_requirement (" +
				"requirement_id INT AUTO_INCREMENT PRIMARY KEY, " +
				"start_time TIME NOT NULL, " +
				"end_time TIME NOT NULL, " +
				"required_count INT NOT NULL, " +
				"created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
				")";

		String deleteSql = "DELETE FROM staffing_requirement";

		String insertSql = "INSERT INTO staffing_requirement " +
				"(start_time, end_time, required_count) " +
				"VALUES (?, ?, ?)";

		// 基本の営業時間と必要人数
		String[] startTimes = {
				"17:00", "18:00", "19:00", "22:00"
		};

		String[] endTimes = {
				"18:00", "19:00", "22:00", "23:00"
		};

		int[] requiredCounts = {
				1, 2, 3, 2
		};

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

			// テーブル作成
			try (PreparedStatement pstmt = conn.prepareStatement(createTableSql)) {

				pstmt.executeUpdate();
			}

			// 登録内容をまとめて更新
			conn.setAutoCommit(false);

			try {

				// 古い設定を削除
				try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {

					pstmt.executeUpdate();
				}

				// 新しい設定を登録
				try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {

					for (int i = 0; i < startTimes.length; i++) {

						pstmt.setTime(
								1,
								Time.valueOf(
										LocalTime.parse(startTimes[i])));

						pstmt.setTime(
								2,
								Time.valueOf(
										LocalTime.parse(endTimes[i])));

						pstmt.setInt(3, requiredCounts[i]);

						pstmt.executeUpdate();
					}
				}

				conn.commit();

				IO.println();
				IO.println("必要人数の設定が完了しました！");
				IO.println();

				for (int i = 0; i < startTimes.length; i++) {
					IO.println(
							startTimes[i] + "～" +
									endTimes[i] + "：" +
									requiredCounts[i] + "人");
				}

			} catch (Exception e) {

				conn.rollback();
				throw e;
			}

		} catch (Exception e) {

			IO.println("エラーが発生しました。");
			e.printStackTrace();
		}
	}
}
