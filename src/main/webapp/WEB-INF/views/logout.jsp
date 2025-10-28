<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>ログアウト確認画面</title>
    <Link rel="stylesheet" href="<%= request.getContextPath() %>/css/account-common.css"></Link>
    <Link rel="stylesheet" href="<%= request.getContextPath() %>/css/logout.css"></Link>
</head>
<body>
    <div class="container">
        <h1>ログアウトしますか？</h1>
        
        <form action="<%= request.getContextPath() %>/logout" method="post">
            
            <button type="submit" name="confirm" value="yes" class="standard-btn">はい</button>
            
            <button type="submit" name="confirm" value="no" class="no-btn">いいえ</button>
            
        </form>
        
    </div>
</body>
</html>