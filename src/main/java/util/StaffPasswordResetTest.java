
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class StaffPasswordResetTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        IO.println("=== スタッフパスワード再設定 ===");

        IO.println("スタッフIDを入力してください：");
        String staffId = scanner.nextLine().trim();

        IO.println("新しいパスワードを入力してください：");
        String password = scanner.nextLine();

        if (staffId.isEmpty() || password.isEmpty()) {
            IO.println("入力内容を確認してください。");
            return;
        }

        try {
            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            String sql =
                    "UPDATE staff SET password = ? WHERE staff_id = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, hashedPassword);
                ps.setString(2, staffId);

                int result = ps.executeUpdate();

                if (result > 0) {
                    IO.println("パスワードを再設定しました！");
                } else {
                    IO.println("該当するスタッフIDがありません。");
                }
            }

        } catch (Exception e) {
            IO.println("エラーが発生しました。");
            e.printStackTrace();
        }
    }
}

