
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MyShiftTest {

    public static void main(String[] args) {

        IO.println("===== マイシフト =====");

        IO.println("スタッフIDを入力してください：");
        String staffId = IO.readln();

        String sql = """
            SELECT
                shift_id,
                work_date,
                start_time,
                end_time
            FROM SHIFT
            WHERE staff_id = ?
            ORDER BY work_date, start_time
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, staffId);

            try (ResultSet resultSet = statement.executeQuery()) {

                boolean found = false;

                while (resultSet.next()) {
                    found = true;

                    IO.println("シフトID：" +
                        resultSet.getInt("shift_id"));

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
            }

        } catch (SQLException e) {
            IO.println("シフトの取得に失敗しました。");
            e.printStackTrace();
        }
    }
}
