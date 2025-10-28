<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>処理中...</title>
</head>
<body>
    <%-- ユーザーには何も見せない（即座にJSが実行される） --%>
    
    <script>
        window.onload = function() {
            // ページロード時にダイアログを表示
            alert('パスワードの変更が完了しました。ログイン画面へ移動します。');
            
            // ログイン画面へリダイレクト
            window.location.href = '<%= request.getContextPath() %>/login';
        };
    </script>
</body>
</html>