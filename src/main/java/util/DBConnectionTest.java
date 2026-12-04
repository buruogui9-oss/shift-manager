package util;

import java.sql.Connection;
import java.sql.SQLException;

public class DBConnectionTest {

    public static void main(String[] args) {

        try (Connection connection = DBConnection.getConnection()) {

            IO.println("MySQLへの接続に成功しました！");

        } catch (SQLException e) {

            IO.println("MySQLへの接続に失敗しました。");
            e.printStackTrace();

        }
    }
}