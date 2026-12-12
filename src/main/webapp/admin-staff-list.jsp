
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List"%>
<%@ page import="java.util.Map"%>

<%
if (session.getAttribute("staffId") == null
		|| !"ADMIN".equals(session.getAttribute("role"))) {
	response.sendRedirect("login.jsp");
	return;
}

List<Map<String, Object>> staffList = (List<Map<String, Object>>) request.getAttribute("staffList");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>スタッフ一覧</title>
</head>
<body>
	<%
	String success = request.getParameter("success");
	String error = request.getParameter("error");

	if ("updated".equals(success)) {
	%>
	<p>スタッフ情報を更新しました。</p>
	<%
	}
	if ("password".equals(success)) {
	%>
	<p>パスワードを再設定しました。</p>
	<%
	}
	if ("notfound".equals(error)) {
	%>
	<p>対象のスタッフが見つかりません。</p>
	<%
}
%>
	<h1>スタッフ一覧</h1>

	<p>
		<a href="index.jsp">メニューに戻る</a>
	</p>
	<p>
		<a href="admin-staff-create.jsp">新しいスタッフを登録</a>
	</p>


	<table border="1">
		<tr>
			<th>スタッフID</th>
			<th>氏名</th>
			<th>時給</th>
			<th>権限</th>
			<th>状態</th>
			<th>操作</th>
		</tr>

		<%
		if (staffList != null && !staffList.isEmpty()) {
		%>

		<%
		for (Map<String, Object> staff : staffList) {
		%>
		<tr>
			<td><%=staff.get("staffId")%></td>
			<td><%=staff.get("staffName")%></td>
			<td><%=staff.get("hourlyWage")%>円</td>
			<td><%="ADMIN".equals(staff.get("role"))
		? "管理者"
		: "スタッフ"%></td>
			<td><%=Boolean.TRUE.equals(staff.get("isActive"))
		? "有効"
		: "無効"%></td>
			<td><a href="admin-edit-staff?staffId=<%=staff.get("staffId")%>">
					編集 </a> <span style="margin-left: 20px;"></span><a
				href="admin-reset-staff-password?staffId=<%=staff.get("staffId")%>">
					パスワード再設定 </a></td>
		</tr>
		<%
		}
		%>

		<%
		} else {
		%>
		<tr>
			<td colspan="6">スタッフが登録されていません。</td>

		</tr>
		<%
		}
		%>

	</table>

</body>
</html>
