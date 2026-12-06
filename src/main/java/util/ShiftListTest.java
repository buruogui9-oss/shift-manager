
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ShiftListTest {

    public static void main(String[] args) {

        String sql = """
            SELECT
                sh.shift_id,
                sh.staff_id,
                s.staff_name,
                sh.work_date,
                sh.start_time,
                sh.end_time
            FROM SHIFT sh
            INNER JOIN STAFF s
                ON sh.staff_id = s.staff_id
            ORDER BY sh.work_date, sh.start_time
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            IO.println("===== 確定シフト一覧 =====");

            boolean found = false;

            while (resultSet.next()) {
                found = true;

                IO.println("シフトID：" +
                    resultSet.getInt("shift_id"));

                IO.println("スタッフID：" +
                    resultSet.getString("staff_id"));

                IO.println("スタッフ名：" +
                    resultSet.getString("staff_name"));

                IO.println("勤務日：" +
                    resultSet.getDate("work_date"));

                IO.println("開始時間：" +
                    resultSet.getTime("start_time"));

                IO.println("終了時間：" +
                    resultSet.getTime("end_time"));

                IO.println("------------------------");
            }

            if (!found) {
                IO.println("確定シフトはありません。");
            }

        } catch (SQLException e) {
            IO.println("シフト一覧の取得に失敗しました。");
            e.printStackTrace();
        }
    }
}
