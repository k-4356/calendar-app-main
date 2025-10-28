<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.example.calendar.model.User" %>
<%@ page import="jakarta.servlet.http.HttpSession" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>アカウント登録確認</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/account-common.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/registerUserCheck.css">
</head>
<body>
    <%
        // セッションからデータ（Userオブジェクトとパスワード長）を取得
        HttpSession currentSession = request.getSession(false);
        User userData = (currentSession != null) ? (User) currentSession.getAttribute("userData") : null;
        Integer pwLength = (currentSession != null) ? (Integer) currentSession.getAttribute("plainPasswordLength") : null;

        // データがない、またはセッション切れの場合はエラーとして入力画面へリダイレクト
        if (userData == null || pwLength == null || userData.getUserId() == null) {
            response.sendRedirect(request.getContextPath() + "/register");
            return;
        }

        // マスクされたパスワード文字列を作成
        String maskedPassword = "";
        for (int i = 0; i < pwLength; i++) {
            maskedPassword += "●"; // または "*"
        }
    %>
    
    <div class="container-account">
        <h2>登録内容確認</h2>

        <%-- 緑色の確認メッセージ --%>
        <div class="success-message">
            <p>以下の内容で登録します。よろしいですか？</p>
        </div>

        <%-- 確認内容表示エリア --%>
        <div class="data-display-area">
            
            <%-- 1. ユーザーID --%>
            <div class="data-group">
                <div class="data-label">ID:</div>
                <div class="data-value"><%= userData.getUserId() %></div>
            </div>

            <%-- 2. メールアドレス --%>
            <div class="data-group">
                <div class="data-label">email:</div>
                <div class="data-value"><%= userData.getEmail() %></div>
            </div>

            <%-- 3. パスワード --%>
            <%-- コントローラからパスワード長を取得してマスク化 --%>
            <div class="data-group">
                <div class="data-label">パスワード:</div>
                <div class="data-value"><%= maskedPassword %></div>
            </div>
            
            <%-- 4. パスワード（確認用） --%>
            <%-- 確認用も同じくマスク化して表示 --%>
            <div class="data-group">
                <div class="data-label">パスワード（確認用）:</div>
                <div class="data-value"><%= maskedPassword %></div>
            </div>
            
        </div>
        
        <%-- ボタンエリア --%>
        <div class="button-group-account">
            
            <%-- 戻るボタン (入力フォーム画面へ) --%>
            <a href="<%= request.getContextPath() %>/register" class="standard-btn back-btn">
                戻る
            </a>
            
            <%-- 登録ボタン (POSTで最終登録処理へ) --%>
            <form action="<%= request.getContextPath() %>/register" method="post" class="inline-form">
                <%-- 隠しフィールド: 処理の種類をコントローラに伝える --%>
                <input type="hidden" name="action" value="register">
                <button type="submit" class="standard-btn primary-btn">
                    登録
                </button>
            </form>
            
        </div>
    </div>
</body>
</html>