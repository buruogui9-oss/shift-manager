

package util;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ShiftDailyListTest {

    public static void main(String[] args) {

        IO.println("=== 日別確定シフト一覧 ===");

        IO.println("表示する日付を入力してください（例：2026-12-10）：");
        String inputDate = IO.readln();

        LocalDate workDate;

        try {
            workDate = LocalDate.parse(inputDate);
        } catch (Exception e) {
            IO.println("日付は yyyy-MM-dd の形式で入力してください。");
            return;
        }

        String sql = """
                SELECT
                    s.start_time,
                    s.end_time,
                    st.staff_id,
                    st.staff_name
                FROM SHIFT s
                INNER JOIN STAFF st
                    ON s.staff_id = st.staff_id
                WHERE s.work_date = ?
                ORDER BY s.start_time
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(workDate));

            try (ResultSet resultSet = statement.executeQuery()) {

                DateTimeFormatter timeFormatter =
                        DateTimeFormatter.ofPattern("HH:mm");

                IO.println("=== " +
                        workDate.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                        + " の出勤スタッフ ===");

                boolean found = false;

                while (resultSet.next()) {

                    found = true;

                    String staffId = resultSet.getString("staff_id");
                    String staffName = resultSet.getString("staff_name");

                    String startTime = resultSet.getTime("start_time")
                            .toLocalTime().format(timeFormatter);

                    String endTime = resultSet.getTime("end_time")
                            .toLocalTime().format(timeFormatter);

                    IO.println(
                            staffName + "（" + staffId + "）：" +
                            startTime + "～" + endTime
                    );
                }

                if (!found) {
                    IO.println("この日のシフトはありません。");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
