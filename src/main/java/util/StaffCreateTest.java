
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class StaffCreateTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        IO.println("=== スタッフ新規登録 ===");

        IO.println("管理者IDを入力してください：");
        String adminId = scanner.nextLine();

        IO.println("新しいスタッフIDを入力してください：");
        String staffId = scanner.nextLine();

        IO.println("スタッフ名を入力してください：");
        String staffName = scanner.nextLine();

        IO.println("初期パスワードを入力してください：");
        String password = scanner.nextLine();

        IO.println("時給を入力してください：");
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

        String role = "STAFF";

        String adminSql = """
                SELECT staff_id
                FROM STAFF
                WHERE staff_id = ?
                AND role = 'ADMIN'
                AND is_active = 1
                """;

        String insertSql = """
                INSERT INTO STAFF
                (staff_id, password, staff_name, hourly_wage, role, is_active)
                VALUES (?, ?, ?, ?, ?, 1)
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

            String hashedPassword = PasswordUtil.hashPassword(password);

            try (PreparedStatement insertStatement =
                    connection.prepareStatement(insertSql)) {

                insertStatement.setString(1, staffId);
                insertStatement.setString(2, hashedPassword);
                insertStatement.setString(3, staffName);
                insertStatement.setInt(4, hourlyWage);
                insertStatement.setString(5, role);

                int result = insertStatement.executeUpdate();

                if (result == 1) {
                    IO.println("スタッフを登録しました！");
                    IO.println("スタッフID：" + staffId);
                    IO.println("名前：" + staffName);
                } else {
                    IO.println("スタッフ登録に失敗しました。");
                }
            }

        } catch (SQLException e) {
            IO.println("データベースエラーが発生しました。");
            e.printStackTrace();
        }
    }
}
