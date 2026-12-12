
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
String staffId = (String) session.getAttribute("staffId");
String staffName = (String) session.getAttribute("staffName");
String role = (String) session.getAttribute("role");

if (staffId == null || role == null) {
	response.sendRedirect("login.jsp");
	return;
}
%>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>メニュー | シフト管理システム</title>
</head>
<body>

	<h1>シフト管理システム</h1>

	<p>
		ようこそ、<%=staffName%>
		さん！
	</p>
	<p>
		スタッフID：<%=staffId%></p>

	<%
	if ("ADMIN".equals(role)) {
	%>

	<h2>管理者メニュー</h2>

	<h3>スタッフ管理</h3>
	<ul>
		<li><a href="admin-staff-list">スタッフ一覧・登録</a></li>
	</ul>

	<h3>シフト管理</h3>
	<ul>
		<li><a href="admin-shift-requests">シフト希望管理</a></li>
		<li><a href="admin-create-shift-direct">シフト登録</a></li>
		<li><a href="admin-shifts">確定シフト一覧・編集・削除</a></li>
		
	</ul>

	<h3>店舗管理</h3>
	<ul>
		<li><a href="admin-store-rules">店舗ルール管理</a></li>
	</ul>

	<%
	} else {
	%>

	<h2>スタッフメニュー</h2>
	<ul>
		<li><a href="shift-request.jsp">シフト希望提出</a></li>
		<li><a href="my-shift-requests">シフト希望一覧</a></li>
		<li><a href="my-shifts">自分の確定シフト一覧</a></li>
		<li>シフト確認</li>
		<li>勤務時間・給与確認</li>
		<li>シフト交代募集</li>
		<li>店舗ルール</li>
	</ul>

	<%
	}
	%>

	<form action="logout" method="post">
		<button type="submit">ログアウト</button>
	</form>

</body>
</html>
