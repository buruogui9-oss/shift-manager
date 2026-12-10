
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class StaffDeactivateTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        IO.println("=== スタッフ利用停止 ===");

        IO.println("管理者IDを入力してください：");
        String adminId = scanner.nextLine();

        IO.println("利用停止するスタッフIDを入力してください：");
        String staffId = scanner.nextLine();

        String adminSql = """
                SELECT staff_id
                FROM STAFF
                WHERE staff_id = ?
                AND role = 'ADMIN'
                AND is_active = 1
                """;

        String updateSql = """
                UPDATE STAFF
                SET is_active = 0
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

                updateStatement.setString(1, staffId);

                int result = updateStatement.executeUpdate();

                if (result == 1) {
                    IO.println("スタッフを利用停止にしました！");
                } else {
                    IO.println("対象スタッフが見つからないか、すでに利用停止されています。");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
