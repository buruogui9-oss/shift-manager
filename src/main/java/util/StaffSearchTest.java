package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StaffSearchTest {

    public static void main(String[] args) {

        IO.println("スタッフIDを入力してください：");
        String inputId = IO.readln();

        String sql = "SELECT staff_id, staff_name, role FROM STAFF WHERE staff_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, inputId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    IO.println("ID：" + resultSet.getString("staff_id"));
                    IO.println("名前：" + resultSet.getString("staff_name"));
                    IO.println("役割：" + resultSet.getString("role"));

                } else {
                    IO.println("スタッフが見つかりませんでした。");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}