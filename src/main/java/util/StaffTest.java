
package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StaffTest {

    public static void main(String[] args) {

        String sql = """
                SELECT staff_id, staff_name, role
                FROM STAFF
                WHERE is_active = 1
                ORDER BY staff_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            IO.println("=== 利用中スタッフ一覧 ===");

            while (resultSet.next()) {

                String staffId = resultSet.getString("staff_id");
                String staffName = resultSet.getString("staff_name");
                String role = resultSet.getString("role");

                IO.println("ID：" + staffId);
                IO.println("名前：" + staffName);
                IO.println("役割：" + role);
                IO.println("----------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
