
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StoreRuleUpdateTest {

    public static void main(String[] args) {

        IO.println("管理者のスタッフIDを入力してください：");
        String staffId = IO.readln();

        IO.println("編集するルールIDを入力してください：");
        String ruleIdText = IO.readln();

        int ruleId;

        try {
            ruleId = Integer.parseInt(ruleIdText);
        } catch (NumberFormatException e) {
            IO.println("ルールIDは数字で入力してください。");
            return;
        }

        IO.println("新しいタイトルを入力してください：");
        String title = IO.readln();

        IO.println("新しい内容を入力してください：");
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

        String updateSql = """
                UPDATE STORE_RULE
                SET title = ?,
                    content = ?,
                    updated_by = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE rule_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {

            // 管理者か確認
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

            // 店舗ルールを更新
            try (PreparedStatement updateStatement =
                    connection.prepareStatement(updateSql)) {

                updateStatement.setString(1, title);
                updateStatement.setString(2, content);
                updateStatement.setString(3, staffId);
                updateStatement.setInt(4, ruleId);

                int count = updateStatement.executeUpdate();

                if (count > 0) {
                    IO.println("店舗ルールを更新しました！");
                } else {
                    IO.println("指定したルールIDが見つかりません。");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
