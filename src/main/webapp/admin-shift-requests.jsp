
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.ResultSet"%>

<%
if (session.getAttribute("staffId") == null
		|| !"ADMIN".equals(session.getAttribute("role"))) {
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
<title>シフト希望管理</title>
</head>
<body>

	<h1>シフト希望管理</h1>

	<% if ("1".equals(request.getParameter("created"))) { %>
	<p style="color: green;">確定シフトに登録しました！</p>
	<% } %>

	<% if ("duplicate".equals(request.getParameter("error"))) { %>
	<p style="color: red;">このシフトはすでに登録されています。</p>
	<% } %>


	<%
	if ("1".equals(request.getParameter("success"))) {
	%>
	<p style="color: green;">シフト希望を更新しました。</p>
	<%
	}
	%>

	<%
	if ("1".equals(request.getParameter("error"))) {
	%>
	<p style="color: red;">更新できませんでした。内容を確認してください。</p>
	<%
	}
	%>

	<table border="1">
		<tr>
			<th>希望ID</th>
			<th>スタッフID</th>
			<th>スタッフ名</th>
			<th>希望日</th>
			<th>時間</th>
			<th>状況</th>
			<th>操作</th>
		</tr>

		<%
		boolean hasData = false;

		if (rs != null) {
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
				} else if ("CONVERTED".equals(status)) {
				    statusText = "確定シフト登録済み";
				}
				
		%>

		<tr>
			<td><%=rs.getInt("request_id")%></td>
			<td><%=rs.getString("staff_id")%></td>
			<td><%=rs.getString("staff_name")%></td>
			<td><%=rs.getDate("work_date")%></td>
			<td><%=rs.getTime("start_time").toString().substring(0, 5)%> ～ <%=rs.getTime("end_time").toString().substring(0, 5)%></td>
			<td><%=statusText%></td>

			<td>
				<% if ("PENDING".equals(status)) { %>

				<form action="admin-shift-requests" method="post">
					<input type="hidden" name="requestId"
						value="<%= rs.getInt("request_id") %>">

					<button type="submit" name="status" value="APPROVED">承認</button>

					<button type="submit" name="status" value="REJECTED">却下</button>
				</form> <% } else if ("APPROVED".equals(status)) { %>

				<form action="admin-create-shift" method="post">
					<input type="hidden" name="requestId"
						value="<%= rs.getInt("request_id") %>">

					<button type="submit">確定シフトに登録</button>
				</form> <% } else { %> 対応済み <% } %>
			</td>
		</tr>
		<%
        }
    }
    %>

		<% if (!hasData) { %>
		<tr>
			<td colspan="7">シフト希望はありません。</td>
		</tr>
		<% } %>

	</table>

</body>
</html>
