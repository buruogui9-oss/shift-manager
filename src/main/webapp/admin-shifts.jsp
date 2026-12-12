
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ page import="java.util.List"%>
<%@ page import="java.util.Map"%>

<%
if (session.getAttribute("staffId") == null
		|| !"ADMIN".equals(session.getAttribute("role"))) {

	response.sendRedirect("login.jsp");
	return;
}

List<Map<String, Object>> shifts = (List<Map<String, Object>>) request.getAttribute("shifts");

List<Map<String, Object>> dailyCounts = (List<Map<String, Object>>) request.getAttribute("dailyCounts");
List<Map<String, Object>> slotCounts = (List<Map<String, Object>>) request.getAttribute("slotCounts");

int selectedYear = (Integer) request.getAttribute("selectedYear");

int selectedMonth = (Integer) request.getAttribute("selectedMonth");
%>

<!DOCTYPE html>
<html lang="ja">

<head>
<meta charset="UTF-8">
<%
String success = request.getParameter("success");
String error = request.getParameter("error");

if ("deleted".equals(success)) {
%>
<p>シフトを削除しました。</p>
<%
}

if ("hasSwap".equals(error)) {
%>
<p>シフト交換の履歴があるため削除できません。</p>
<%
}

if ("notfound".equals(error)) {
%>
<p>削除対象のシフトが見つかりません。</p>
<%
}

if ("1".equals(error)) {
%>
<p>削除に失敗しました。</p>
<%
}
%>
<title>確定シフト一覧</title>
</head>

<body>

	<h1>全スタッフの確定シフト一覧</h1>

	<!-- 年月選択 -->
	<form action="admin-shifts" method="get">

		<label>年：</label> <input type="number" name="year"
			value="<%=selectedYear%>" min="2020" max="2100" required> <label>月：</label>

		<input type="number" name="month" value="<%=selectedMonth%>" min="1"
			max="12" required>

		<button type="submit">表示</button>

	</form>

	<%
	if ("1".equals(request.getParameter("error"))) {
	%>

	<p style="color: red;">年または月の入力が正しくありません。</p>

	<%
	}
	%>

	<p>
		<a href="index.jsp">メニューに戻る</a>
	</p>

	<!-- 日別の出勤人数 -->
	<h2>日別の出勤人数</h2>

	<table border="1">

		<tr>
			<th>勤務日</th>
			<th>出勤人数</th>
		</tr>

		<%
		if (dailyCounts != null && !dailyCounts.isEmpty()) {

			for (Map<String, Object> row : dailyCounts) {
		%>

		<tr>
			<td><%=row.get("workDate")%></td>
			<td><%=row.get("staffCount")%>人</td>
		</tr>

		<%
		}

		} else {
		%>

		<tr>
			<td colspan="2">出勤予定はありません。</td>
		</tr>

		<%
		}
		%>

	</table>
	<h2>時間帯別の出勤人数</h2>

	<table border="1">
		<tr>
			<th>勤務日</th>
			<th>時間帯</th>
			<th>出勤人数</th>
		</tr>

		<%
		for (Map<String, Object> slot : slotCounts) {
		%>
		<tr>
			<td><%=slot.get("workDate")%></td>
			<td><%=slot.get("startTime")%> ～ <%=slot.get("endTime")%></td>
			<td><%=slot.get("staffCount")%>人</td>
		</tr>
		<%
		}
		%>
	</table>
	<!-- 確定シフト一覧 -->
	<h2>確定シフト一覧</h2>

	<table border="1">

		<tr>
			<th>シフトID</th>
			<th>スタッフID</th>
			<th>スタッフ名</th>
			<th>勤務日</th>
			<th>開始時間</th>
			<th>終了時間</th>
			<th>操作</th>
		</tr>

		<%
		if (shifts != null && !shifts.isEmpty()) {

			for (Map<String, Object> row : shifts) {
		%>

		<tr>
			<td><%=row.get("shiftId")%></td>
			<td><%=row.get("staffId")%></td>
			<td><%=row.get("staffName")%></td>
			<td><%=row.get("workDate")%></td>
			<td><%=row.get("startTime").toString().substring(0, 5)%></td>
			<td><%=row.get("endTime").toString().substring(0, 5)%></td>
			<td><a href="admin-edit-shift?shiftId=<%=row.get("shiftId")%>">
					編集 </a>

				<form action="admin-delete-shift" method="post"
					style="display: inline;"
					onsubmit="return confirm('このシフトを削除しますか？');">

					<input type="hidden" name="shiftId" value="<%=row.get("shiftId")%>">

					<button type="submit">削除</button>
				</form></td>
		</tr>

		<%
		}

		} else {
		%>

		<tr>
			<td colspan="7">確定シフトはありません。</td>
		</tr>

		<%
		}
		%>

	</table>

</body>
</html>
