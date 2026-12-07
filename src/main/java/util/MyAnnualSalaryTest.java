
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class MyAnnualSalaryTest {

    public static void main(String[] args) {

        IO.println("スタッフIDを入力してください：");
        String staffId = IO.readln();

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
                    int hourlyWage = result.getInt("hourly_wage");
                    long totalMinutes =
                            result.getLong("total_minutes");

                    double totalHours = totalMinutes / 60.0;

                    long annualSalary =
                            totalMinutes * hourlyWage / 60;

                    IO.println("===== 年間給与見込み =====");
                    IO.println("スタッフ名：" + staffName);
                    IO.println("対象年：" + today.getYear() + "年");
                    IO.println("勤務時間：" +
                            String.format("%.1f", totalHours) + "時間");
                    IO.println("時給：" + hourlyWage + "円");
                    IO.println("年間給与見込み：" +
                            annualSalary + "円");

                    IO.println("========================");

                } else {
                    IO.println("スタッフが見つかりませんでした。");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
