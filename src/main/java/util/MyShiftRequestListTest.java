
package util;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class MyShiftRequestListTest {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

		IO.println("=== 自分のシフト希望一覧 ===");
		IO.println("スタッフIDを入力してください：");

		String staffId = scanner.nextLine();

		String staffSql = "SELECT staff_name FROM staff " +
				"WHERE staff_id = ? AND is_active = 1";

		String requestSql = "SELECT request_id, work_date, start_time, end_time, status " +
				"FROM shift_request " +
				"WHERE staff_id = ? " +
				"ORDER BY work_date, start_time";

		try (Connection conn = DBConnection.getConnection()) {

			// スタッフの存在確認
			try (PreparedStatement staffPstmt = conn.prepareStatement(staffSql)) {

				staffPstmt.setString(1, staffId);

				try (ResultSet staffRs = staffPstmt.executeQuery()) {

					if (!staffRs.next()) {
						IO.println("有効なスタッフが見つかりません。");
						return;
					}

					IO.println();
					IO.println("スタッフ名：" + staffRs.getString("staff_name"));
				}
			}

			// シフト希望一覧の取得
			try (PreparedStatement pstmt = conn.prepareStatement(requestSql)) {

				pstmt.setString(1, staffId);

				try (ResultSet rs = pstmt.executeQuery()) {

					IO.println();
					IO.println("=== 提出したシフト希望 ===");

					if (!rs.isBeforeFirst()) {
						IO.println("シフト希望はまだ提出されていません。");
						return;
					}

					DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy/MM/dd");

					DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");

					while (rs.next()) {

						String status = rs.getString("status");

						String statusText;

						switch (status) {
						case "PENDING":
							statusText = "確認待ち";
							break;
						case "APPROVED":
							statusText = "承認済み";
							break;
						case "REJECTED":
							statusText = "却下";
							break;
						default:
							statusText = status;
						}

						IO.println("----------------------------");
						IO.println("希望ID：" + rs.getInt("request_id"));
						IO.println("希望日：" +
								rs.getDate("work_date").toLocalDate()
										.format(dateFormat));
						IO.println("時間：" +
								rs.getTime("start_time").toLocalTime()
										.format(timeFormat)
								+ "～" +
								rs.getTime("end_time").toLocalTime()
										.format(timeFormat));
						IO.println("確認状況：" + statusText);
					}

					IO.println("----------------------------");
				}
			}

		} catch (Exception e) {
			IO.println("エラーが発生しました。");
			e.printStackTrace();
		}
	}
}
