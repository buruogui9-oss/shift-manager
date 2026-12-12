
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.Map"%>

<%
if (session.getAttribute("staffId") == null
		|| !"ADMIN".equals(session.getAttribute("role"))) {
	response.sendRedirect("login.jsp");
	return;
}

Map<String, Object> shift = (Map<String, Object>) request.getAttribute("shift");

if (shift == null) {
	response.sendRedirect("admin-shifts?error=notfound");
	return;
}

int shiftId = (Integer) shift.get("shiftId");
String staffId = (String) shift.get("staffId");
String workDate = shift.get("workDate").toString();
String startTime = shift.get("startTime").toString().substring(0, 5);
String endTime = shift.get("endTime").toString().substring(0, 5);
%>

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<title>シフト編集</title>
</head>
<body>

	<h1>シフト編集</h1>

	<%
	if ("1".equals(request.getParameter("error"))) {
	%>
	<p>入力内容を確認してください。</p>
	<%
} else if ("duplicate".equals(request.getParameter("error"))) {
%>
	<p>同じスタッフに時間が重複するシフトがあります。</p>
	<%
}
%>

	<form action="admin-edit-shift" method="post">

		<input type="hidden" name="shiftId" value="<%=shiftId%>">

		<p>
			スタッフID： <input type="text" name="staffId" value="<%=staffId%>"
				required>
		</p>

		<p>
			勤務日： <input type="date" name="workDate" value="<%=workDate%>"
				required>
		</p>

		<p>
			開始時間： <input type="time" name="startTime" value="<%=startTime%>"
				step="900" required>
		</p>

		<p>
			終了時間： <input type="time" name="endTime" value="<%=endTime%>"
				step="900" required>
		</p>

		<button type="submit">変更を保存</button>

	</form>

	<p>
		<a href="admin-shifts">確定シフト一覧に戻る</a>
	</p>

</body>
</html>
