package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginRoleTest {

    public static void main(String[] args) {

        IO.println("スタッフIDを入力してください：");
        String staffId = IO.readln();

        IO.println("パスワードを入力してください：");
        String password = IO.readln();

        String sql = """
                SELECT password, staff_name, role, is_active
                FROM STAFF
                WHERE staff_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, staffId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    String storedHash = resultSet.getString("password");
                    String staffName = resultSet.getString("staff_name");
                    String role = resultSet.getString("role");
                    boolean isActive = resultSet.getBoolean("is_active");

                    if (isActive &&
                        PasswordUtil.verifyPassword(password, storedHash)) {

                        IO.println("ログイン成功！");
                        IO.println("ようこそ、" + staffName + "さん！");

                        if (role.equals("ADMIN")) {
                            IO.println("管理者メニューを表示します。");
                            IO.println("シフト作成・編集ができます。");

                        } else if (role.equals("STAFF")) {
                            IO.println("スタッフメニューを表示します。");
                            IO.println("シフト希望を提出できます。");

                        } else {
                            IO.println("権限が確認できません。");
                        }

                    } else {
                        IO.println("IDまたはパスワードが違います。");
                    }

                } else {
                    IO.println("IDまたはパスワードが違います。");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}