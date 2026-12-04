package util;

public class PasswordTest {

    public static void main(String[] args) {

        String password = "test1234";

        String hash = PasswordUtil.hashPassword(password);

        IO.println("保存用ハッシュ：");
        IO.println(hash);

        IO.println("正しいパスワード：" +
            PasswordUtil.verifyPassword(password, hash));

        IO.println("間違ったパスワード：" +
            PasswordUtil.verifyPassword("wrong123", hash));
    }
}