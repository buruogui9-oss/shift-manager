
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class StaffTest {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in);

		IO.println("=== スタッフ一覧 ===");
		IO.println("管理者IDを入力してください：");

		String adminId = scanner.nextLine();

		String adminSql = "SELECT staff_id FROM staff " +
				"WHERE staff_id = ? " +
				"AND role = 'ADMIN' AND is_active = 1";

		String staffSql = "SELECT staff_id, staff_name, hourly_wage, role, is_active " +
				"FROM staff " +
				"ORDER BY staff_id";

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

			// スタッフ一覧取得
			try (PreparedStatement pstmt = conn.prepareStatement(staffSql);
					ResultSet rs = pstmt.executeQuery()) {

				IO.println();
				IO.println("=== 登録スタッフ一覧 ===");

				int count = 0;

				while (rs.next()) {

					String role = rs.getString("role");

					String roleText = "ADMIN".equals(role) ? "管理者" : "スタッフ";

					String activeText = rs.getBoolean("is_active")
							? "利用中"
							: "利用停止";

					IO.println("----------------------------");
					IO.println("スタッフID：" +
							rs.getString("staff_id"));
					IO.println("スタッフ名：" +
							rs.getString("staff_name"));
					IO.println("時給：" +
							rs.getInt("hourly_wage") + "円");
					IO.println("権限：" + roleText);
					IO.println("利用状態：" + activeText);

					count++;
				}

				IO.println("----------------------------");
				IO.println("登録人数：" + count + "人");
			}

		} catch (Exception e) {
			IO.println("エラーが発生しました。");
			e.printStackTrace();
		}
	}
}
