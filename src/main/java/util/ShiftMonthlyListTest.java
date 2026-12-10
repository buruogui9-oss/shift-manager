
package util;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class ShiftMonthlyListTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        IO.println("=== 月間確定シフト一覧 ===");

        IO.println("表示する年を入力してください：");
        int year;

        IO.println("表示する月を入力してください：");
        int month;

        try {
            IO.println("年：");
            year = Integer.parseInt(scanner.nextLine());

            IO.println("月：");
            month = Integer.parseInt(scanner.nextLine());

        } catch (NumberFormatException e) {
            IO.println("年と月は数字で入力してください。");
            return;
        }

        YearMonth targetMonth;

        try {
            targetMonth = YearMonth.of(year, month);
        } catch (Exception e) {
            IO.println("正しい年月を入力してください。");
            return;
        }

        Date startDate = Date.valueOf(targetMonth.atDay(1));
        Date endDate = Date.valueOf(targetMonth.plusMonths(1).atDay(1));

        String sql = """
                SELECT
                    s.work_date,
                    s.start_time,
                    s.end_time,
                    st.staff_id,
                    st.staff_name
                FROM SHIFT s
                INNER JOIN STAFF st
                    ON s.staff_id = st.staff_id
                WHERE s.work_date >= ?
                AND s.work_date < ?
                ORDER BY s.work_date, s.start_time
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDate(1, startDate);
            statement.setDate(2, endDate);

            try (ResultSet resultSet = statement.executeQuery()) {

                DateTimeFormatter dateFormatter =
                        DateTimeFormatter.ofPattern("yyyy/MM/dd");

                DateTimeFormatter timeFormatter =
                        DateTimeFormatter.ofPattern("HH:mm");

                IO.println("=== " + targetMonth + " の確定シフト ===");

                boolean found = false;

                while (resultSet.next()) {

                    found = true;

                    String workDate = resultSet.getDate("work_date")
                            .toLocalDate()
                            .format(dateFormatter);

                    String startTime = resultSet.getTime("start_time")
                            .toLocalTime()
                            .format(timeFormatter);

                    String endTime = resultSet.getTime("end_time")
                            .toLocalTime()
                            .format(timeFormatter);

                    String staffId = resultSet.getString("staff_id");
                    String staffName = resultSet.getString("staff_name");

                    IO.println("勤務日：" + workDate);
                    IO.println("スタッフID：" + staffId);
                    IO.println("スタッフ名：" + staffName);
                    IO.println("勤務時間：" + startTime + "～" + endTime);
                    IO.println("------------------------");
                }

                if (!found) {
                    IO.println("この月の確定シフトはありません。");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
