package util;

public class RoleTest {

    public static void main(String[] args) {

        String role = "ADMIN";

        if (role.equals("ADMIN")) {

            IO.println("管理者としてログインしました。");
            IO.println("シフト作成・編集ができます。");

        } else if (role.equals("STAFF")) {

            IO.println("スタッフとしてログインしました。");
            IO.println("シフト希望の提出ができます。");

        } else {

            IO.println("権限が確認できません。");

        }
    }
}