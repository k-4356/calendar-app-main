<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.util.Map" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>アカウント作成</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/account-common.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/registerUser.css">

    <script src="<%= request.getContextPath() %>/js/account-utils.js"></script>
</head>
<body>
    <div class="container-account">
        <h2>新規アカウント作成</h2>

        <%-- エラーメッセージ表示 --%>
        <%
            List<String> errors = (List<String>) request.getAttribute("errors");
            if (errors != null && !errors.isEmpty()) {
        %>
            <div class="error-box global-error">
                <% for (String error : errors) { %>
                    <p><%= error %></p>
                <% } %>
            </div>
        <% } %>

        <form action="<%= request.getContextPath() %>/register" method="post">
            
            <%-- 隠しフィールド: 処理の種類をコントローラに伝える --%>
            <input type="hidden" name="action" value="confirm">
            
            <%-- 1. ユーザーID入力フォーム --%>
            <div class="form-group-vertical">
                <label for="userId" class="account-label-full">
                    ユーザーID
                    <span class="required-mark">※必須</span>
                </label>
                <input type="text" id="userId" name="userId" class="account-input" 
                        placeholder="6文字以上15文字以下（英字必須）" 
                        value="${requestScope.userId}" 
                        required minlength="6" maxlength="15"
                        pattern="^[a-zA-Z0-9]*[a-zA-Z]+[a-zA-Z0-9]*$" 
                        title="6文字以上15文字以下の半角英数字で、英字を1文字以上含めてください。"
                        oninput="restrictToAlphanumeric(event)"> </div>

            <%-- 2. Email入力フォーム --%>
            <div class="form-group-vertical">
                <label for="email" class="account-label-full">
                    email
                    <span class="required-mark">※必須</span> 
                </label>
                <input type="email" id="email" name="email" class="account-input" 
                        placeholder="メールアドレスを入力" 
                        value="${requestScope.email}" 
                        required
                        pattern="^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,6}$" 
                        title="半角英数字と一部の記号（.@-_%+）のみ使用可能です"
                        oninput="restrictToEmailCharacters(event)"> </div>

            <%-- 3. パスワード入力フォーム --%>
            <div class="form-group-vertical">
                <label for="plainPassword" class="account-label-full">
                    パスワード
                    <span class="required-mark">※必須</span>
                </label>
                <input type="password" id="plainPassword" name="plainPassword" class="account-input" 
                        placeholder="8文字以上16文字以下" 
                        required minlength="8" maxlength="16"
                        pattern="^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,16}$" 
                        title="8～16文字で、英小文字、英大文字、数字をそれぞれ1文字以上含めてください。"
                        oninput="restrictToAscii(event)"> </div>

            <%-- 4. パスワード（確認用）入力フォーム --%>
            <div class="form-group-vertical">
                <label for="plainPasswordConfirm" class="account-label-full">
                    パスワード（確認用）
                    <span class="required-mark">※必須</span>
                </label>
                <input type="password" id="plainPasswordConfirm" name="plainPasswordConfirm" class="account-input" 
                        placeholder="確認のため再入力" 
                        required minlength="8" maxlength="16"
                        pattern="^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,16}$" 
                        title="パスワードと同じものを入力してください。"
                        oninput="restrictToAscii(event)"> </div>
            
            <%-- 注意書き --%>
            <p class="password-hint">
                ユーザーID：6文字以上15文字以下の半角英数字（英字1文字以上必須）。<br>
                パスワード：8文字以上16文字以下で、英小文字、英大文字、数字をそれぞれ1文字以上含めてください。
            </p>

            <%-- ボタンエリア --%>
            <div class="button-group-account">
                <%-- 戻るボタン (ログイン画面へ) --%>
                <a href="<%= request.getContextPath() %>/login" class="standard-btn back-btn">
                    戻る
                </a>
                
                <%-- 確認ボタン (登録内容確認画面へ遷移) --%>
                <button type="submit" class="standard-btn primary-btn">
                    確認
                </button>
            </div>
        </form>
    </div>
</body>
</html>