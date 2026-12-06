
package util;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;

public class ShiftCreateTest {

    public static void main(String[] args) {

        IO.println("===== 確定シフト作成 =====");

        IO.println("スタッフIDを入力してください：");
        String staffId = IO.readln();

        IO.println("勤務日を入力してください（例：2026-12-10）：");
        String workDate = IO.readln();

        IO.println("開始時間を入力してください（例：10:00:00）：");
        String startTime = IO.readln();

        IO.println("終了時間を入力してください（例：18:00:00）：");
        String endTime = IO.readln();

        String sql = """
            INSERT INTO SHIFT
            (staff_id, work_date, start_time, end_time)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, staffId);
            statement.setDate(2, Date.valueOf(workDate));
            statement.setTime(3, Time.valueOf(startTime));
            statement.setTime(4, Time.valueOf(endTime));

            int result = statement.executeUpdate();

            if (result > 0) {
                IO.println("確定シフトを登録しました！");
            }

        } catch (IllegalArgumentException e) {
            IO.println("日付または時間の入力形式が正しくありません。");
        } catch (SQLException e) {
            IO.println("登録に失敗しました。");
            e.printStackTrace();
        }
    }
}
