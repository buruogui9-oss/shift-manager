
package util;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class ShiftSwapResponseTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(
            new java.io.InputStreamReader(
                System.in,
                StandardCharsets.UTF_8
            )
        );

        System.out.println("スタッフIDを入力してください：");
        String staffId = scanner.nextLine();

        System.out.println("反応する募集IDを入力してください：");
        int swapId;

        try {
            swapId = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("募集IDは数字で入力してください。");
            return;
        }

        System.out.println("メッセージを入力してください：");
        String message = scanner.nextLine();

        if (staffId.isBlank()) {
            System.out.println("スタッフIDを入力してください。");
            return;
        }

        String checkSql = """
            SELECT swap_id
            FROM SHIFT_SWAP
            WHERE swap_id = ?
              AND status = 'OPEN'
            """;

        String insertSql = """
            INSERT INTO SHIFT_SWAP_RESPONSE
                (swap_id, staff_id, message)
            VALUES (?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection()) {

            // 募集が存在し、受付中か確認
            try (PreparedStatement checkStatement =
                    connection.prepareStatement(checkSql)) {

                checkStatement.setInt(1, swapId);

                try (ResultSet result = checkStatement.executeQuery()) {
                    if (!result.next()) {
                        System.out.println("募集が見つからないか、受付終了しています。");
                        return;
                    }
                }
            }

            // 自分の募集には反応できないようにする
            String ownerSql = """
                SELECT staff_id
                FROM SHIFT_SWAP
                WHERE swap_id = ?
                """;

            try (PreparedStatement ownerStatement =
                    connection.prepareStatement(ownerSql)) {

                ownerStatement.setInt(1, swapId);

                try (ResultSet result = ownerStatement.executeQuery()) {
                    if (result.next()
                            && staffId.equals(result.getString("staff_id"))) {
                        System.out.println("自分の募集には反応できません。");
                        return;
                    }
                }
            }

            // 反応を登録
            try (PreparedStatement insertStatement =
                    connection.prepareStatement(insertSql)) {

                insertStatement.setInt(1, swapId);
                insertStatement.setString(2, staffId);
                insertStatement.setString(3, message);

                int count = insertStatement.executeUpdate();

                if (count > 0) {
                    System.out.println("交代できるという反応を登録しました！");
                } else {
                    System.out.println("登録できませんでした。");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
