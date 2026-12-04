

package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ShiftRequestApprovalTest {

    public static void main(String[] args) {

        IO.println("===== シフト希望の承認・却下 =====");

        IO.println("リクエストIDを入力してください：");
        int requestId = Integer.parseInt(IO.readln());

        IO.println("処理を選択してください：");
        IO.println("1：承認");
        IO.println("2：却下");

        String choice = IO.readln();

        String newStatus;

        if (choice.equals("1")) {
            newStatus = "APPROVED";
        } else if (choice.equals("2")) {
            newStatus = "REJECTED";
        } else {
            IO.println("選択が正しくありません。");
            return;
        }

        String sql = """
            UPDATE SHIFT_REQUEST
            SET status = ?
            WHERE request_id = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, newStatus);
            statement.setInt(2, requestId);

            int result = statement.executeUpdate();

            if (result > 0) {
                IO.println("申請状態を変更しました！");
                IO.println("新しい状態：" + newStatus);
            } else {
                IO.println("該当するリクエストがありません。");
            }

        } catch (SQLException e) {
            IO.println("更新に失敗しました。");
            e.printStackTrace();
        }
    }
}
