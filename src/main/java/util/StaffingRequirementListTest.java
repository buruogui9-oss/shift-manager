
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StaffingRequirementListTest {

	public static void main(String[] args) {

		java.util.Scanner scanner = new java.util.Scanner(System.in);

		IO.println("=== 時間帯別必要人数一覧 ===");
		IO.println("管理者IDを入力してください：");

		String adminId = scanner.nextLine();

		String adminSql = "SELECT staff_id FROM staff " +
				"WHERE staff_id = ? " +
				"AND role = 'ADMIN' AND is_active = 1";

		String sql = "SELECT start_time, end_time, required_count " +
				"FROM staffing_requirement " +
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

			// 必要人数一覧を取得
			try (PreparedStatement pstmt = conn.prepareStatement(sql);
					ResultSet rs = pstmt.executeQuery()) {

				IO.println();
				IO.println("営業時間：17:00～23:00");
				IO.println("------------------------------");

				boolean found = false;

				while (rs.next()) {

					found = true;

					String start = rs.getTime("start_time").toLocalTime().toString();

					String end = rs.getTime("end_time").toLocalTime().toString();

					int count = rs.getInt("required_count");

					IO.println(
							start + "～" + end +
									"　必要人数：" + count + "人");
				}

				if (!found) {
					IO.println("必要人数の設定がありません。");
				}

				IO.println("------------------------------");
			}

		} catch (Exception e) {

			IO.println("エラーが発生しました。");
			e.printStackTrace();
		}
	}
}
