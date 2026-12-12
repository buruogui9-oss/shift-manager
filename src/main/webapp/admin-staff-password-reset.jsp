
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%
if (session.getAttribute("staffId") == null
		|| !"ADMIN".equals(session.getAttribute("role"))) {
	response.sendRedirect("login.jsp");
	return;
}

String staffId = (String) request.getAttribute("staffId");
String staffName = (String) request.getAttribute("staffName");

if (staffId == null) {
	response.sendRedirect("admin-staff-list");
	return;
}

String error = request.getParameter("error");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>パスワード再設定</title>
</head>
<body>

	<h1>スタッフのパスワード再設定</h1>

	<p>
		スタッフID：<%=staffId%></p>
	<p>
		スタッフ名：<%=staffName%></p>

	<%
	if ("length".equals(error)) {
	%>
	<p>パスワードは8文字以上で入力してください。</p>
	<%
	} else if ("mismatch".equals(error)) {
	%>
	<p>パスワードが一致しません。</p>
	<%
	}
	%>

	<form action="admin-reset-staff-password" method="post">

		<input type="hidden" name="staffId" value="<%=staffId%>">

		<p>
			新しいパスワード： <input type="password" name="password" required
				minlength="4">
		</p>

		<p>
			新しいパスワード（確認）： <input type="password" name="confirmPassword" required
				minlength="4">
		</p>

		<button type="submit">パスワードを再設定</button>

	</form>

	<p>
		<a href="admin-staff-list">スタッフ一覧に戻る</a>
	</p>

</body>
</html>
