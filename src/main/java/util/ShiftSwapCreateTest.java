
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class ShiftSwapCreateTest {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(
				new java.io.InputStreamReader(
						System.in,
						java.nio.charset.StandardCharsets.UTF_8));
		IO.println("スタッフIDを入力してください：");
		String staffId = scanner.nextLine();

		IO.println("募集するシフトIDを入力してください：");
		String shiftIdText = scanner.nextLine();

		int shiftId;

		try {
			shiftId = Integer.parseInt(shiftIdText);
		} catch (NumberFormatException e) {
			IO.println("シフトIDは数字で入力してください。");
			return;
		}

		IO.println("募集メッセージを入力してください：");

		String message = scanner.nextLine();
		IO.println("入力内容の確認：" + message);

		if (staffId.isBlank()) {
			IO.println("スタッフIDを入力してください。");
			return;
		}

		String checkSql = """
				SELECT shift_id
				FROM SHIFT
				WHERE shift_id = ?
				  AND staff_id = ?
				""";

		String insertSql = """
				INSERT INTO SHIFT_SWAP
				    (shift_id, staff_id, message)
				VALUES (?, ?, ?)
				""";

		try (Connection connection = DBConnection.getConnection()) {

			// 自分のシフトか確認
			try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {

				checkStatement.setInt(1, shiftId);
				checkStatement.setString(2, staffId);

				try (ResultSet result = checkStatement.executeQuery()) {

					if (!result.next()) {
						IO.println("指定したシフトが見つからないか、自分のシフトではありません。");
						return;
					}
				}
			}

			// 交換募集を登録
			try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {

				insertStatement.setInt(1, shiftId);
				insertStatement.setString(2, staffId);
				insertStatement.setString(3, message);

				int count = insertStatement.executeUpdate();

				if (count > 0) {
					IO.println("シフト交換の募集を投稿しました！");
				} else {
					IO.println("投稿できませんでした。");
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
