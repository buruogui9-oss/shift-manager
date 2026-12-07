
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;

public class MySalaryTest {

    public static void main(String[] args) {

        IO.println("===== 今月の給与見込み =====");

        IO.println("スタッフIDを入力してください：");
        String staffId = IO.readln();

        YearMonth currentMonth = YearMonth.now();

        String sql = """
            SELECT
                s.staff_name,
                s.hourly_wage,
                COALESCE(
                    SUM(TIMESTAMPDIFF(
                        MINUTE,
                        sh.start_time,
                        sh.end_time
                    )),
                    0
                ) AS total_minutes
            FROM STAFF s
            LEFT JOIN SHIFT sh
                ON s.staff_id = sh.staff_id
                AND sh.work_date >= ?
                AND sh.work_date < ?
            WHERE s.staff_id = ?
            GROUP BY s.staff_id, s.staff_name, s.hourly_wage
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setDate(1,
                java.sql.Date.valueOf(currentMonth.atDay(1)));

            statement.setDate(2,
                java.sql.Date.valueOf(
                    currentMonth.plusMonths(1).atDay(1)));

            statement.setString(3, staffId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    String staffName =
                        resultSet.getString("staff_name");

                    int hourlyWage =
                        resultSet.getInt("hourly_wage");

                    int totalMinutes =
                        resultSet.getInt("total_minutes");

                    double totalHours = totalMinutes / 60.0;

                    long estimatedSalary =
                        (long) totalMinutes * hourlyWage / 60;

                    IO.println("------------------------");
                    IO.println("スタッフ名：" + staffName);
                    IO.println("時給：" + hourlyWage + "円");
                    IO.println("勤務時間：" +
                        totalMinutes / 60 + "時間" +
                        totalMinutes % 60 + "分");
                    IO.println("給与見込み：" +
                        estimatedSalary + "円");
                    IO.println("------------------------");

                } else {
                    IO.println("スタッフが見つかりません。");
                }
            }

        } catch (SQLException e) {
            IO.println("給与の計算に失敗しました。");
            e.printStackTrace();
        }
    }
}
