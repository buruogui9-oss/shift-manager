
package util;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class MyShiftSwapListTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(
            new InputStreamReader(
                System.in,
                StandardCharsets.UTF_8
            )
        );

        IO.println("===== 自分のシフト交換募集一覧 =====");
        IO.println("スタッフIDを入力してください：");

        String staffId = scanner.nextLine();

        String sql =
            "SELECT ss.swap_id, s.work_date, s.start_time, "
            + "s.end_time, ss.message, ss.status, ss.created_at "
            + "FROM SHIFT_SWAP ss "
            + "INNER JOIN SHIFT s ON ss.shift_id = s.shift_id "
            + "WHERE ss.staff_id = ? "
            + "ORDER BY ss.created_at DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, staffId);

            try (ResultSet rs = pstmt.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    IO.println("--------------------------");
                    IO.println("募集ID：" + rs.getInt("swap_id"));
                    IO.println("勤務日：" + rs.getDate("work_date"));
                    IO.println("勤務時間："
                        + rs.getTime("start_time")
                        + " ～ "
                        + rs.getTime("end_time"));
                    IO.println("メッセージ：" + rs.getString("message"));
                    IO.println("状態：" + rs.getString("status"));
                    IO.println("投稿日時：" + rs.getTimestamp("created_at"));
                }

                if (!found) {
                    IO.println("シフト交換募集はありません。");
                }
            }

        } catch (Exception e) {
            IO.println("エラーが発生しました。");
            e.printStackTrace();
        }
    }
}
