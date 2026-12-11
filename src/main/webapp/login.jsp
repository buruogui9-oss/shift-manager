
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ログイン | シフト管理システム</title>
</head>
<body>

    <h1>シフト管理システム</h1>
    <h2>ログイン</h2>

    <% if (request.getParameter("error") != null) { %>
        <p style="color: red;">
            スタッフIDまたはパスワードが違います。
        </p>
    <% } %>

    <form action="login" method="post">

        <div>
            <label for="staffId">スタッフID</label>
            <input type="text" id="staffId"
                   name="staffId" required>
        </div>

        <div>
            <label for="password">パスワード</label>
            <input type="password" id="password"
                   name="password" required>
        </div>

        <button type="submit">ログイン</button>

    </form>

</body>
</html>
