
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.ResultSet"%>
<%@ page import="java.time.LocalDate"%>

<%
if (session.getAttribute("staffId") == null
		|| !"STAFF".equals(session.getAttribute("role"))) {
	response.sendRedirect("login.jsp");
	return;
}

ResultSet rs = (ResultSet) request.getAttribute("shifts");
%>

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>自分の確定シフト一覧</title>
</head>
<body>

	<h1>自分の確定シフト一覧</h1>
	<%
	if ("1".equals(request.getParameter("error"))) {
	%>
	<p style="color: red;">年または月の入力が正しくありません。</p>
	<%
	}
	%>
	<%
	LocalDate today = LocalDate.now();

	String selectedYear = request.getParameter("year");
	String selectedMonth = request.getParameter("month");

	if (selectedYear == null) {
		selectedYear = String.valueOf(today.getYear());
	}

	if (selectedMonth == null) {
		selectedMonth = String.valueOf(today.getMonthValue());
	}
	%>

	<form action="my-shifts" method="get">
		<label>年：</label> <input type="number" name="year"
			value="<%=selectedYear%>" min="2020" max="2100" required> <label>月：</label>
		<input type="number" name="month" value="<%=selectedMonth%>" min="1"
			max="12" required>

		<button type="submit">表示</button>
	</form>
	<%
int totalMinutes = (Integer) request.getAttribute("totalMinutes");
int hours = totalMinutes / 60;
int minutes = totalMinutes % 60;
%>

	<h2><%=selectedYear%>年<%=selectedMonth%>月の勤務時間合計
	</h2>

	<p>
		<%=hours%>時間
		<%=minutes%>分
	</p>

	<p>
		<a href="index.jsp">メニューに戻る</a>
	</p>

	<table border="1">
		<tr>
			<th>勤務日</th>
			<th>開始時間</th>
			<th>終了時間</th>
		</tr>

		<%
		boolean hasData = false;

		if (rs != null) {
			while (rs.next()) {
				hasData = true;
		%>
		<tr>
			<td><%=rs.getDate("work_date")%></td>
			<td><%=rs.getTime("start_time").toString().substring(0, 5)%></td>
			<td><%=rs.getTime("end_time").toString().substring(0, 5)%></td>
		</tr>
		<%
		}
		}
		%>

		<%
		if (!hasData) {
		%>
		<tr>
			<td colspan="3">確定シフトはありません。</td>
		</tr>
		<%
		}
		%>
	</table>

</body>
</html>
