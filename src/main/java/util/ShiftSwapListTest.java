
package util;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ShiftSwapListTest {

    public static void main(String[] args) {
    	System.setOut(new java.io.PrintStream(
    		    System.out,
    		    true,
    		    StandardCharsets.UTF_8
    		));
    	
        String sql = """
            SELECT
                ss.swap_id,
                s.work_date,
                s.start_time,
                s.end_time,
                st.staff_name,
                ss.message,
                ss.status,
                ss.created_at
            FROM SHIFT_SWAP ss
            INNER JOIN SHIFT s
                ON ss.shift_id = s.shift_id
            INNER JOIN STAFF st
                ON ss.staff_id = st.staff_id
            WHERE ss.status = 'OPEN'
            ORDER BY ss.created_at DESC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("===== シフト交換募集一覧 =====");

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("----------------------------");
                System.out.println("募集ID：" + rs.getInt("swap_id"));
                System.out.println("募集スタッフ：" + rs.getString("staff_name"));
                System.out.println("勤務日：" + rs.getDate("work_date"));
                System.out.println("勤務時間："
                        + rs.getTime("start_time")
                        + " ～ "
                        + rs.getTime("end_time"));
                System.out.println("メッセージ：" + rs.getString("message"));
                System.out.println("状態：" + rs.getString("status"));
                System.out.println("投稿日時：" + rs.getTimestamp("created_at"));
            }

            if (!found) {
                System.out.println("現在、交換募集はありません。");
            }

        } catch (Exception e) {
            System.out.println("シフト交換募集一覧の取得に失敗しました。");
            e.printStackTrace();
        }
    }
}
