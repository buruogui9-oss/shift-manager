
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StoreRuleDeleteTest {

    public static void main(String[] args) {

        IO.println("管理者のスタッフIDを入力してください：");
        String staffId = IO.readln();

        IO.println("削除するルールIDを入力してください：");
        String ruleIdText = IO.readln();

        int ruleId;

        try {
            ruleId = Integer.parseInt(ruleIdText);
        } catch (NumberFormatException e) {
            IO.println("ルールIDは数字で入力してください。");
            return;
        }

        String checkSql = """
                SELECT role, is_active
                FROM STAFF
                WHERE staff_id = ?
                """;

        String deleteSql = """
                DELETE FROM STORE_RULE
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

            // 削除対象を確認
            IO.println("本当に削除しますか？（1：削除 / 2：キャンセル）");
            String choice = IO.readln();

            if (!"1".equals(choice)) {
                IO.println("削除をキャンセルしました。");
                return;
            }

            // 店舗ルールを削除
            try (PreparedStatement deleteStatement =
                    connection.prepareStatement(deleteSql)) {

                deleteStatement.setInt(1, ruleId);

                int count = deleteStatement.executeUpdate();

                if (count > 0) {
                    IO.println("店舗ルールを削除しました！");
                } else {
                    IO.println("指定したルールIDが見つかりません。");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
