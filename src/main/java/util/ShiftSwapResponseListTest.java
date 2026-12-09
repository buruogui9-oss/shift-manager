
package util;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class ShiftSwapResponseListTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(
            new java.io.InputStreamReader(
                System.in,
                StandardCharsets.UTF_8
            )
        );

        System.out.println("募集IDを入力してください：");

        int swapId;

        try {
            swapId = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("募集IDは数字で入力してください。");
            return;
        }

        String sql = """
            SELECT
                r.response_id,
                r.staff_id,
                s.staff_name,
                r.message,
                r.created_at
            FROM SHIFT_SWAP_RESPONSE r
            INNER JOIN STAFF s
                ON r.staff_id = s.staff_id
            INNER JOIN SHIFT_SWAP ss
                ON r.swap_id = ss.swap_id
            WHERE r.swap_id = ?
              AND ss.status = 'OPEN'
            ORDER BY r.created_at DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, swapId);

            try (ResultSet result = statement.executeQuery()) {

                System.out.println("===== シフト交換の反応一覧 =====");

                boolean found = false;

                while (result.next()) {
                    found = true;

                    System.out.println("----------------------------");
                    System.out.println("反応ID：" + result.getInt("response_id"));
                    System.out.println("スタッフID：" + result.getString("staff_id"));
                    System.out.println("スタッフ名：" + result.getString("staff_name"));
                    System.out.println("メッセージ：" + result.getString("message"));
                    System.out.println("投稿日時：" + result.getTimestamp("created_at"));
                }

                if (!found) {
                    System.out.println("まだ反応はありません。");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
