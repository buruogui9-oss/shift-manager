
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class StaffUpdateTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        IO.println("=== スタッフ情報変更 ===");

        IO.println("管理者IDを入力してください：");
        String adminId = scanner.nextLine();

        IO.println("変更するスタッフIDを入力してください：");
        String staffId = scanner.nextLine();

        IO.println("新しいスタッフ名を入力してください：");
        String staffName = scanner.nextLine();

        IO.println("新しい時給を入力してください：");

        int hourlyWage;

        try {
            hourlyWage = Integer.parseInt(scanner.nextLine());

            if (hourlyWage <= 0) {
                IO.println("時給は1円以上で入力してください。");
                return;
            }

        } catch (NumberFormatException e) {
            IO.println("時給は数字で入力してください。");
            return;
        }

        String adminSql = """
                SELECT staff_id
                FROM STAFF
                WHERE staff_id = ?
                AND role = 'ADMIN'
                AND is_active = 1
                """;

        String updateSql = """
                UPDATE STAFF
                SET staff_name = ?, hourly_wage = ?
                WHERE staff_id = ?
                AND role = 'STAFF'
                AND is_active = 1
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement adminStatement =
                     connection.prepareStatement(adminSql)) {

            adminStatement.setString(1, adminId);

            try (ResultSet resultSet = adminStatement.executeQuery()) {

                if (!resultSet.next()) {
                    IO.println("有効な管理者IDではありません。");
                    return;
                }
            }

            try (PreparedStatement updateStatement =
                    connection.prepareStatement(updateSql)) {

                updateStatement.setString(1, staffName);
                updateStatement.setInt(2, hourlyWage);
                updateStatement.setString(3, staffId);

                int result = updateStatement.executeUpdate();

                if (result == 1) {
                    IO.println("スタッフ情報を変更しました！");
                } else {
                    IO.println("変更対象のスタッフが見つかりませんでした。");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
