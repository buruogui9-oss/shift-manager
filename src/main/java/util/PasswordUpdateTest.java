package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PasswordUpdateTest {

    public static void main(String[] args) {

        IO.println("新しいテスト用パスワードを入力してください：");
        String password = IO.readln();

        // パスワードをハッシュ化
        String hashedPassword = PasswordUtil.hashPassword(password);

        String sql = "UPDATE STAFF SET password = ? WHERE staff_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

        	statement.setString(1, hashedPassword);
        	statement.setString(2, "S001");

            int result = statement.executeUpdate();

            if (result == 1) {
                IO.println("パスワードの更新に成功しました！");
            } else {
                IO.println("更新対象のスタッフが見つかりませんでした。");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}