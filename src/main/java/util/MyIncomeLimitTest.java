
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class MyIncomeLimitTest {

    public static void main(String[] args) {

        IO.println("スタッフIDを入力してください：");
        String staffId = IO.readln();

        // 比較する年間収入目安（仮の設定値）
        long incomeLimit = 1230000;

        String sql = """
                SELECT
                    s.staff_name,
                    s.hourly_wage,
                    COALESCE(SUM(
                        TIMESTAMPDIFF(
                            MINUTE,
                            sh.start_time,
                            sh.end_time
                        )
                    ), 0) AS total_minutes
                FROM STAFF s
                LEFT JOIN SHIFT sh
                    ON s.staff_id = sh.staff_id
                    AND sh.work_date >= ?
                    AND sh.work_date <= ?
                WHERE s.staff_id = ?
                GROUP BY
                    s.staff_id,
                    s.staff_name,
                    s.hourly_wage
                """;

        LocalDate today = LocalDate.now();
        LocalDate yearStart = today.withDayOfYear(1);
        LocalDate yearEnd = today.withMonth(12).withDayOfMonth(31);

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDate(1, java.sql.Date.valueOf(yearStart));
            statement.setDate(2, java.sql.Date.valueOf(yearEnd));
            statement.setString(3, staffId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String staffName = result.getString("staff_name");
                    long totalMinutes = result.getLong("total_minutes");
                    int hourlyWage = result.getInt("hourly_wage");

                    long annualSalary =
                            totalMinutes * hourlyWage / 60;

                    long remaining =
                            incomeLimit - annualSalary;

                    IO.println("===== 収入目安チェック =====");
                    IO.println("スタッフ名：" + staffName);
                    IO.println("対象年：" + today.getYear() + "年");
                    IO.println("年間給与見込み：" + annualSalary + "円");
                    IO.println("収入目安：" + incomeLimit + "円");

                    if (remaining > 0) {
                        IO.println("目安まで残り：" + remaining + "円");
                    } else {
                        IO.println("目安を：" + Math.abs(remaining) + "円超えています");
                    }

                    IO.println("==========================");

                } else {
                    IO.println("スタッフが見つかりませんでした。");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
