
package util;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class ShiftSwapCloseTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(
            new InputStreamReader(
                System.in,
                StandardCharsets.UTF_8
            )
        );

        IO.println("===== シフト交換募集終了 =====");

        IO.println("管理者IDを入力してください：");
        String adminId = scanner.nextLine();

        if (adminId.isBlank()) {
            IO.println("管理者IDを入力してください。");
            return;
        }

        IO.println("終了する募集IDを入力してください：");
        String swapIdText = scanner.nextLine();

        int swapId;

        try {
            swapId = Integer.parseInt(swapIdText);
        } catch (NumberFormatException e) {
            IO.println("募集IDは数字で入力してください。");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {

            // 管理者権限を確認
            String adminSql =
                "SELECT role, is_active FROM STAFF WHERE staff_id = ?";

            try (PreparedStatement pstmt =
                    connection.prepareStatement(adminSql)) {

                pstmt.setString(1, adminId);

                try (ResultSet rs = pstmt.executeQuery()) {

                    if (!rs.next()
                            || !"ADMIN".equals(rs.getString("role"))
                            || rs.getInt("is_active") != 1) {

                        IO.println("管理者権限がありません。");
                        return;
                    }
                }
            }

            // 募集を終了する
            String sql =
                "UPDATE SHIFT_SWAP "
                + "SET status = 'CLOSED' "
                + "WHERE swap_id = ? AND status = 'OPEN'";

            try (PreparedStatement pstmt =
                    connection.prepareStatement(sql)) {

                pstmt.setInt(1, swapId);

                int result = pstmt.executeUpdate();

                if (result == 1) {
                    IO.println("交換募集を終了しました！");
                } else {
                    IO.println("募集が見つからないか、すでに終了しています。");
                }
            }

        } catch (Exception e) {
            IO.println("エラーが発生しました。");
            e.printStackTrace();
        }
    }
}
