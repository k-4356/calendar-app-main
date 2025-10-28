<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.Map, java.lang.String" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>パスワード再設定 認証</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/account-common.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/passwordAuth.css">

    <script src="<%= request.getContextPath() %>/js/account-utils.js"></script>
</head>
<body>
    <div class="container-account">
        <h2>パスワード再設定のための<br>本人確認</h2>

        <%-- 認証失敗時のエラーメッセージ表示 --%>
        <%
            // リクエスト属性からエラーマップを取得
            Map<String, String> errors = (Map<String, String>) request.getAttribute("errors");
            String globalError = (errors != null) ? errors.get("auth") : null;
            if (globalError != null && !globalError.isEmpty()) {
        %>
            <div class="error-box global-error">
                <p><%= globalError %></p>
            </div>
        <% } %>

        <form action="<%= request.getContextPath() %>/password/auth" method="post">
            
            <%-- ユーザーID入力フォーム --%>
            <div class="form-group-account">
                <label for="user_id" class="account-label">
                    ID
                    <span class="required-mark">※必須</span>
                </label>
                <div>
                    <input type="text" id="user_id" name="user_id" class="account-input" 
						placeholder="ユーザーIDを入力" value="${param.user_id}" 
						required
						pattern="^[a-zA-Z0-9]{6,15}$"
						title="ユーザーIDは6文字以上15文字以下の半角英数字で入力してください。"
						oninput="restrictToAlphanumeric(event)">
                    <% 
                        String userIdError = (errors != null) ? errors.get("user_id") : null;
                        if (userIdError != null && !userIdError.isEmpty()) { 
                    %>
                        <p class="input-error-message"><%= userIdError %></p>
                    <% } %>
                </div>
            </div>

            <%-- メールアドレス入力フォーム --%>
            <div class="form-group-account">
                <label for="email" class="account-label">
                    email
                    <span class="required-mark">※必須</span>
                </label>
                <div>
                    <input type="email" id="email" name="email" class="account-input" 
						placeholder="登録済みのメールアドレスを入力" value="${param.email}" 
						required
						pattern="^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,6}$" 
						title="半角英数字と一部の記号（.@-_%+）のみ使用可能です"
						oninput="restrictToEmailCharacters(event)">
                    <% 
                        String emailError = (errors != null) ? errors.get("email") : null;
                        if (emailError != null && !emailError.isEmpty()) { 
                    %>
                        <p class="input-error-message"><%= emailError %></p>
                    <% } %>
                </div>
            </div>

            <%-- ボタンエリア --%>
            <div class="button-group-account">
                <%-- 戻るボタン (ログイン画面へ) --%>
                <a href="<%= request.getContextPath() %>/login" class="standard-btn back-btn">
                    戻る
                </a>
                
                <%-- 認証ボタン --%>
                <button type="submit" class="standard-btn primary-btn">
                    認証
                </button>
            </div>

        </form>
    </div>
</body>
</html>