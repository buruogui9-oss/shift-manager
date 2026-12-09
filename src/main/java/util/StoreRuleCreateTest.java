
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StoreRuleCreateTest {

    public static void main(String[] args) {

        IO.println("管理者のスタッフIDを入力してください：");
        String staffId = IO.readln();

        IO.println("ルールのタイトルを入力してください：");
        String title = IO.readln();

        IO.println("ルールの内容を入力してください：");
        String content = IO.readln();

        if (staffId.isBlank() || title.isBlank() || content.isBlank()) {
            IO.println("すべての項目を入力してください。");
            return;
        }

        String checkSql = """
                SELECT role, is_active
                FROM STAFF
                WHERE staff_id = ?
                """;

        String insertSql = """
                INSERT INTO STORE_RULE
                    (title, content, updated_by)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection()) {

            // 管理者かどうかを確認
            try (PreparedStatement checkStatement =
                    connection.prepareStatement(checkSql)) {

                checkStatement.setString(1, staffId);

                try (ResultSet result = checkStatement.executeQuery()) {

                    if (!result.next()
                            || !"ADMIN".equals(result.getString("role"))
                            || result.getInt("is_active") != 1) {

                        IO.println("有効な管理者ではありません。");
                        return;
                    }
                }
            }

            // 店舗ルールを登録
            try (PreparedStatement insertStatement =
                    connection.prepareStatement(insertSql)) {

                insertStatement.setString(1, title);
                insertStatement.setString(2, content);
                insertStatement.setString(3, staffId);

                int count = insertStatement.executeUpdate();

                if (count > 0) {
                    IO.println("店舗ルールを登録しました！");
                } else {
                    IO.println("登録できませんでした。");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
