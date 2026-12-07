

package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StoreRuleListTest {

    public static void main(String[] args) {

        String sql = """
                SELECT
                    r.rule_id,
                    r.title,
                    r.content,
                    s.staff_name,
                    r.updated_at
                FROM STORE_RULE r
                INNER JOIN STAFF s
                    ON r.updated_by = s.staff_id
                ORDER BY r.rule_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            IO.println("===== 店舗ルール一覧 =====");

            boolean found = false;

            while (result.next()) {

                found = true;

                IO.println("ルールID：" +
                        result.getInt("rule_id"));

                IO.println("タイトル：" +
                        result.getString("title"));

                IO.println("内容：" +
                        result.getString("content"));

                IO.println("更新者：" +
                        result.getString("staff_name"));

                IO.println("更新日時：" +
                        result.getTimestamp("updated_at"));

                IO.println("------------------------");
            }

            if (!found) {
                IO.println("登録されている店舗ルールはありません。");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
