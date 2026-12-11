
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.ResultSet"%>

<%
String staffId = (String) session.getAttribute("staffId");

if (staffId == null
		|| !"STAFF".equals(session.getAttribute("role"))) {
	response.sendRedirect("login.jsp");
	return;
}

ResultSet rs = (ResultSet) request.getAttribute("shiftRequests");
%>

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>自分のシフト希望一覧</title>
</head>
<body>

	<h1>自分のシフト希望一覧</h1>

	<table border="1">
		<tr>
			<th>希望ID</th>
			<th>希望日</th>
			<th>時間</th>
			<th>確認状況</th>
		</tr>

		<%
		if (rs != null) {
			boolean hasData = false;

			while (rs.next()) {
				hasData = true;

				String status = rs.getString("status");
				String statusText = "";

				if ("PENDING".equals(status)) {
			statusText = "確認待ち";
				} else if ("APPROVED".equals(status)) {
			statusText = "承認済み";
				} else if ("REJECTED".equals(status)) {
			statusText = "却下";
				}
		%>

		<tr>
			<td><%=rs.getInt("request_id")%></td>
			<td><%=rs.getDate("work_date")%></td>
			<td><%=rs.getTime("start_time").toString().substring(0, 5)%> ～
				<%=rs.getTime("end_time").toString().substring(0, 5)%></td>
			<td><%=statusText%></td>
		</tr>

		<%
		}

		if (!hasData) {
		%>
		<tr>
			<td colspan="4">シフト希望はまだありません。</td>
		</tr>
		<%
		}
		}
		%>
	</table>

	<p>
		<a href="shift-request.jsp">シフト希望を提出する</a>
	</p>
	<p>
		<a href="index.jsp">メニューに戻る</a>
	</p>

</body>
</html>
