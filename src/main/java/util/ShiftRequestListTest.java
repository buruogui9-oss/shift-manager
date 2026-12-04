
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ShiftRequestListTest {

    public static void main(String[] args) {

        String sql = """
            SELECT
                r.request_id,
                r.staff_id,
                s.staff_name,
                r.work_date,
                r.start_time,
                r.end_time,
                r.status
            FROM SHIFT_REQUEST r
            INNER JOIN STAFF s
                ON r.staff_id = s.staff_id
            ORDER BY r.work_date, r.start_time
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            IO.println("===== シフト希望一覧 =====");

            boolean found = false;

            while (resultSet.next()) {
                found = true;

                IO.println("リクエストID：" +
                    resultSet.getInt("request_id"));

                IO.println("スタッフID：" +
                    resultSet.getString("staff_id"));

                IO.println("スタッフ名：" +
                    resultSet.getString("staff_name"));

                IO.println("希望日：" +
                    resultSet.getDate("work_date"));

                IO.println("開始時間：" +
                    resultSet.getTime("start_time"));

                IO.println("終了時間：" +
                    resultSet.getTime("end_time"));

                IO.println("申請状態：" +
                    resultSet.getString("status"));

                IO.println("------------------------");
            }

            if (!found) {
                IO.println("シフト希望はまだありません。");
            }

        } catch (SQLException e) {
            IO.println("一覧の取得に失敗しました。");
            e.printStackTrace();
        }
    }
}
