<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>アカウント編集完了</title>
    <Link rel="stylesheet" href="<%= request.getContextPath() %>/css/account-common.css"></Link>
    <Link rel="stylesheet" href="<%= request.getContextPath() %>/css/editAccountComplete.css"></Link>
</head>
<body>
    <div class="container">
        <h2>変更が完了しました</h2>
        <form action="<%= request.getContextPath() %>/calendarHome" method="get">
            <button type="submit" class="standard-btn back-link">ホーム画面へ</button>
        </form>
    </div>
</body>
</html>