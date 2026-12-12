
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.Map"%>

<%
if (session.getAttribute("staffId") == null
		|| !"ADMIN".equals(session.getAttribute("role"))) {
	response.sendRedirect("login.jsp");
	return;
}

Map<String, Object> staff = (Map<String, Object>) request.getAttribute("staff");

if (staff == null) {
	response.sendRedirect("admin-staff-list");
	return;
}

String error = request.getParameter("error");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>スタッフ情報変更</title>
</head>
<body>

	<h1>スタッフ情報変更</h1>

	<p>
		<a href="admin-staff-list">スタッフ一覧に戻る</a>
	</p>

	<%
	if ("empty".equals(error)) {
	%>
	<p>すべての項目を入力してください。</p>
	<%
	}
	%>

	<%
	if ("length".equals(error)) {
	%>
	<p>氏名は255文字以内で入力してください。</p>
	<%
	}
	%>

	<%
	if ("wage".equals(error)) {
	%>
	<p>時給は1以上の数字で入力してください。</p>
	<%
	}
	%>

	<%
	if ("self".equals(error)) {
	%>
	<p>ログイン中の管理者自身を無効にすることはできません。</p>
	<%
	}
	%>

	<%
	if ("1".equals(error)) {
	%>
	<p>更新に失敗しました。</p>
	<%
	}
	%>

	<form action="admin-edit-staff" method="post">

		<p>
			スタッフID<br> <strong><%=staff.get("staffId")%></strong> <input
				type="hidden" name="staffId" value="<%=staff.get("staffId")%>">
		</p>

		<p>
			氏名<br> <input type="text" name="staffName" maxlength="255"
				value="<%=staff.get("staffName")%>" required>
		</p>

		<p>
			時給<br> <input type="number" name="hourlyWage" min="1"
				value="<%=staff.get("hourlyWage")%>" required>
		</p>

		<p>
			状態<br> <label> <input type="checkbox" name="isActive"
				value="true"
				<%=Boolean.TRUE.equals(staff.get("isActive"))
		? "checked"
		: ""%>>
				有効にする
			</label>
		</p>

		<button type="submit">変更を保存</button>

	</form>

</body>
</html>
