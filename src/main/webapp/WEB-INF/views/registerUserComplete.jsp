<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>アカウント登録完了</title>
    <Link rel="stylesheet" href="<%= request.getContextPath() %>/css/account-common.css"></Link>
    <Link rel="stylesheet" href="<%= request.getContextPath() %>/css/registerUserComplete.css"></Link>
</head>
<body>
    <div class="container">
        <h2>登録が完了しました</h2>
        <form action="<%= request.getContextPath() %>/login" method="get">
            <button type="submit" class="standard-btn back-link">ログインへ</button>
        </form>
    </div>
</body>
</html>