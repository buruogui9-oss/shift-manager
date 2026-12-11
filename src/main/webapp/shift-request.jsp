
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
String staffId = (String) session.getAttribute("staffId");

if (staffId == null) {
	response.sendRedirect("login.jsp");
	return;
}
%>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>シフト希望提出</title>
</head>
<body>

	<h1>シフト希望提出</h1>

	<%
	if ("1".equals(request.getParameter("success"))) {
	%>
	<p style="color: green;">シフト希望を提出しました！</p>
	<%
	}

	if ("1".equals(request.getParameter("error"))) {
	%>
	<p style="color: red;">入力内容を確認してください。</p>
	<%
	}
	%>



	<form action="shift-request" method="post">

		<label>希望日</label><br> <input type="date" name="workDate"
			required> <br>
		<br> <label>出勤開始時間</label><br> <input type="time"
			name="startTime" step="900" required> <br>
		<br> <label>出勤終了時間</label><br> <input type="time"
			name="endTime" step="900" required> <br>
		<br>

		<button type="submit">提出する</button>

	</form>




	<p>
		<a href="index.jsp">メニューに戻る</a>
	</p>

</body>
</html>
